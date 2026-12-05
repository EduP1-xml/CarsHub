import { useEffect, useState, type FormEvent } from 'react'
import { useParams } from 'react-router-dom'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { CampoSelect, CampoTexto } from '../../components/FormField'
import { CarrosselFotos } from '../../components/CarrosselFotos'
import { EditorFotos, itensDeUrls, montarEnvioFotos, type ItemFoto } from '../../components/EditorFotos'
import { LoadingPagina } from '../../components/Loading'
import { Modal } from '../../components/Modal'
import { ProgressoEnvio, percentualDoEnvio } from '../../components/ProgressoEnvio'
import { atualizarCarroParcial, buscarCarro, registrarCarro, salvarFotosCarro } from '../../api/carros'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import { useForm } from '../../hooks/useForm'
import { useVoltar, useVoltarPara } from '../../hooks/useNavegacao'
import type {
  CarroPatchDTO,
  CarroRegistroDTO,
  CarroRespostaDTO,
  TipoAlimentacao,
  TipoCambio,
  TipoCarroceria,
  TipoCombustivel,
  TipoDirecao,
  TipoFreio,
  TipoInjecao,
  TipoMaterialRevestimentoInterno,
  TipoMotor,
  TipoRoda,
  TipoSuspensao,
  TipoTracao,
} from '../../types/api'
import {
  CORES,
  MARCAS,
  descreverCarro,
  modeloPertenceAMarca,
  modelosDaMarca,
  rotuloCor,
  rotuloMarca,
  rotuloModelo,
  type Cor,
  type Marca,
  type Modelo,
} from '../../utils/catalogoCarro'
import {
  LABEL_ALIMENTACAO,
  LABEL_CAMBIO,
  LABEL_CARROCERIA,
  LABEL_COMBUSTIVEL,
  LABEL_DIRECAO,
  LABEL_FREIO,
  LABEL_INJECAO,
  LABEL_MOTOR,
  LABEL_REVESTIMENTO,
  LABEL_RODA,
  LABEL_SUSPENSAO,
  LABEL_TRACAO,
} from '../../utils/enums'
import { extrairErro, mensagemDoErro } from '../../utils/erros'
import { apenasAlfanumericos } from '../../utils/validacoes'

interface FormCarro {
  marca: Marca | ''
  modelo: Modelo | ''
  carroceria: TipoCarroceria | ''
  ano: string
  cor: Cor | ''
  quantidadeCilindros: string
  motor: TipoMotor | ''
  litragemMotor: string
  injecao: TipoInjecao | ''
  alimentacao: TipoAlimentacao | ''
  combustivel: TipoCombustivel | ''
  cambio: TipoCambio | ''
  tracao: TipoTracao | ''
  suspensao: TipoSuspensao | ''
  freio: TipoFreio | ''
  direcao: TipoDirecao | ''
  roda: TipoRoda | ''
  aro: string
  numeroPortas: string
  numeroAssentos: string
  materialRevestimentoInterno: TipoMaterialRevestimentoInterno | ''
  placa: string
  vidrosEletricos: boolean
  som: boolean
  arCondicionado: boolean
  tetoSolar: boolean
}

const FORM_VAZIO: FormCarro = {
  marca: '',
  modelo: '',
  carroceria: '',
  ano: '',
  cor: '',
  quantidadeCilindros: '',
  motor: '',
  litragemMotor: '',
  injecao: '',
  alimentacao: '',
  combustivel: '',
  cambio: '',
  tracao: '',
  suspensao: '',
  freio: '',
  direcao: '',
  roda: '',
  aro: '',
  numeroPortas: '',
  numeroAssentos: '',
  materialRevestimentoInterno: '',
  placa: '',
  vidrosEletricos: false,
  som: false,
  arCondicionado: false,
  tetoSolar: false,
}

/** Marca, modelo e cor: listas do catálogo (utils/catalogoCarro), como nos classificados. */
const OPCOES_MARCA = MARCAS.map((valor) => ({ valor, rotulo: rotuloMarca(valor) }))
const OPCOES_COR = CORES.map((valor) => ({ valor, rotulo: rotuloCor(valor) }))

/** Modelos da marca escolhida e, por último, "Outro modelo" (vale para qualquer marca). */
function opcoesModelo(marca: Marca | ''): { valor: string; rotulo: string }[] {
  if (!marca) return []
  return [...modelosDaMarca(marca), 'OUTRO' as Modelo].map((valor) => ({ valor, rotulo: rotuloModelo(valor) }))
}

const OPCOES = {
  carroceria: Object.entries(LABEL_CARROCERIA).map(([valor, rotulo]) => ({ valor, rotulo })),
  motor: Object.entries(LABEL_MOTOR).map(([valor, rotulo]) => ({ valor, rotulo })),
  injecao: Object.entries(LABEL_INJECAO).map(([valor, rotulo]) => ({ valor, rotulo })),
  alimentacao: Object.entries(LABEL_ALIMENTACAO).map(([valor, rotulo]) => ({ valor, rotulo })),
  combustivel: Object.entries(LABEL_COMBUSTIVEL).map(([valor, rotulo]) => ({ valor, rotulo })),
  cambio: Object.entries(LABEL_CAMBIO).map(([valor, rotulo]) => ({ valor, rotulo })),
  tracao: Object.entries(LABEL_TRACAO).map(([valor, rotulo]) => ({ valor, rotulo })),
  suspensao: Object.entries(LABEL_SUSPENSAO).map(([valor, rotulo]) => ({ valor, rotulo })),
  freio: Object.entries(LABEL_FREIO).map(([valor, rotulo]) => ({ valor, rotulo })),
  direcao: Object.entries(LABEL_DIRECAO).map(([valor, rotulo]) => ({ valor, rotulo })),
  roda: Object.entries(LABEL_RODA).map(([valor, rotulo]) => ({ valor, rotulo })),
  revestimento: Object.entries(LABEL_REVESTIMENTO).map(([valor, rotulo]) => ({ valor, rotulo })),
}

function carroParaForm(carro: CarroRespostaDTO): FormCarro {
  return {
    marca: carro.marca,
    modelo: carro.modelo,
    carroceria: carro.carroceria,
    ano: String(carro.ano),
    cor: carro.cor,
    quantidadeCilindros: String(carro.quantidadeCilindros),
    motor: carro.motor,
    litragemMotor: String(carro.litragemMotor),
    injecao: carro.injecao,
    alimentacao: carro.alimentacao,
    combustivel: carro.combustivel,
    cambio: carro.cambio,
    tracao: carro.tracao,
    suspensao: carro.suspensao,
    freio: carro.freio,
    direcao: carro.direcao,
    roda: carro.roda,
    aro: String(carro.aro),
    numeroPortas: String(carro.numeroPortas),
    numeroAssentos: String(carro.numeroAssentos),
    materialRevestimentoInterno: carro.materialRevestimentoInterno,
    placa: carro.placa,
    vidrosEletricos: carro.vidrosEletricos,
    som: carro.som,
    arCondicionado: carro.arCondicionado,
    tetoSolar: carro.tetoSolar,
  }
}

function formParaRegistro(v: FormCarro): CarroRegistroDTO {
  return {
    marca: v.marca as Marca,
    modelo: v.modelo as Modelo,
    carroceria: v.carroceria as TipoCarroceria,
    ano: Number(v.ano),
    cor: v.cor as Cor,
    quantidadeCilindros: Number(v.quantidadeCilindros),
    motor: v.motor as TipoMotor,
    litragemMotor: Number(v.litragemMotor),
    injecao: v.injecao as TipoInjecao,
    alimentacao: v.alimentacao as TipoAlimentacao,
    combustivel: v.combustivel as TipoCombustivel,
    cambio: v.cambio as TipoCambio,
    tracao: v.tracao as TipoTracao,
    suspensao: v.suspensao as TipoSuspensao,
    freio: v.freio as TipoFreio,
    direcao: v.direcao as TipoDirecao,
    roda: v.roda as TipoRoda,
    aro: Number(v.aro),
    numeroPortas: Number(v.numeroPortas),
    numeroAssentos: Number(v.numeroAssentos),
    materialRevestimentoInterno: v.materialRevestimentoInterno as TipoMaterialRevestimentoInterno,
    placa: v.placa.trim(),
    vidrosEletricos: v.vidrosEletricos,
    som: v.som,
    arCondicionado: v.arCondicionado,
    tetoSolar: v.tetoSolar,
  }
}

/**
 * F13 — cadastrar carro (dados + fotos no mesmo envio; a 1ª foto é a capa) e editar.
 * Na edição, dados e fotos são INDEPENDENTES: "Salvar alterações" envia só os dados
 * alterados, e o botão "Editar fotos" abre o editor, que salva as fotos à parte.
 * Faixas validadas no backend: ano a partir de 1886 · cilindros 1 a 16 · litragem
 * 0,049 a 15 · aro 8 a 32 · portas 1 a 5 · assentos 1 a 50.
 */
export function CarroForm() {
  const { idCarro } = useParams()
  const { voltar } = useVoltar()
  const voltarPara = useVoltarPara()
  const { atualizarSessaoLocal } = useAuth()
  const { toast } = useToast()
  const { valores, setValor, reset, errosCampos, setErrosCampos } = useForm<FormCarro>(FORM_VAZIO)

  const [original, setOriginal] = useState<CarroRespostaDTO | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  // Fotos: no cadastro ficam no formulário; na edição, no modal "Editar fotos".
  const [itensFotos, setItensFotos] = useState<ItemFoto[]>([])
  const [preparandoFotos, setPreparandoFotos] = useState(false)
  const [progresso, setProgresso] = useState<number | null>(null)
  const [editandoFotos, setEditandoFotos] = useState(false)
  const [salvandoFotos, setSalvandoFotos] = useState(false)
  const [erroFotos, setErroFotos] = useState<string | null>(null)

  const ehEdicao = !!idCarro

  useEffect(() => {
    if (!idCarro) {
      setCarregando(false)
      return
    }
    let cancelado = false
    buscarCarro(idCarro)
      .then((resposta) => {
        if (cancelado) return
        setOriginal(resposta.data)
        reset(carroParaForm(resposta.data))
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
  }, [idCarro])

  function tratarErro(erro: unknown) {
    const normalizado = extrairErro(erro)
    if (normalizado.campos) {
      setErrosCampos(normalizado.campos)
      setMensagem(null)
    } else {
      setMensagem(mensagemDoErro(erro))
    }
  }

  async function aoCriar(evento: FormEvent) {
    evento.preventDefault()
    if (preparandoFotos) return
    setMensagem(null)
    setErrosCampos({})
    setEnviando(true)
    const { arquivos } = montarEnvioFotos(itensFotos)
    try {
      const resposta = await registrarCarro(formParaRegistro(valores), arquivos, (e) =>
        arquivos.length > 0 ? setProgresso(percentualDoEnvio(e)) : undefined,
      )
      // 1º carro → virada para COLECIONADOR (id/token NÃO mudam; só o título).
      atualizarSessaoLocal({ tipoUsuario: 'COLECIONADOR' })
      toast('sucesso', 'Carro cadastrado! Você agora é um Colecionador.')
      // O formulário enviado sai do histórico: a seta, no detalhe, volta para a tela de antes do cadastro.
      voltarPara(`/garagem/${resposta.data.idCarro}`)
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
    setMensagem(null)
    setErrosCampos({})
    if (!original) return

    const atual = formParaRegistro(valores)
    const patch: CarroPatchDTO = {}
    const comparar = <K extends keyof CarroRegistroDTO>(campo: K) => {
      const anterior = original[campo as unknown as keyof CarroRespostaDTO]
      const novo = atual[campo]
      if (JSON.stringify(anterior) !== JSON.stringify(novo)) {
        ;(patch as Record<string, unknown>)[campo as string] = novo
      }
    }
    ;(
      [
        'marca', 'modelo', 'carroceria', 'ano', 'cor', 'quantidadeCilindros', 'motor', 'litragemMotor',
        'injecao', 'alimentacao', 'combustivel', 'cambio', 'tracao', 'suspensao', 'freio', 'direcao',
        'roda', 'aro', 'numeroPortas', 'numeroAssentos', 'materialRevestimentoInterno', 'placa',
        'vidrosEletricos', 'som', 'arCondicionado', 'tetoSolar',
      ] as (keyof CarroRegistroDTO)[]
    ).forEach(comparar)

    if (Object.keys(patch).length === 0) {
      toast('info', 'Nenhuma alteração para salvar.')
      return
    }

    setEnviando(true)
    try {
      const resposta = await atualizarCarroParcial(idCarro!, patch)
      toast('sucesso', 'Carro atualizado.')
      avisarClubesDesvinculados(resposta.data.clubesDesvinculados)
      voltarPara(`/garagem/${idCarro}`)
    } catch (erro) {
      tratarErro(erro)
    } finally {
      setEnviando(false)
    }
  }

  /** CLUBES: o carro editado deixou de atender ao gosto destes clubes e foi desvinculado. */
  function avisarClubesDesvinculados(clubes: string[] | undefined) {
    if (clubes && clubes.length > 0) {
      toast('info', `O carro não atende mais ao gosto e foi desvinculado de: ${clubes.join(', ')}.`)
    }
  }

  /** Trocar a marca limpa o modelo de outra marca; "Outra marca" já leva "Outro modelo". */
  function escolherMarca(marca: Marca | '') {
    setValor('marca', marca)
    if (marca === 'OUTRA') setValor('modelo', 'OUTRO')
    else if (
      valores.modelo &&
      (!marca || valores.marca === 'OUTRA' || !modeloPertenceAMarca(valores.modelo, marca))
    ) {
      setValor('modelo', '')
    }
  }

  function abrirEditorFotos() {
    setItensFotos(itensDeUrls(original?.fotosCarro))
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
    if (!idCarro || preparandoFotos) return
    setErroFotos(null)
    setSalvandoFotos(true)
    const { fotos, arquivos } = montarEnvioFotos(itensFotos)
    try {
      const resposta = await salvarFotosCarro(idCarro, fotos, arquivos, (e) =>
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
        <h1>{ehEdicao ? 'Editar carro' : 'Cadastrar carro'}</h1>
      </div>

      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      <form className="form-secao" onSubmit={ehEdicao ? aoSalvarAlteracoes : aoCriar}>
        <h2>Identificação</h2>
        <div className="form-grid">
          <CampoSelect
            id="marca"
            rotulo="Marca"
            obrigatorio
            required
            placeholder="Selecione..."
            ajuda='Não achou? Escolha "Outra marca".'
            opcoes={OPCOES_MARCA}
            value={valores.marca}
            erro={errosCampos.marca}
            onChange={(e) => escolherMarca(e.target.value as Marca | '')}
          />
          <CampoSelect
            id="modelo"
            rotulo="Modelo"
            obrigatorio
            required
            placeholder={valores.marca ? 'Selecione...' : 'Escolha a marca primeiro'}
            ajuda={valores.marca ? 'Não achou? Escolha "Outro modelo".' : undefined}
            disabled={!valores.marca}
            opcoes={opcoesModelo(valores.marca)}
            value={valores.modelo}
            erro={errosCampos.modelo}
            onChange={(e) => setValor('modelo', e.target.value as Modelo | '')}
          />
          <CampoTexto
            id="placa"
            rotulo="Placa (7 letras ou números)"
            obrigatorio
            maxLength={7}
            value={valores.placa}
            erro={errosCampos.placa}
            onChange={(e) => setValor('placa', apenasAlfanumericos(e.target.value, 7))}
          />
          <CampoTexto
            id="ano"
            rotulo="Ano (a partir de 1886)"
            obrigatorio
            type="number"
            value={valores.ano}
            erro={errosCampos.ano}
            onChange={(e) => setValor('ano', e.target.value)}
          />
          <CampoSelect
            id="cor"
            rotulo="Cor"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES_COR}
            value={valores.cor}
            erro={errosCampos.cor}
            onChange={(e) => setValor('cor', e.target.value as Cor | '')}
          />
        </div>

        <h2>Mecânica</h2>
        <div className="form-grid">
          <CampoSelect
            id="carroceria"
            rotulo="Carroceria"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.carroceria}
            value={valores.carroceria}
            erro={errosCampos.carroceria}
            onChange={(e) => setValor('carroceria', e.target.value as TipoCarroceria | '')}
          />
          <CampoSelect
            id="motor"
            rotulo="Motor"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.motor}
            value={valores.motor}
            erro={errosCampos.motor}
            onChange={(e) => setValor('motor', e.target.value as TipoMotor | '')}
          />
          <CampoTexto
            id="quantidadeCilindros"
            rotulo="Cilindros (1 a 16)"
            obrigatorio
            type="number"
            value={valores.quantidadeCilindros}
            erro={errosCampos.quantidadeCilindros}
            onChange={(e) => setValor('quantidadeCilindros', e.target.value)}
          />
          <CampoTexto
            id="litragemMotor"
            rotulo="Litragem do motor (0,049 a 15 L)"
            obrigatorio
            type="number"
            step="0.001"
            value={valores.litragemMotor}
            erro={errosCampos.litragemMotor}
            onChange={(e) => setValor('litragemMotor', e.target.value)}
          />
          <CampoSelect
            id="injecao"
            rotulo="Injeção"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.injecao}
            value={valores.injecao}
            erro={errosCampos.injecao}
            onChange={(e) => setValor('injecao', e.target.value as TipoInjecao | '')}
          />
          <CampoSelect
            id="alimentacao"
            rotulo="Alimentação"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.alimentacao}
            value={valores.alimentacao}
            erro={errosCampos.alimentacao}
            onChange={(e) => setValor('alimentacao', e.target.value as TipoAlimentacao | '')}
          />
          <CampoSelect
            id="combustivel"
            rotulo="Combustível"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.combustivel}
            value={valores.combustivel}
            erro={errosCampos.combustivel}
            onChange={(e) => setValor('combustivel', e.target.value as TipoCombustivel | '')}
          />
          <CampoSelect
            id="cambio"
            rotulo="Câmbio"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.cambio}
            value={valores.cambio}
            erro={errosCampos.cambio}
            onChange={(e) => setValor('cambio', e.target.value as TipoCambio | '')}
          />
          <CampoSelect
            id="tracao"
            rotulo="Tração"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.tracao}
            value={valores.tracao}
            erro={errosCampos.tracao}
            onChange={(e) => setValor('tracao', e.target.value as TipoTracao | '')}
          />
          <CampoSelect
            id="suspensao"
            rotulo="Suspensão"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.suspensao}
            value={valores.suspensao}
            erro={errosCampos.suspensao}
            onChange={(e) => setValor('suspensao', e.target.value as TipoSuspensao | '')}
          />
          <CampoSelect
            id="freio"
            rotulo="Freio"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.freio}
            value={valores.freio}
            erro={errosCampos.freio}
            onChange={(e) => setValor('freio', e.target.value as TipoFreio | '')}
          />
          <CampoSelect
            id="direcao"
            rotulo="Direção"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.direcao}
            value={valores.direcao}
            erro={errosCampos.direcao}
            onChange={(e) => setValor('direcao', e.target.value as TipoDirecao | '')}
          />
          <CampoSelect
            id="roda"
            rotulo="Roda"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.roda}
            value={valores.roda}
            erro={errosCampos.roda}
            onChange={(e) => setValor('roda', e.target.value as TipoRoda | '')}
          />
          <CampoSelect
            id="materialRevestimentoInterno"
            rotulo="Revestimento interno"
            obrigatorio
            required
            placeholder="Selecione..."
            opcoes={OPCOES.revestimento}
            value={valores.materialRevestimentoInterno}
            erro={errosCampos.materialRevestimentoInterno}
            onChange={(e) => setValor('materialRevestimentoInterno', e.target.value as TipoMaterialRevestimentoInterno | '')}
          />
        </div>

        <h2>Dimensões e conforto</h2>
        <div className="form-grid">
          <CampoTexto
            id="aro"
            rotulo="Aro (8 a 32)"
            obrigatorio
            type="number"
            value={valores.aro}
            erro={errosCampos.aro}
            onChange={(e) => setValor('aro', e.target.value)}
          />
          <CampoTexto
            id="numeroPortas"
            rotulo="Portas (1 a 5)"
            obrigatorio
            type="number"
            value={valores.numeroPortas}
            erro={errosCampos.numeroPortas}
            onChange={(e) => setValor('numeroPortas', e.target.value)}
          />
          <CampoTexto
            id="numeroAssentos"
            rotulo="Assentos (1 a 50)"
            obrigatorio
            type="number"
            value={valores.numeroAssentos}
            erro={errosCampos.numeroAssentos}
            onChange={(e) => setValor('numeroAssentos', e.target.value)}
          />
        </div>

        <h2>Itens opcionais</h2>
        <div className="form-grid">
          {(
            [
              ['vidrosEletricos', 'Vidros elétricos'],
              ['som', 'Som'],
              ['arCondicionado', 'Ar-condicionado'],
              ['tetoSolar', 'Teto solar'],
            ] as const
          ).map(([campo, rotulo]) => (
            <label key={campo} className="chip chip-clicavel" style={{ alignSelf: 'center' }}>
              <input
                type="checkbox"
                checked={valores[campo]}
                onChange={(e) => setValor(campo, e.target.checked)}
                style={{ marginRight: 6 }}
              />
              {rotulo}
            </label>
          ))}
        </div>

        <h2>Fotos</h2>
        {ehEdicao && original ? (
          <div className="form-fotos-edicao">
            <p className="abreviado">
              As fotos são salvas separadamente dos dados do carro. A primeira foto é a capa.
            </p>
            <div className="form-fotos-carrossel">
              <CarrosselFotos fotos={original.fotosCarro} alt={descreverCarro(original.marca, original.modelo)} />
            </div>
            <div className="form-acoes">
              <Botao variante="secundario" onClick={abrirEditorFotos}>
                Editar fotos
              </Botao>
            </div>
          </div>
        ) : (
          <>
            <p className="abreviado">A primeira foto é a capa do carro. Você pode mudar a ordem antes de cadastrar.</p>
            <EditorFotos
              itens={itensFotos}
              aoMudar={setItensFotos}
              aoPreparar={setPreparandoFotos}
              descricao={descreverCarro(valores.marca || null, valores.modelo || null)}
            />
            <ProgressoEnvio percentual={progresso} />
          </>
        )}

        <div className="form-acoes">
          {!ehEdicao && (
            <Botao type="submit" carregando={enviando || preparandoFotos}>
              Cadastrar carro
            </Botao>
          )}
          {ehEdicao && (
            <Botao type="submit" carregando={enviando}>
              Salvar alterações
            </Botao>
          )}
          <Botao variante="texto" onClick={voltar}>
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
            descricao={descreverCarro(original.marca, original.modelo)}
          />
          <ProgressoEnvio percentual={progresso} />
        </Modal>
      )}
    </div>
  )
}
