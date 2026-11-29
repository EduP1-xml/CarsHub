import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { LoadingPagina } from '../../components/Loading'
import { Modal } from '../../components/Modal'
import {
  atualizarServicosOfertados,
  buscarServicosOfertados,
  simularServicosOfertados,
} from '../../api/mecanicos'
import { useToast } from '../../context/ToastContext'
import type { ImpactoServicosOfertadosDTO, ServicosOfertados as Servico } from '../../types/api'
import { LABEL_SERVICOS_OFERTADOS, OPCOES_SERVICOS_OFERTADOS } from '../../utils/enums'
import { extrairErro, mensagemDoErro } from '../../utils/erros'

type Etapa = 'edicao' | 'metricas' | 'confirmacao'

function mesmaLista(a: Servico[], b: Servico[]): boolean {
  return a.length === b.length && a.every((s) => b.includes(s))
}

/**
 * Serviços ofertados do mecânico (saiu de Meu Perfil).
 * Salvar = simulação (métricas do que ganha/perde) → "Tem certeza?" SIM/NÃO → PUT.
 * Serviço PENDENTE/CHEGOU bloqueia a alteração (pop-up); o backend confirma com 409.
 */
export function ServicosOfertados() {
  const { toast } = useToast()
  const [salvos, setSalvos] = useState<Servico[]>([])
  const [selecionados, setSelecionados] = useState<Servico[]>([])
  const [bloqueado, setBloqueado] = useState(false)
  const [popupBloqueio, setPopupBloqueio] = useState(false)
  const [mensagemBloqueio, setMensagemBloqueio] = useState<string | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)
  const [etapa, setEtapa] = useState<Etapa>('edicao')
  const [impacto, setImpacto] = useState<ImpactoServicosOfertadosDTO | null>(null)
  const [simulando, setSimulando] = useState(false)
  const [salvando, setSalvando] = useState(false)

  async function carregar() {
    setCarregando(true)
    setErro(null)
    try {
      const { data } = await buscarServicosOfertados()
      setSalvos(data.servicosOfertados)
      setSelecionados(data.servicosOfertados)
      setBloqueado(data.possuiServicoAtivo)
      if (data.possuiServicoAtivo) setPopupBloqueio(true)
    } catch (e) {
      setErro(mensagemDoErro(e))
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => {
    void carregar()
  }, [])

  /**
   * 409 pode ser bloqueio (serviço ativo) ou trava concorrente: confere o estado real
   * no GET — ativo → pop-up de bloqueio; senão → alerta com a mensagem do backend.
   */
  async function tratarErro(e: unknown) {
    const normalizado = extrairErro(e)
    setEtapa('edicao')
    if (normalizado.status === 409) {
      try {
        const { data } = await buscarServicosOfertados()
        if (data.possuiServicoAtivo) {
          setBloqueado(true)
          setMensagemBloqueio(normalizado.mensagem)
          setPopupBloqueio(true)
          return
        }
      } catch {
        // cai no alerta abaixo
      }
    }
    setErro(mensagemDoErro(e))
  }

  function alternar(servico: Servico) {
    setSelecionados((atual) =>
      atual.includes(servico) ? atual.filter((s) => s !== servico) : [...atual, servico],
    )
  }

  async function aoSalvar() {
    setErro(null)
    setSimulando(true)
    try {
      const { data } = await simularServicosOfertados(selecionados)
      setImpacto(data)
      setEtapa('metricas')
    } catch (e) {
      await tratarErro(e)
    } finally {
      setSimulando(false)
    }
  }

  async function aoConfirmar() {
    setSalvando(true)
    try {
      const { data } = await atualizarServicosOfertados(selecionados)
      setEtapa('edicao')
      setSalvos(data.servicosOfertados)
      setSelecionados(data.servicosOfertados)
      toast(
        'sucesso',
        `Serviços atualizados: +${data.chamadosAdicionados} chamado(s), -${data.chamadosRemovidos} chamado(s), ` +
          `${data.propostasRetiradas} proposta(s) retirada(s).`,
      )
    } catch (e) {
      await tratarErro(e)
    } finally {
      setSalvando(false)
    }
  }

  if (carregando) return <LoadingPagina rotulo="Carregando serviços ofertados..." />

  const alterou = !mesmaLista(salvos, selecionados)
  const adicionados = selecionados.filter((s) => !salvos.includes(s))
  const removidos = salvos.filter((s) => !selecionados.includes(s))

  return (
    <div>
      <div className="titulo-pagina">
        <h1>Serviços ofertados</h1>
      </div>

      <div className="form-secao">
        {erro && <Alerta tipo="erro">{erro}</Alerta>}
        {bloqueado && (
          <Alerta tipo="erro">
            Você tem serviço em andamento. A alteração fica liberada quando não houver nenhum serviço ativo.{' '}
            <Link to="/meus-servicos">Ver minha fila</Link>
          </Alerta>
        )}

        <p>
          Os chamados que aparecem para você dependem destes serviços. Você só vê chamados cujos serviços pedidos você
          oferta por completo.
        </p>

        <div className="chips" style={{ marginTop: 6 }}>
          {OPCOES_SERVICOS_OFERTADOS.map((servico) => {
            const marcado = selecionados.includes(servico)
            return (
              <label
                key={servico}
                className={`chip chip-clicavel${marcado ? ' chip-marcado' : ''}`}
                style={bloqueado ? { opacity: 0.6, cursor: 'not-allowed' } : undefined}
              >
                <input
                  type="checkbox"
                  checked={marcado}
                  disabled={bloqueado}
                  onChange={() => alternar(servico)}
                  style={{ marginRight: 4 }}
                />
                {LABEL_SERVICOS_OFERTADOS[servico]}
              </label>
            )
          })}
        </div>
        {selecionados.length === 0 && <span className="campo-erro">Selecione ao menos 1 serviço.</span>}

        <div className="form-acoes" style={{ marginTop: 16 }}>
          <Botao
            carregando={simulando}
            disabled={bloqueado || !alterou || selecionados.length === 0}
            onClick={() => void aoSalvar()}
          >
            Salvar alterações
          </Botao>
          <Botao variante="secundario" disabled={!alterou || bloqueado} onClick={() => setSelecionados(salvos)}>
            Desfazer
          </Botao>
        </div>
      </div>

      {/* Etapa 1: métricas do que ganha e perde com a troca */}
      <Modal
        aberto={etapa === 'metricas' && impacto !== null}
        titulo="Impacto da alteração"
        confirmarRotulo="Continuar"
        aoConfirmar={() => setEtapa('confirmacao')}
        aoFechar={() => setEtapa('edicao')}
      >
        {impacto && (
          <>
            {adicionados.length > 0 && (
              <p>
                <strong>Marcados:</strong> {adicionados.map((s) => LABEL_SERVICOS_OFERTADOS[s]).join(', ')}
              </p>
            )}
            {removidos.length > 0 && (
              <p>
                <strong>Desmarcados:</strong> {removidos.map((s) => LABEL_SERVICOS_OFERTADOS[s]).join(', ')}
              </p>
            )}
            <ul>
              <li>
                Você passará a ver <strong>{impacto.chamadosAdicionados}</strong> chamado(s) aberto(s).
              </li>
              <li>
                Você deixará de ver <strong>{impacto.chamadosRemovidos}</strong> chamado(s) aberto(s).
              </li>
              <li>
                <strong>{impacto.propostasRetiradas}</strong> proposta(s) sua(s) aguardando resposta será(ão)
                retirada(s).
              </li>
            </ul>
            <p className="campo-ajuda">
              Propostas em chamados cujos serviços você continua ofertando permanecem.
            </p>
          </>
        )}
      </Modal>

      {/* Etapa 2: confirmação final */}
      <Modal
        aberto={etapa === 'confirmacao'}
        titulo="Confirmar alterações"
        confirmarRotulo="SIM"
        cancelarRotulo="NÃO"
        confirmarCarregando={salvando}
        aoConfirmar={() => void aoConfirmar()}
        aoFechar={() => setEtapa('edicao')}
      >
        <p>Tem certeza que quer fazer as alterações?</p>
      </Modal>

      {/* Bloqueio: serviço PENDENTE/CHEGOU em andamento */}
      <Modal
        aberto={popupBloqueio}
        titulo="Alteração bloqueada"
        cancelarRotulo="Entendi"
        aoFechar={() => setPopupBloqueio(false)}
      >
        <p>
          {mensagemBloqueio ??
            'Você tem serviço em andamento (pendente ou no local). Finalize-o para poder alterar os serviços ofertados.'}
        </p>
        <p>
          <Link to="/meus-servicos">Ver minha fila</Link>
        </p>
      </Modal>
    </div>
  )
}
