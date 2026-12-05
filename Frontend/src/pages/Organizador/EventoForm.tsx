import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { CampoArea, CampoTexto } from '../../components/FormField'
import { CarrosselFotos } from '../../components/CarrosselFotos'
import { EditorFotos, itensDeUrls, montarEnvioFotos, type ItemFoto } from '../../components/EditorFotos'
import { LoadingPagina } from '../../components/Loading'
import { Modal } from '../../components/Modal'
import { ProgressoEnvio, percentualDoEnvio } from '../../components/ProgressoEnvio'
import { FiltroCarroForm } from '../../components/FiltroCarroForm'
import {
  estadoParaFiltro,
  estadoVazio,
  faixasInvertidas,
  filtroParaEstado,
  type EstadoFiltro,
} from '../../components/filtroCarro'
import { atualizarEventoParcial, buscarMeuEvento, criarEvento, salvarFotosEvento } from '../../api/eventos'
import { useForm } from '../../hooks/useForm'
import { useToast } from '../../context/ToastContext'
import type { EventoPatchDTO, EventoRegistroDTO, EventoRespostaDTO, FiltroCarroDTO } from '../../types/api'
import { extrairErro, mensagemDoErro } from '../../utils/erros'
import { formatarDataHora } from '../../utils/formatadores'
import {
  agoraIsoMinutos,
  apenasDigitos,
  dataHoraBrasileiraParaIso,
  isoParaDataHoraBrasileira,
  mascaraDataHora,
} from '../../utils/validacoes'

interface FormEvento {
  nome: string
  descricao: string
  preco: string
  limiteParticipantes: string
  rua: string
  numero: string
  complemento: string
  bairro: string
  cidade: string
  uf: string
  cep: string
  dataHoraInicio: string
  dataHoraFim: string
}

const FORM_VAZIO: FormEvento = {
  nome: '',
  descricao: '',
  preco: '',
  limiteParticipantes: '',
  rua: '',
  numero: '',
  complemento: '',
  bairro: '',
  cidade: '',
  uf: '',
  cep: '',
  dataHoraInicio: '',
  dataHoraFim: '',
}

function eventoParaForm(evento: EventoRespostaDTO): FormEvento {
  return {
    nome: evento.nome,
    descricao: evento.descricao,
    preco: String(evento.preco),
    limiteParticipantes: String(evento.limiteParticipantes),
    rua: evento.rua,
    numero: evento.numero,
    complemento: evento.complemento ?? '',
    bairro: evento.bairro,
    cidade: evento.cidade,
    uf: evento.uf,
    cep: evento.cep,
    dataHoraInicio: isoParaDataHoraBrasileira(evento.dataHoraInicio),
    dataHoraFim: isoParaDataHoraBrasileira(evento.dataHoraFim),
  }
}

function formParaRegistro(v: FormEvento, filtroCarro: FiltroCarroDTO): EventoRegistroDTO {
  return {
    nome: v.nome.trim(),
    descricao: v.descricao.trim(),
    preco: Number(v.preco),
    limiteParticipantes: Number(v.limiteParticipantes),
    rua: v.rua.trim(),
    numero: v.numero.trim(),
    complemento: v.complemento.trim() || null,
    bairro: v.bairro.trim(),
    cidade: v.cidade.trim(),
    uf: v.uf.trim().toUpperCase(),
    cep: v.cep.trim(),
    // Campos em dd/mm/aaaa hh:mm (validados antes com datasDigitadasValidas).
    dataHoraInicio: dataHoraBrasileiraParaIso(v.dataHoraInicio) ?? '',
    dataHoraFim: dataHoraBrasileiraParaIso(v.dataHoraFim) ?? '',
    // Critérios desmarcados vão vazios: sem nenhum critério, o evento fica aberto a todos.
    filtroCarro,
  }
}

/**
 * F29 — criar evento (dados + fotos no mesmo envio; a 1ª foto é a capa). O endereço é
 * localizado no mapa antes de gravar; datas no futuro; fim depois do início.
 * F31 — editar: "Salvar alterações" envia só os dados alterados (o endereço só é
 * relocalizado se mudou); as fotos são editadas à parte pelo botão "Editar fotos".
 */
export function EventoForm() {
  const { idEvento } = useParams()
  const navigate = useNavigate()
  const { toast } = useToast()
  const { valores, setValor, reset, errosCampos, setErrosCampos } = useForm<FormEvento>(FORM_VAZIO)

  const [original, setOriginal] = useState<EventoRespostaDTO | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)
  // Fotos: na criação ficam no formulário; na edição, no modal "Editar fotos".
  const [itensFotos, setItensFotos] = useState<ItemFoto[]>([])
  const [preparandoFotos, setPreparandoFotos] = useState(false)
  const [progresso, setProgresso] = useState<number | null>(null)
  const [editandoFotos, setEditandoFotos] = useState(false)
  const [salvandoFotos, setSalvandoFotos] = useState(false)
  const [erroFotos, setErroFotos] = useState<string | null>(null)
  const [filtro, setFiltro] = useState<EstadoFiltro>(estadoVazio())

  const ehEdicao = !!idEvento

  useEffect(() => {
    if (!idEvento) {
      setCarregando(false)
      return
    }
    let cancelado = false
    buscarMeuEvento(idEvento)
      .then((resposta) => {
        if (cancelado) return
        setOriginal(resposta.data)
        reset(eventoParaForm(resposta.data))
        setFiltro(filtroParaEstado(resposta.data.filtroCarro))
      })
      .catch((erro) => {
        if (!cancelado) setMensagem(mensagemDoErro(erro))
      })
      .finally(() => {
        if (!cancelado) setCarregando(false)
      })
    return () => {
      cancelado = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [idEvento])

  function tratarErro(erro: unknown) {
    const normalizado = extrairErro(erro)
    if (normalizado.campos) {
      setErrosCampos(normalizado.campos)
      setMensagem(null)
    } else {
      setMensagem(mensagemDoErro(erro))
    }
  }

  /**
   * Compara data E hora com o momento atual (não só o dia). Mostra o horário que o
   * campo entendeu — ex.: um "12:00" lido como meia-noite fica evidente.
   * Mostra o erro nos campos e devolve false quando alguma data/hora já passou.
   */
  function exigirFuturo(datas: { dataHoraInicio?: string | null; dataHoraFim?: string | null }): boolean {
    const agora = agoraIsoMinutos()
    const erros: Record<string, string> = {}
    ;(['dataHoraInicio', 'dataHoraFim'] as const).forEach((campo) => {
      const valor = datas[campo]
      if (!valor || valor.slice(0, 16) > agora) return
      const rotulo = campo === 'dataHoraInicio' ? 'O início' : 'O término'
      erros[campo] =
        `${rotulo} precisa ser depois de agora (${formatarDataHora(agora)}). Você informou ${formatarDataHora(valor)}.`
    })
    if (Object.keys(erros).length === 0) return true
    setErrosCampos(erros)
    return false
  }

  /** Data/hora digitada incompleta ou impossível (ex.: 31/02, 25:00) → erro no próprio campo. */
  function datasDigitadasValidas(): boolean {
    const erros: Record<string, string> = {}
    ;(['dataHoraInicio', 'dataHoraFim'] as const).forEach((campo) => {
      if (dataHoraBrasileiraParaIso(valores[campo]) === null) {
        erros[campo] = 'Data/hora inválida. Use o formato dd/mm/aaaa hh:mm, por exemplo 25/12/2026 14:30.'
      }
    })
    if (Object.keys(erros).length === 0) return true
    setErrosCampos(erros)
    return false
  }

  /** Espelho de UX da faixa invertida (a regra final é o 422 do backend). */
  function filtroValido(dto: FiltroCarroDTO): boolean {
    const invertidas = faixasInvertidas(dto)
    if (invertidas.length > 0) {
      setMensagem(`Carros aceitos: faixa invertida (mínimo maior que o máximo) em ${invertidas.join(', ')}.`)
      return false
    }
    return true
  }

  async function aoCriar(evento: FormEvent) {
    evento.preventDefault()
    setMensagem(null)
    setErrosCampos({})

    // Espelho de UX (a regra final é o backend: 422 fim ≤ início; @Future na criação).
    if (!datasDigitadasValidas()) return
    const inicio = dataHoraBrasileiraParaIso(valores.dataHoraInicio) ?? ''
    const fim = dataHoraBrasileiraParaIso(valores.dataHoraFim) ?? ''
    if (!exigirFuturo({ dataHoraInicio: inicio, dataHoraFim: fim })) return
    if (inicio && fim && fim <= inicio) {
      setMensagem('A data/hora de término do evento não pode ser igual ou anterior à data de início.')
      return
    }

    const dtoFiltro = estadoParaFiltro(filtro)
    if (!filtroValido(dtoFiltro)) return

    if (preparandoFotos) return
    setEnviando(true)
    const { arquivos } = montarEnvioFotos(itensFotos)
    try {
      const resposta = await criarEvento(formParaRegistro(valores, dtoFiltro), arquivos, (e) =>
        arquivos.length > 0 ? setProgresso(percentualDoEnvio(e)) : undefined,
      )
      toast('sucesso', 'Evento criado com sucesso!')
      navigate(`/meus-eventos/${resposta.data.idEvento}`)
    } catch (erro) {
      tratarErro(erro)
    } finally {
      setEnviando(false)
      setProgresso(null)
    }
  }

  /** Edição: envia apenas os dados alterados. As fotos são salvas à parte ("Editar fotos"). */
  async function aoSalvarAlteracoes(evento: FormEvent) {
    evento.preventDefault()
    if (!idEvento || !original) return
    setMensagem(null)
    setErrosCampos({})
    if (!datasDigitadasValidas()) return

    const dtoFiltro = estadoParaFiltro(filtro)
    if (!filtroValido(dtoFiltro)) return

    const patch: EventoPatchDTO = {}
    const atual = formParaRegistro(valores, dtoFiltro)
    const comparar = (campo: keyof EventoRegistroDTO, anterior: unknown, novo: unknown) => {
      if (JSON.stringify(anterior) !== JSON.stringify(novo)) {
        ;(patch as Record<string, unknown>)[campo] = novo
      }
    }
    comparar('nome', original.nome, atual.nome)
    comparar('descricao', original.descricao, atual.descricao)
    comparar('preco', original.preco, atual.preco)
    comparar('limiteParticipantes', original.limiteParticipantes, atual.limiteParticipantes)
    comparar('rua', original.rua, atual.rua)
    comparar('numero', original.numero, atual.numero)
    comparar('complemento', original.complemento, atual.complemento)
    comparar('bairro', original.bairro, atual.bairro)
    comparar('cidade', original.cidade, atual.cidade)
    comparar('uf', original.uf, atual.uf)
    comparar('cep', original.cep, atual.cep)
    comparar('dataHoraInicio', original.dataHoraInicio, atual.dataHoraInicio)
    comparar('dataHoraFim', original.dataHoraFim, atual.dataHoraFim)
    // Datas alteradas: data E hora precisam ser depois de agora (as não alteradas ficam como estão).
    if (!exigirFuturo({ dataHoraInicio: patch.dataHoraInicio, dataHoraFim: patch.dataHoraFim })) return
    if (atual.dataHoraInicio && atual.dataHoraFim && atual.dataHoraFim <= atual.dataHoraInicio) {
      setMensagem('A data/hora de término do evento não pode ser igual ou anterior à data de início.')
      return
    }
    // Filtro: compara as formas normalizadas; se mudou, vai inteiro (vazio = aberto a todos).
    comparar('filtroCarro', estadoParaFiltro(filtroParaEstado(original.filtroCarro)), atual.filtroCarro)

    if (Object.keys(patch).length === 0) {
      toast('info', 'Nenhuma alteração para salvar.')
      return
    }

    setEnviando(true)
    try {
      await atualizarEventoParcial(idEvento, patch)
      toast('sucesso', 'Evento atualizado.')
      navigate(`/meus-eventos/${idEvento}`)
    } catch (erro) {
      tratarErro(erro)
    } finally {
      setEnviando(false)
    }
  }

  function abrirEditorFotos() {
    setItensFotos(itensDeUrls(original?.urlFotoEvento))
    setErroFotos(null)
    setEditandoFotos(true)
  }

  function fecharEditorFotos() {
    if (salvandoFotos) return
    setEditandoFotos(false)
    setItensFotos([])
  }

  /** Edição: salva a lista final de fotos (ordem, capa, trocas e remoções) sem mexer nos dados. */
  async function aoSalvarFotos() {
    if (!idEvento || preparandoFotos) return
    setErroFotos(null)
    setSalvandoFotos(true)
    const { fotos, arquivos } = montarEnvioFotos(itensFotos)
    try {
      const resposta = await salvarFotosEvento(idEvento, fotos, arquivos, (e) =>
        arquivos.length > 0 ? setProgresso(percentualDoEnvio(e)) : undefined,
      )
      setOriginal(resposta.data)
      setEditandoFotos(false)
      setItensFotos([])
      toast('sucesso', 'Fotos atualizadas.')
    } catch (erro) {
      setErroFotos(mensagemDoErro(erro))
    } finally {
      setSalvandoFotos(false)
      setProgresso(null)
    }
  }

  if (carregando) return <LoadingPagina rotulo="Carregando formulário..." />

  return (
    <div>
      <div className="titulo-pagina">
        <h1>{ehEdicao ? 'Editar evento' : 'Criar evento'}</h1>
        {ehEdicao && (
          <Botao variante="secundario" onClick={() => navigate(`/meus-eventos/${idEvento}`)}>
            ← Voltar ao detalhe
          </Botao>
        )}
      </div>

      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      <form className="form-secao" onSubmit={ehEdicao ? aoSalvarAlteracoes : aoCriar}>
        <h2>Dados do evento</h2>
        <div className="form-grid">
          <CampoTexto
            id="nome"
            rotulo="Nome (até 50 caracteres)"
            obrigatorio
            maxLength={50}
            value={valores.nome}
            erro={errosCampos.nome}
            onChange={(e) => setValor('nome', e.target.value)}
          />
          <CampoTexto
            id="preco"
            rotulo="Preço (R$, pode ser 0,00)"
            obrigatorio
            type="number"
            step="0.01"
            min="0"
            value={valores.preco}
            erro={errosCampos.preco}
            onChange={(e) => setValor('preco', e.target.value)}
          />
          <CampoTexto
            id="limiteParticipantes"
            rotulo="Limite de participantes (mínimo 1)"
            obrigatorio
            type="number"
            min="1"
            value={valores.limiteParticipantes}
            erro={errosCampos.limiteParticipantes}
            onChange={(e) => setValor('limiteParticipantes', e.target.value)}
          />
          <div className="campo-largo">
            <CampoArea
              id="descricao"
              rotulo="Descrição (até 1000 caracteres)"
              obrigatorio
              maxLength={1000}
              rows={4}
              value={valores.descricao}
              erro={errosCampos.descricao}
              onChange={(e) => setValor('descricao', e.target.value)}
            />
          </div>
        </div>

        <h2>Endereço (usado para mostrar o evento no mapa)</h2>
        <div className="help-bloco">
          Ao salvar, o endereço completo (rua, número, bairro, cidade, UF e CEP) é localizado no mapa. Isso pode
          levar alguns segundos.
        </div>
        <div className="form-grid">
          <div className="campo-largo">
            <CampoTexto
              id="rua"
              rotulo="Rua (até 100 caracteres)"
              obrigatorio
              maxLength={100}
              value={valores.rua}
              erro={errosCampos.rua}
              onChange={(e) => setValor('rua', e.target.value)}
            />
          </div>
          <CampoTexto
            id="numero"
            rotulo="Número (até 5 caracteres)"
            obrigatorio
            maxLength={5}
            value={valores.numero}
            erro={errosCampos.numero}
            onChange={(e) => setValor('numero', e.target.value)}
          />
          <CampoTexto
            id="complemento"
            rotulo="Complemento (opcional, até 50 caracteres)"
            maxLength={50}
            value={valores.complemento}
            erro={errosCampos.complemento}
            onChange={(e) => setValor('complemento', e.target.value)}
          />
          <CampoTexto
            id="bairro"
            rotulo="Bairro (até 50 caracteres)"
            obrigatorio
            maxLength={50}
            value={valores.bairro}
            erro={errosCampos.bairro}
            onChange={(e) => setValor('bairro', e.target.value)}
          />
          <CampoTexto
            id="cidade"
            rotulo="Cidade (até 50 caracteres)"
            obrigatorio
            maxLength={50}
            value={valores.cidade}
            erro={errosCampos.cidade}
            onChange={(e) => setValor('cidade', e.target.value)}
          />
          <CampoTexto
            id="uf"
            rotulo="UF (2 letras)"
            obrigatorio
            maxLength={2}
            value={valores.uf}
            erro={errosCampos.uf}
            onChange={(e) => setValor('uf', e.target.value.toUpperCase())}
          />
          <CampoTexto
            id="cep"
            rotulo="CEP (8 dígitos)"
            obrigatorio
            inputMode="numeric"
            value={valores.cep}
            erro={errosCampos.cep}
            onChange={(e) => setValor('cep', apenasDigitos(e.target.value, 8))}
          />
        </div>

        <h2>Datas</h2>
        <div className="form-grid">
          <CampoTexto
            id="dataHoraInicio"
            rotulo="Data/hora de início"
            obrigatorio
            inputMode="numeric"
            placeholder="dd/mm/aaaa hh:mm"
            maxLength={16}
            value={valores.dataHoraInicio}
            erro={errosCampos.dataHoraInicio}
            onChange={(e) => setValor('dataHoraInicio', mascaraDataHora(e.target.value, valores.dataHoraInicio))}
            ajuda={
              ehEdicao
                ? 'O início de um evento que já começou não pode ser alterado.'
                : 'Data e hora depois de agora (pode ser hoje, num horário futuro).'
            }
          />
          <CampoTexto
            id="dataHoraFim"
            rotulo="Data/hora de fim"
            obrigatorio
            inputMode="numeric"
            placeholder="dd/mm/aaaa hh:mm"
            maxLength={16}
            value={valores.dataHoraFim}
            erro={errosCampos.dataHoraFim}
            onChange={(e) => setValor('dataHoraFim', mascaraDataHora(e.target.value, valores.dataHoraFim))}
            ajuda="Deve ser posterior ao início."
          />
        </div>

        <h2>Carros aceitos no evento (opcional)</h2>
        <div className="help-bloco">
          Marque as características de carro que o evento aceita; o que ficar desmarcado aceita qualquer valor. Sem
          nenhuma marcação, o evento é aberto a todos. Os clubes cujo gosto cabe nestes critérios exibem o evento na
          aba Eventos.
        </div>
        <FiltroCarroForm valor={filtro} aoMudar={setFiltro} idBase="evento" />

        <h2>Fotos</h2>
        {ehEdicao && original ? (
          <div className="form-fotos-edicao">
            <p className="abreviado">
              As fotos são salvas separadamente dos dados do evento. A primeira foto é a capa.
            </p>
            <div className="form-fotos-carrossel">
              <CarrosselFotos fotos={original.urlFotoEvento} alt={original.nome} />
            </div>
            <div className="form-acoes">
              <Botao variante="secundario" onClick={abrirEditorFotos}>
                Editar fotos
              </Botao>
            </div>
          </div>
        ) : (
          <>
            <p className="abreviado">A primeira foto é a capa do evento. Você pode mudar a ordem antes de criar.</p>
            <EditorFotos
              itens={itensFotos}
              aoMudar={setItensFotos}
              aoPreparar={setPreparandoFotos}
              descricao={valores.nome.trim() || 'Evento'}
            />
            <ProgressoEnvio percentual={progresso} />
          </>
        )}

        <div className="form-acoes">
          {!ehEdicao && (
            <Botao type="submit" carregando={enviando || preparandoFotos}>
              Criar evento
            </Botao>
          )}
          {ehEdicao && (
            <Botao type="submit" carregando={enviando}>
              Salvar alterações
            </Botao>
          )}
          <Botao variante="texto" onClick={() => navigate(ehEdicao ? `/meus-eventos/${idEvento}` : '/meus-eventos')}>
            Cancelar
          </Botao>
        </div>
      </form>

      {ehEdicao && original && (
        <Modal
          aberto={editandoFotos}
          titulo="Editar fotos"
          largo
          confirmarRotulo="Salvar fotos"
          confirmarCarregando={salvandoFotos || preparandoFotos}
          aoConfirmar={() => void aoSalvarFotos()}
          aoFechar={fecharEditorFotos}
        >
          {erroFotos && <Alerta tipo="erro">{erroFotos}</Alerta>}
          <EditorFotos
            itens={itensFotos}
            aoMudar={setItensFotos}
            aoPreparar={setPreparandoFotos}
            descricao={original.nome}
          />
          <ProgressoEnvio percentual={progresso} />
        </Modal>
      )}
    </div>
  )
}
