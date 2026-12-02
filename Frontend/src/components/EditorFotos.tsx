import { useEffect, useRef, useState, type DragEvent } from 'react'
import { Alerta } from './Alerta'
import { ACEITAR_IMAGENS, AJUDA_FOTOS, MAX_FOTOS, prepararFoto, validarTotalDasFotos } from '../utils/fotos'

/** Item da lista de fotos: foto já gravada (URL) ou foto nova (arquivo ainda não enviado). */
export type ItemFoto =
  | { chave: string; tipo: 'existente'; url: string }
  | { chave: string; tipo: 'novo'; arquivo: File }

let contadorChaves = 0
const novaChave = () => `foto-${Date.now()}-${contadorChaves++}`

/** Lista inicial do editor a partir das fotos atuais (na ordem gravada; a 1ª é a capa). */
export function itensDeUrls(urls: string[] | null | undefined): ItemFoto[] {
  return (urls ?? []).map((url) => ({ chave: novaChave(), tipo: 'existente', url }))
}

/**
 * Converte a lista do editor no contrato do backend (PUT .../fotos):
 * "fotos" = ordem final (URL atual ou "novo:N") e "arquivos" = fotos novas na ordem dos N.
 */
export function montarEnvioFotos(itens: ItemFoto[]): { fotos: string[]; arquivos: File[] } {
  const arquivos: File[] = []
  const fotos = itens.map((item) => {
    if (item.tipo === 'existente') return item.url
    arquivos.push(item.arquivo)
    return `novo:${arquivos.length - 1}`
  })
  return { fotos, arquivos }
}

interface EditorFotosProps {
  itens: ItemFoto[]
  aoMudar: (itens: ItemFoto[]) => void
  /** Texto base do alt das imagens (ex.: "Volkswagen Gol"). */
  descricao: string
  /** Avisa o pai enquanto as fotos são comprimidas (para travar o envio). */
  aoPreparar?: (preparando: boolean) => void
  maximo?: number
}

const ehToque = () => typeof window !== 'undefined' && window.matchMedia?.('(pointer: coarse)').matches
const temMouse = () => typeof window !== 'undefined' && window.matchMedia?.('(pointer: fine)').matches

/**
 * FOTOS — editor único de carro, evento e clube:
 *   - computador: arrastar e soltar arquivos (e colar com Ctrl+V);
 *   - "Escolher da galeria": de 1 até as vagas restantes;
 *   - celular: "Tirar foto" abre a câmera traseira;
 *   - lote acima do limite: entram as primeiras vagas, com aviso;
 *   - reordenar arrastando as miniaturas (computador) ou com ◀ ▶ (qualquer aparelho);
 *   - "Capa" move a foto para a 1ª posição; "Trocar" substitui só aquela posição;
 *   - toda imagem é comprimida no navegador antes de entrar na lista.
 * As miniaturas são a única tela com várias fotos sem carrossel: é onde se organiza a ordem.
 */
export function EditorFotos({ itens, aoMudar, descricao, aoPreparar, maximo = MAX_FOTOS }: EditorFotosProps) {
  const galeriaRef = useRef<HTMLInputElement>(null)
  const cameraRef = useRef<HTMLInputElement>(null)
  const trocaRef = useRef<HTMLInputElement>(null)
  const posicaoTrocaRef = useRef<number | null>(null)
  const arrastandoRef = useRef<number | null>(null)

  const [erro, setErro] = useState<string | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)
  const [preparando, setPreparando] = useState(false)
  const [soltandoArquivos, setSoltandoArquivos] = useState(false)
  const [mostrarCamera] = useState(ehToque)
  const [mostrarAreaSoltar] = useState(() => temMouse() || !ehToque())

  // Prévia criada UMA vez por arquivo novo e liberada quando o arquivo sai da lista ou o editor fecha.
  const previasRef = useRef(new Map<File, string>())
  function previa(arquivo: File) {
    let url = previasRef.current.get(arquivo)
    if (!url) {
      url = URL.createObjectURL(arquivo)
      previasRef.current.set(arquivo, url)
    }
    return url
  }
  useEffect(() => {
    const presentes = new Set(itens.flatMap((item) => (item.tipo === 'novo' ? [item.arquivo] : [])))
    previasRef.current.forEach((url, arquivo) => {
      if (!presentes.has(arquivo)) {
        URL.revokeObjectURL(url)
        previasRef.current.delete(arquivo)
      }
    })
  }, [itens])
  useEffect(() => {
    const previas = previasRef.current
    return () => {
      previas.forEach((url) => URL.revokeObjectURL(url))
      previas.clear()
    }
  }, [])

  // Referência sempre atual da lista (usada pelo colar com Ctrl+V).
  const itensRef = useRef(itens)
  itensRef.current = itens

  function marcarPreparando(valor: boolean) {
    setPreparando(valor)
    aoPreparar?.(valor)
  }

  /** Comprime e valida; devolve null (com erro na tela) se algum arquivo for inválido. */
  async function prepararLote(arquivos: File[]): Promise<File[] | null> {
    marcarPreparando(true)
    try {
      const prontos: File[] = []
      for (const arquivo of arquivos) {
        const { arquivo: preparado, erro: invalido } = await prepararFoto(arquivo)
        if (invalido || !preparado) {
          setErro(invalido)
          return null
        }
        prontos.push(preparado)
      }
      return prontos
    } finally {
      marcarPreparando(false)
    }
  }

  function totalDasFotosNovas(lista: ItemFoto[]) {
    return validarTotalDasFotos(lista.flatMap((item) => (item.tipo === 'novo' ? [item.arquivo] : [])))
  }

  async function adicionar(lista: FileList | File[] | null) {
    const escolhidos = lista ? Array.from(lista) : []
    if (escolhidos.length === 0 || preparando) return
    setErro(null)
    setAviso(null)

    const atuais = itensRef.current
    const vagas = Math.max(0, maximo - atuais.length)
    if (vagas === 0) {
      setAviso(`O limite de ${maximo} fotos já foi atingido. Remova ou troque uma foto para adicionar outra.`)
      return
    }
    const dentroDoLimite = escolhidos.slice(0, vagas)
    const prontos = await prepararLote(dentroDoLimite)
    if (!prontos) return

    const proximos: ItemFoto[] = [
      ...itensRef.current,
      ...prontos.map((arquivo) => ({ chave: novaChave(), tipo: 'novo' as const, arquivo })),
    ]
    const totalInvalido = totalDasFotosNovas(proximos)
    if (totalInvalido) {
      setErro(totalInvalido)
      return
    }
    if (escolhidos.length > dentroDoLimite.length) {
      setAviso(`${dentroDoLimite.length} de ${escolhidos.length} fotos adicionadas: o limite de ${maximo} fotos foi atingido.`)
    }
    aoMudar(proximos)
  }

  async function trocar(posicao: number, lista: FileList | null) {
    const arquivo = lista?.[0]
    if (!arquivo || preparando) return
    setErro(null)
    setAviso(null)
    const prontos = await prepararLote([arquivo])
    if (!prontos) return

    const proximos = itensRef.current.map((item, indice) =>
      indice === posicao ? { chave: novaChave(), tipo: 'novo' as const, arquivo: prontos[0] } : item,
    )
    const totalInvalido = totalDasFotosNovas(proximos)
    if (totalInvalido) {
      setErro(totalInvalido)
      return
    }
    aoMudar(proximos)
  }

  function mover(de: number, para: number) {
    if (para < 0 || para >= itens.length || de === para) return
    const proximos = [...itens]
    const [item] = proximos.splice(de, 1)
    proximos.splice(para, 0, item)
    setAviso(null)
    aoMudar(proximos)
  }

  function remover(posicao: number) {
    setAviso(null)
    setErro(null)
    aoMudar(itens.filter((_, indice) => indice !== posicao))
  }

  // Colar imagens com Ctrl+V (só age quando a área de transferência tem arquivos).
  useEffect(() => {
    function aoColar(evento: ClipboardEvent) {
      const arquivos = evento.clipboardData?.files
      if (arquivos && arquivos.length > 0) {
        evento.preventDefault()
        void adicionar(arquivos)
      }
    }
    document.addEventListener('paste', aoColar)
    return () => document.removeEventListener('paste', aoColar)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [preparando])

  // Soltar uma imagem FORA da área faria o navegador abrir o arquivo e sair do formulário.
  useEffect(() => {
    function bloquear(evento: globalThis.DragEvent) {
      if (evento.dataTransfer && Array.from(evento.dataTransfer.types).includes('Files')) {
        evento.preventDefault()
      }
    }
    window.addEventListener('dragover', bloquear)
    window.addEventListener('drop', bloquear)
    return () => {
      window.removeEventListener('dragover', bloquear)
      window.removeEventListener('drop', bloquear)
    }
  }, [])

  // ---- Arrastar e soltar ARQUIVOS (área de soltar) ----
  const ehArquivo = (evento: DragEvent) => Array.from(evento.dataTransfer.types).includes('Files')

  function aoArrastarSobreArea(evento: DragEvent<HTMLDivElement>) {
    if (!ehArquivo(evento)) return
    evento.preventDefault()
    evento.dataTransfer.dropEffect = 'copy'
    setSoltandoArquivos(true)
  }

  function aoSoltarNaArea(evento: DragEvent<HTMLDivElement>) {
    if (!ehArquivo(evento)) return
    evento.preventDefault()
    setSoltandoArquivos(false)
    void adicionar(evento.dataTransfer.files)
  }

  // ---- Arrastar MINIATURAS (reordenar) ----
  function aoSoltarMiniatura(evento: DragEvent<HTMLElement>, destino: number) {
    if (ehArquivo(evento)) return
    evento.preventDefault()
    const origem = arrastandoRef.current
    arrastandoRef.current = null
    if (origem !== null) mover(origem, destino)
  }

  const cheio = itens.length >= maximo

  return (
    <div className="editor-fotos">
      {mostrarAreaSoltar && (
        <div
          className={`editor-fotos-area${soltandoArquivos ? ' editor-fotos-area-ativa' : ''}${cheio ? ' editor-fotos-area-cheia' : ''}`}
          role="button"
          tabIndex={0}
          aria-label="Adicionar fotos: arraste imagens para cá ou clique para escolher"
          onClick={() => !cheio && galeriaRef.current?.click()}
          onKeyDown={(e) => {
            if ((e.key === 'Enter' || e.key === ' ') && !cheio) {
              e.preventDefault()
              galeriaRef.current?.click()
            }
          }}
          onDragOver={aoArrastarSobreArea}
          onDragEnter={aoArrastarSobreArea}
          onDragLeave={() => setSoltandoArquivos(false)}
          onDrop={aoSoltarNaArea}
        >
          {preparando
            ? 'Preparando fotos…'
            : cheio
              ? `Limite de ${maximo} fotos atingido`
              : 'Arraste as fotos para cá ou clique para escolher'}
        </div>
      )}

      <div className="upload-acoes">
        <button
          type="button"
          className="botao botao-secundario"
          onClick={() => galeriaRef.current?.click()}
          disabled={preparando || cheio}
        >
          {preparando ? 'Preparando fotos…' : 'Escolher da galeria'}
        </button>
        {mostrarCamera && (
          <button
            type="button"
            className="botao botao-secundario"
            onClick={() => cameraRef.current?.click()}
            disabled={preparando || cheio}
          >
            Tirar foto
          </button>
        )}
        <span className="editor-fotos-contador" aria-label={`${itens.length} de ${maximo} fotos`}>
          {itens.length}/{maximo} fotos
        </span>
        <span className="upload-ajuda">{AJUDA_FOTOS}</span>

        <input
          ref={galeriaRef}
          type="file"
          accept={ACEITAR_IMAGENS}
          multiple
          hidden
          onChange={(e) => {
            const arquivos = e.target.files ? Array.from(e.target.files) : []
            e.target.value = ''
            void adicionar(arquivos)
          }}
        />
        <input
          ref={cameraRef}
          type="file"
          accept={ACEITAR_IMAGENS}
          capture="environment"
          hidden
          onChange={(e) => {
            const arquivos = e.target.files ? Array.from(e.target.files) : []
            e.target.value = ''
            void adicionar(arquivos)
          }}
        />
        <input
          ref={trocaRef}
          type="file"
          accept={ACEITAR_IMAGENS}
          hidden
          onChange={(e) => {
            const arquivos = e.target.files
            const posicao = posicaoTrocaRef.current
            posicaoTrocaRef.current = null
            if (posicao !== null) void trocar(posicao, arquivos)
            e.target.value = ''
          }}
        />
      </div>

      <div aria-live="polite">
        {erro && <Alerta tipo="aviso">{erro}</Alerta>}
        {aviso && <Alerta tipo="info">{aviso}</Alerta>}
      </div>

      {itens.length > 0 && (
        <ol className="editor-fotos-lista">
          {itens.map((item, indice) => {
            const src = item.tipo === 'existente' ? item.url : previa(item.arquivo)
            const posicao = indice + 1
            return (
              <li
                key={item.chave}
                className="editor-fotos-item"
                draggable={!preparando}
                onDragStart={(e) => {
                  arrastandoRef.current = indice
                  e.dataTransfer.effectAllowed = 'move'
                }}
                onDragOver={(e) => {
                  if (!ehArquivo(e)) e.preventDefault()
                }}
                onDrop={(e) => aoSoltarMiniatura(e, indice)}
                onDragEnd={() => {
                  arrastandoRef.current = null
                }}
              >
                <figure className="upload-miniatura editor-fotos-miniatura">
                  <img src={src} alt={`${descricao} — foto ${posicao}`} draggable={false} />
                  {indice === 0 && <span className="editor-fotos-selo">Capa</span>}
                  {item.tipo === 'novo' && <span className="editor-fotos-selo editor-fotos-selo-nova">Nova</span>}
                  <button
                    type="button"
                    className="upload-remover"
                    onClick={() => remover(indice)}
                    aria-label={`Remover a foto ${posicao}`}
                    disabled={preparando}
                  >
                    ×
                  </button>
                </figure>
                <div className="editor-fotos-controles">
                  <button
                    type="button"
                    onClick={() => mover(indice, indice - 1)}
                    disabled={indice === 0 || preparando}
                    aria-label={`Mover a foto ${posicao} para a esquerda`}
                  >
                    ◀
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      posicaoTrocaRef.current = indice
                      trocaRef.current?.click()
                    }}
                    disabled={preparando}
                    aria-label={`Trocar a foto ${posicao}`}
                  >
                    Trocar
                  </button>
                  <button
                    type="button"
                    onClick={() => mover(indice, indice + 1)}
                    disabled={indice === itens.length - 1 || preparando}
                    aria-label={`Mover a foto ${posicao} para a direita`}
                  >
                    ▶
                  </button>
                </div>
                {indice > 0 && (
                  <button
                    type="button"
                    className="editor-fotos-capa"
                    onClick={() => mover(indice, 0)}
                    disabled={preparando}
                  >
                    ★ Definir como capa
                  </button>
                )}
              </li>
            )
          })}
        </ol>
      )}
    </div>
  )
}
