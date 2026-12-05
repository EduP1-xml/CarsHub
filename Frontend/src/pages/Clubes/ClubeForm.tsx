import { useEffect, useState, type FormEvent } from 'react'
import { useParams } from 'react-router-dom'
import { criarClube, detalharClube, editarClube, salvarFotosClube } from '../../api/clubes'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { FiltroCarroForm } from '../../components/FiltroCarroForm'
import { CampoArea, CampoTexto } from '../../components/FormField'
import { CarrosselFotos } from '../../components/CarrosselFotos'
import { EditorFotos, itensDeUrls, montarEnvioFotos, type ItemFoto } from '../../components/EditorFotos'
import { LoadingPagina } from '../../components/Loading'
import { Modal } from '../../components/Modal'
import { ProgressoEnvio, percentualDoEnvio } from '../../components/ProgressoEnvio'
import {
  estadoParaFiltro,
  estadoVazio,
  faixasInvertidas,
  filtroParaEstado,
  possuiCriterio,
  type EstadoFiltro,
} from '../../components/filtroCarro'
import { useToast } from '../../context/ToastContext'
import { useVoltar, useVoltarPara } from '../../hooks/useNavegacao'
import type { ClubeRespostaDTO } from '../../types/api'
import { extrairErro, mensagemDoErro } from '../../utils/erros'

/**
 * Criar (dados + fotos no mesmo envio; a 1ª foto é a capa) / editar (só o admin) um clube.
 * Na edição, dados e fotos são independentes: "Salvar alterações" envia nome, descrição
 * e gosto; o botão "Editar fotos" abre o editor, que salva as fotos à parte.
 * O gosto precisa de pelo menos uma característica; carros vinculados que deixarem de
 * atender ao novo gosto são desvinculados.
 */
export function ClubeForm() {
  const { idClube } = useParams()
  const { voltar } = useVoltar()
  const voltarPara = useVoltarPara()
  const { toast } = useToast()
  const ehEdicao = !!idClube

  const [nome, setNome] = useState('')
  const [descricao, setDescricao] = useState('')
  const [filtro, setFiltro] = useState<EstadoFiltro>(estadoVazio())
  // Fotos: na criação ficam no formulário; na edição, no modal "Editar fotos".
  const [itensFotos, setItensFotos] = useState<ItemFoto[]>([])
  const [preparandoFotos, setPreparandoFotos] = useState(false)
  const [progresso, setProgresso] = useState<number | null>(null)
  const [editandoFotos, setEditandoFotos] = useState(false)
  const [salvandoFotos, setSalvandoFotos] = useState(false)
  const [erroFotos, setErroFotos] = useState<string | null>(null)
  const [original, setOriginal] = useState<ClubeRespostaDTO | null>(null)
  const [carregando, setCarregando] = useState(ehEdicao)
  const [enviando, setEnviando] = useState(false)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})

  useEffect(() => {
    if (!idClube) return
    let cancelado = false
    detalharClube(idClube)
      .then((resposta) => {
        if (cancelado) return
        const clube = resposta.data
        setOriginal(clube)
        setNome(clube.nome)
        setDescricao(clube.descricao ?? '')
        setFiltro(filtroParaEstado(clube.filtro))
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
  }, [idClube])

  async function aoEnviar(evento: FormEvent) {
    evento.preventDefault()
    setMensagem(null)
    setErrosCampos({})

    // Espelho de UX (a regra final é o backend: 422).
    const dtoFiltro = estadoParaFiltro(filtro)
    if (!possuiCriterio(dtoFiltro)) {
      setMensagem('Marque pelo menos uma característica de carro para definir o gosto do clube.')
      return
    }
    const invertidas = faixasInvertidas(dtoFiltro)
    if (invertidas.length > 0) {
      setMensagem(`Faixa invertida (mínimo maior que o máximo): ${invertidas.join(', ')}.`)
      return
    }

    const dados = {
      nome: nome.trim(),
      descricao: descricao.trim() || null,
      filtro: dtoFiltro,
    }

    if (preparandoFotos) return
    setEnviando(true)
    try {
      if (ehEdicao && idClube) {
        const resposta = await editarClube(idClube, dados)
        toast('sucesso', 'Clube atualizado.')
        if (resposta.data.carrosDesvinculados > 0) {
          toast('info', `${resposta.data.carrosDesvinculados} carro(s) deixaram de atender ao gosto e foram desvinculados.`)
        }
        voltarPara(`/clubes/${idClube}`)
      } else {
        const { arquivos } = montarEnvioFotos(itensFotos)
        const resposta = await criarClube(dados, arquivos, (e) =>
          arquivos.length > 0 ? setProgresso(percentualDoEnvio(e)) : undefined,
        )
        toast('sucesso', 'Clube criado! Você é o administrador.')
        voltarPara(`/clubes/${resposta.data.idClube}`)
      }
    } catch (erro) {
      const normalizado = extrairErro(erro)
      if (normalizado.campos) setErrosCampos(normalizado.campos)
      else setMensagem(mensagemDoErro(erro))
    } finally {
      setEnviando(false)
      setProgresso(null)
    }
  }

  function abrirEditorFotos() {
    setItensFotos(itensDeUrls(original?.fotosClube))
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
    if (!idClube || preparandoFotos) return
    setErroFotos(null)
    setSalvandoFotos(true)
    const { fotos, arquivos } = montarEnvioFotos(itensFotos)
    try {
      const resposta = await salvarFotosClube(idClube, fotos, arquivos, (e) =>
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

  if (carregando) return <LoadingPagina rotulo="Carregando clube..." />

  if (ehEdicao && original && !original.souAdministrador) {
    return <Alerta tipo="erro">Apenas o administrador do clube pode editá-lo.</Alerta>
  }

  return (
    <div>
      <div className="titulo-pagina">
        <h1>{ehEdicao ? 'Editar clube' : 'Criar clube'}</h1>
      </div>

      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      <form onSubmit={aoEnviar}>
        <div className="form-secao">
          <h2>Dados do clube</h2>
          <div className="form-grid">
            <div className="campo-largo">
              <CampoTexto
                id="nome"
                rotulo="Nome (até 50 caracteres)"
                obrigatorio
                maxLength={50}
                value={nome}
                erro={errosCampos.nome}
                onChange={(e) => setNome(e.target.value)}
              />
            </div>
            <div className="campo-largo">
              <CampoArea
                id="descricao"
                rotulo="Descrição (opcional, até 500 caracteres)"
                maxLength={500}
                rows={3}
                value={descricao}
                erro={errosCampos.descricao}
                onChange={(e) => setDescricao(e.target.value)}
              />
            </div>
          </div>
        </div>

        <div className="form-secao">
          <h2>Fotos do clube</h2>
          {ehEdicao && original ? (
            <div className="form-fotos-edicao">
              <p className="abreviado">
                As fotos são salvas separadamente dos dados do clube. A primeira foto é a capa.
              </p>
              <div className="form-fotos-carrossel">
                <CarrosselFotos fotos={original.fotosClube} alt={original.nome} />
              </div>
              <div className="form-acoes">
                <Botao variante="secundario" onClick={abrirEditorFotos}>
                  Editar fotos
                </Botao>
              </div>
            </div>
          ) : (
            <>
              <p className="abreviado">A primeira foto é a capa do clube. Você pode mudar a ordem antes de criar.</p>
              <EditorFotos
                itens={itensFotos}
                aoMudar={setItensFotos}
                aoPreparar={setPreparandoFotos}
                descricao={nome.trim() || 'Clube'}
              />
              <ProgressoEnvio percentual={progresso} />
            </>
          )}
        </div>

        <div className="form-secao">
          <h2>Gosto do clube</h2>
          <div className="help-bloco">
            Marque as características que importam para o clube. O que ficar desmarcado aceita qualquer valor.
            Os eventos da aba Eventos e os carros que os membros podem vincular seguem este gosto.
            {ehEdicao && ' Carros já vinculados que deixarem de atender ao novo gosto serão desvinculados.'}
          </div>
          <FiltroCarroForm valor={filtro} aoMudar={setFiltro} idBase="clube" />
        </div>

        <div className="form-acoes">
          <Botao type="submit" carregando={enviando || (!ehEdicao && preparandoFotos)}>
            {ehEdicao ? 'Salvar alterações' : 'Criar clube'}
          </Botao>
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
            descricao={original.nome}
          />
          <ProgressoEnvio percentual={progresso} />
        </Modal>
      )}
    </div>
  )
}
