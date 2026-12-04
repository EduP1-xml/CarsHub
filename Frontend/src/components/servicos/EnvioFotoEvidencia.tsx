import { useEffect, useMemo, useState } from 'react'
import { Alerta } from '../Alerta'
import { Botao } from '../Botao'
import { BotoesFotoUnica } from '../BotoesFotoUnica'
import { prepararFoto } from '../../utils/fotos'
import { mensagemDoErro } from '../../utils/erros'

interface EnvioFotoEvidenciaProps {
  /** Rótulo do botão de escolha no computador, ex.: "Escolher foto inicial". */
  rotulo: string
  variante?: 'primario' | 'texto'
  enviando: boolean
  aoEnviar: (arquivo: File) => Promise<void>
}

/**
 * Foto de evidência do serviço em dois passos: escolher (com prévia) e só então
 * confirmar o envio, que torna a foto definitiva. "Cancelar" descarta a escolha
 * e permite anexar outra.
 */
export function EnvioFotoEvidencia({ rotulo, variante = 'primario', enviando, aoEnviar }: EnvioFotoEvidenciaProps) {
  const [escolhida, setEscolhida] = useState<File | null>(null)
  const [preparando, setPreparando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  const previa = useMemo(() => (escolhida ? URL.createObjectURL(escolhida) : null), [escolhida])
  useEffect(() => () => {
    if (previa) URL.revokeObjectURL(previa)
  }, [previa])

  async function aoEscolher(original: File) {
    setErro(null)
    setPreparando(true)
    const { arquivo, erro: erroPreparo } = await prepararFoto(original)
    setPreparando(false)
    if (erroPreparo || !arquivo) {
      setErro(erroPreparo)
      return
    }
    setEscolhida(arquivo)
  }

  async function aoConfirmar() {
    if (!escolhida) return
    setErro(null)
    try {
      await aoEnviar(escolhida)
      setEscolhida(null)
    } catch (falha) {
      setErro(mensagemDoErro(falha))
    }
  }

  return (
    <div className="envio-evidencia">
      {erro && <Alerta tipo="erro">{erro}</Alerta>}
      {escolhida && previa ? (
        <>
          <img className="foto-evidencia" src={previa} alt="Prévia da foto escolhida" />
          <p className="abreviado">Confira a foto. Depois de confirmada, ela não poderá ser trocada.</p>
          <div className="botoes-inline">
            <Botao variante="sucesso" carregando={enviando} onClick={() => void aoConfirmar()}>
              Confirmar foto
            </Botao>
            <Botao variante="secundario" disabled={enviando} onClick={() => setEscolhida(null)}>
              Cancelar
            </Botao>
          </div>
        </>
      ) : (
        <div className="botoes-inline">
          <BotoesFotoUnica
            rotulo={rotulo}
            camera="environment"
            variante={variante}
            carregando={preparando}
            aoEscolher={(arquivo) => void aoEscolher(arquivo)}
          />
        </div>
      )}
    </div>
  )
}
