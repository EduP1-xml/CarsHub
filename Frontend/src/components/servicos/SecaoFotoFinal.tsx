import { Alerta } from '../Alerta'
import type { ServicoRespostaDTO } from '../../types/api'
import { EnvioFotoEvidencia } from './EnvioFotoEvidencia'

interface SecaoFotoFinalProps {
  servico: ServicoRespostaDTO
  /** 'entusiasta' (colecionador) ou 'prestador'. */
  lado: 'entusiasta' | 'prestador'
  rotuloOutro: string
  aoEnviar: (arquivo: File) => Promise<void>
  enviando: boolean
  mensagem: string | null
}

/** F21/F41 — foto final: só em CHEGOU, UMA vez por lado; as duas ficam lado a lado. */
export function SecaoFotoFinal({ servico, lado, rotuloOutro, aoEnviar, enviando, mensagem }: SecaoFotoFinalProps) {
  const minhaFoto = lado === 'entusiasta' ? servico.urlFotoFinalEntusiasta : servico.urlFotoFinalPrestador
  const outraFoto = lado === 'entusiasta' ? servico.urlFotoFinalPrestador : servico.urlFotoFinalEntusiasta
  const podeEnviar = servico.status === 'CHEGOU'

  return (
    <div className="detalhe-secao">
      <h2>Foto final do serviço</h2>
      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      <div className="fotos-finais">
        <figure className="foto-final">
          <figcaption className="rotulo">Sua foto final</figcaption>
          {minhaFoto ? (
            <a href={minhaFoto} target="_blank" rel="noreferrer">
              <img className="foto-evidencia" src={minhaFoto} alt="Sua foto final" />
            </a>
          ) : podeEnviar ? (
            <EnvioFotoEvidencia rotulo="Escolher foto final" enviando={enviando} aoEnviar={aoEnviar} />
          ) : (
            <span className="abreviado">Não enviada.</span>
          )}
        </figure>
        <figure className="foto-final">
          <figcaption className="rotulo">Foto do {rotuloOutro}</figcaption>
          {outraFoto ? (
            <a href={outraFoto} target="_blank" rel="noreferrer">
              <img className="foto-evidencia" src={outraFoto} alt={`Foto final do ${rotuloOutro}`} />
            </a>
          ) : (
            <span className="abreviado">Ainda não enviada pelo {rotuloOutro}.</span>
          )}
        </figure>
      </div>
    </div>
  )
}
