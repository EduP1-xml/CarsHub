import { useEffect, useMemo, useRef, useState } from 'react'
import { Alerta } from './Alerta'
import {
  ACEITAR_IMAGENS,
  AJUDA_FOTOS,
  AJUDA_FOTO_UNICA,
  ehTelaDeToque,
  prepararFoto,
  validarTotalDasFotos,
} from '../utils/fotos'

interface UploadImagensProps {
  /** Máximo de arquivos aceitos (MAX_FOTOS para carro/evento/clube, 1 para fotos avulsas). */
  maximo: number
  /** Lista de arquivos escolhidos (não enviados ainda). */
  arquivos: File[]
  aoMudar: (arquivos: File[]) => void
  /** URLs já existentes (ex.: fotos atuais do carro/evento) — exibidas como miniaturas. */
  urlsAtuais?: string[]
  /** true = somente um arquivo (foto de perfil). */
  unico?: boolean
  /** No celular, mostra um botão que abre a câmera (ex.: "Tirar selfie" com 'user'). */
  camera?: { modo: 'environment' | 'user'; rotulo: string }
}

/**
 * Seletor de imagens. Toda imagem é COMPRIMIDA no navegador antes de entrar na
 * lista (utils/comprimirImagem.ts) e validada já comprimida (espelho de UX — a
 * regra final é do backend). Um lote maior que as vagas restantes aceita as
 * primeiras e avisa quantas ficaram de fora.
 */
export function UploadImagens({
  maximo,
  arquivos,
  aoMudar,
  urlsAtuais = [],
  unico = false,
  camera,
}: UploadImagensProps) {
  const inputRef = useRef<HTMLInputElement>(null)
  const cameraRef = useRef<HTMLInputElement>(null)
  const [mostrarCamera] = useState(() => !!camera && ehTelaDeToque())
  const [erroLocal, setErroLocal] = useState<string | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)
  const [preparando, setPreparando] = useState(false)

  // Prévia criada UMA vez por arquivo e liberada quando a lista muda ou o componente sai da tela.
  const previas = useMemo(() => arquivos.map((arquivo) => URL.createObjectURL(arquivo)), [arquivos])
  useEffect(() => () => previas.forEach((url) => URL.revokeObjectURL(url)), [previas])

  async function aoSelecionar(lista: FileList | null) {
    if (!lista || lista.length === 0) return
    const escolhidos = Array.from(lista)
    if (inputRef.current) inputRef.current.value = ''
    if (cameraRef.current) cameraRef.current.value = ''
    setErroLocal(null)
    setAviso(null)

    const vagas = unico ? 1 : Math.max(0, maximo - arquivos.length)
    const dentroDoLimite = escolhidos.slice(0, vagas)

    setPreparando(true)
    try {
      const prontos: File[] = []
      for (const arquivo of dentroDoLimite) {
        const { arquivo: preparado, erro } = await prepararFoto(arquivo)
        if (erro || !preparado) {
          setErroLocal(erro)
          return
        }
        prontos.push(preparado)
      }

      const juntos = unico ? prontos : [...arquivos, ...prontos]
      const totalInvalido = validarTotalDasFotos(juntos)
      if (totalInvalido) {
        setErroLocal(totalInvalido)
        return
      }

      if (!unico && escolhidos.length > dentroDoLimite.length) {
        setAviso(
          `${dentroDoLimite.length} de ${escolhidos.length} foto(s) adicionada(s): o limite de ${maximo} fotos foi atingido.`,
        )
      }
      aoMudar(juntos)
    } finally {
      setPreparando(false)
    }
  }

  function remover(index: number) {
    setAviso(null)
    aoMudar(arquivos.filter((_, i) => i !== index))
  }

  return (
    <div className="upload">
      <div className="upload-acoes">
        <button
          type="button"
          className="botao botao-secundario"
          onClick={() => inputRef.current?.click()}
          disabled={preparando || (!unico && arquivos.length >= maximo)}
        >
          {preparando
            ? 'Preparando fotos…'
            : unico
              ? mostrarCamera
                ? 'Galeria'
                : 'Escolher imagem'
              : `Adicionar foto (${arquivos.length}/${maximo})`}
        </button>
        {mostrarCamera && camera && (
          <>
            <button
              type="button"
              className="botao botao-secundario"
              onClick={() => cameraRef.current?.click()}
              disabled={preparando || (!unico && arquivos.length >= maximo)}
            >
              {camera.rotulo}
            </button>
            <input
              ref={cameraRef}
              type="file"
              accept={ACEITAR_IMAGENS}
              capture={camera.modo}
              hidden
              onChange={(e) => void aoSelecionar(e.target.files)}
            />
          </>
        )}
        <input
          ref={inputRef}
          type="file"
          accept={ACEITAR_IMAGENS}
          multiple={!unico}
          hidden
          onChange={(e) => void aoSelecionar(e.target.files)}
        />
        <span className="upload-ajuda">{unico ? AJUDA_FOTO_UNICA : AJUDA_FOTOS}</span>
      </div>
      <div aria-live="polite">
        {erroLocal && <Alerta tipo="aviso">{erroLocal}</Alerta>}
        {aviso && <Alerta tipo="info">{aviso}</Alerta>}
      </div>

      {(urlsAtuais.length > 0 || arquivos.length > 0) && (
        <div className="upload-miniaturas">
          {urlsAtuais.map((url, i) => (
            <figure key={`atual-${i}`} className="upload-miniatura">
              <img src={url} alt={`Foto atual ${i + 1}`} />
            </figure>
          ))}
          {arquivos.map((arquivo, i) => (
            <figure key={`novo-${i}-${arquivo.name}`} className="upload-miniatura">
              <img src={previas[i]} alt={`Nova foto ${i + 1}`} />
              <button type="button" className="upload-remover" onClick={() => remover(i)} aria-label="Remover foto">
                ×
              </button>
            </figure>
          ))}
        </div>
      )}
    </div>
  )
}
