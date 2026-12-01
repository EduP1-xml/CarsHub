import { useRef, useState } from 'react'
import { Alerta } from '../Alerta'
import { Botao } from '../Botao'
import { ACEITAR_IMAGENS, prepararFoto } from '../../utils/fotos'
import type { ServicoRespostaDTO } from '../../types/api'
import { mensagemDoErro } from '../../utils/erros'

interface SecaoFotoInicialProps {
  servico: ServicoRespostaDTO
  /** true = quem visualiza é o colecionador (dono da foto inicial). */
  aoEnviar: (arquivo: File) => Promise<void>
  enviando: boolean
  mensagem: string | null
}

/**
 * F19 — foto inicial (evidência do estado do veículo): só em PENDENTE e IMUTÁVEL
 * (a 2ª tentativa → 422 "A foto inicial já foi enviada e não pode ser substituída.").
 * Depois de enviada, o botão some (imutável).
 */
export function SecaoFotoInicial({ servico, aoEnviar, enviando, mensagem }: SecaoFotoInicialProps) {
  const inputRef = useRef<HTMLInputElement>(null)
  const [erroLocal, setErroLocal] = useState<string | null>(null)
  const [preparando, setPreparando] = useState(false)

  async function aoSelecionar(lista: FileList | null) {
    const original = lista?.[0]
    if (inputRef.current) inputRef.current.value = ''
    if (!original) return
    setErroLocal(null)
    // Toda imagem é comprimida no navegador antes do envio (utils/comprimirImagem.ts).
    setPreparando(true)
    const { arquivo, erro } = await prepararFoto(original)
    setPreparando(false)
    if (erro || !arquivo) {
      setErroLocal(erro)
      return
    }
    try {
      await aoEnviar(arquivo)
    } catch (falha) {
      setErroLocal(mensagemDoErro(falha))
    }
  }

  return (
    <div className="detalhe-secao">
      <h2>Foto inicial (estado do veículo)</h2>
      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}
      {erroLocal && <Alerta tipo="erro">{erroLocal}</Alerta>}

      {servico.urlFotoInicial ? (
        <div>
          <a href={servico.urlFotoInicial} target="_blank" rel="noreferrer">
            <img className="foto-evidencia" src={servico.urlFotoInicial} alt="Foto inicial do serviço" />
          </a>
          <p className="abreviado">Enviada. A foto inicial é imutável e não pode ser substituída.</p>
        </div>
      ) : (
        <div className="form-acoes">
          <Botao carregando={enviando || preparando} onClick={() => inputRef.current?.click()}>
            Enviar foto inicial
          </Botao>
          <input
            ref={inputRef}
            type="file"
            accept={ACEITAR_IMAGENS}
            hidden
            onChange={(e) => void aoSelecionar(e.target.files)}
          />
          <span className="upload-ajuda">JPG, JPEG ou PNG · pré-requisito para confirmar a chegada</span>
        </div>
      )}
    </div>
  )
}
