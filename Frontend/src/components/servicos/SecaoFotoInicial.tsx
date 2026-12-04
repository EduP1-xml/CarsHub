import { Alerta } from '../Alerta'
import type { ServicoRespostaDTO } from '../../types/api'
import { EnvioFotoEvidencia } from './EnvioFotoEvidencia'

interface SecaoFotoInicialProps {
  servico: ServicoRespostaDTO
  aoEnviar: (arquivo: File) => Promise<void>
  enviando: boolean
  mensagem: string | null
}

/**
 * F19 — foto inicial (evidência do estado do veículo): só em PENDENTE. Depois de
 * confirmada não pode ser substituída.
 */
export function SecaoFotoInicial({ servico, aoEnviar, enviando, mensagem }: SecaoFotoInicialProps) {
  return (
    <div className="detalhe-secao">
      <h2>Foto inicial (estado do veículo)</h2>
      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      {servico.urlFotoInicial ? (
        <div>
          <a href={servico.urlFotoInicial} target="_blank" rel="noreferrer">
            <img className="foto-evidencia" src={servico.urlFotoInicial} alt="Foto inicial do serviço" />
          </a>
          <p className="abreviado">Enviada. A foto inicial não pode ser substituída.</p>
        </div>
      ) : (
        <>
          <EnvioFotoEvidencia rotulo="Escolher foto inicial" enviando={enviando} aoEnviar={aoEnviar} />
          <span className="upload-ajuda">JPG, JPEG ou PNG · necessária para confirmar a chegada</span>
        </>
      )}
    </div>
  )
}
