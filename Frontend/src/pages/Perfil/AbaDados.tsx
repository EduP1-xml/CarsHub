import { useEffect, useState, type FormEvent } from 'react'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { CampoTexto } from '../../components/FormField'
import { LoadingPagina } from '../../components/Loading'
import { atualizarPerfilParcial, buscarPerfil, type Ator, type PerfilPatch } from '../../api/perfis'
import { useAuth } from '../../context/AuthContext'
import { useForm } from '../../hooks/useForm'
import { useToast } from '../../context/ToastContext'
import type { PerfilUsuarioDTO } from '../../types/api'
import { extrairErro, mensagemDoErro } from '../../utils/erros'
import { apenasAlfanumericos } from '../../utils/validacoes'
import { formatarNota } from '../../utils/formatadores'

interface FormPerfil {
  nome: string
  telefone: string
  placa: string
}

/**
 * F7/F28/F35 — dados do perfil. Um único "Salvar alterações": envia só o que mudou
 * (atualização parcial). Nome e telefone não podem ficar vazios; a placa do guincho
 * vazia mantém a atual. Os serviços do mecânico ficam na página "Serviços ofertados".
 */
export function AbaDados({ ator }: { ator: Ator }) {
  const { usuario, atualizarSessaoLocal } = useAuth()
  const { toast } = useToast()
  const { valores, setValor, reset, errosCampos, setErrosCampos } = useForm<FormPerfil>({
    nome: '',
    telefone: '',
    placa: '',
  })
  const [perfil, setPerfil] = useState<PerfilUsuarioDTO | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  const ehGuincho = ator === 'guinchos'
  const ehEntusiasta = ator === 'entusiastas'

  useEffect(() => {
    let cancelado = false
    buscarPerfil(ator)
      .then((resposta) => {
        if (cancelado) return
        setPerfil(resposta.data)
        reset({ nome: resposta.data.nome, telefone: resposta.data.telefone, placa: '' })
        atualizarSessaoLocal({ urlFotoPerfil: resposta.data.urlFotoPerfil ?? null })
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
  }, [ator])

  async function aoSalvar(evento: FormEvent) {
    evento.preventDefault()
    setMensagem(null)
    setErrosCampos({})

    const nome = valores.nome.trim()
    const telefone = valores.telefone.trim()
    const placa = valores.placa.trim()
    const erros: Record<string, string> = {}
    if (!nome) erros.nome = 'Informe o nome.'
    if (!telefone) erros.telefone = 'Informe o telefone.'
    if (Object.keys(erros).length > 0) {
      setErrosCampos(erros)
      return
    }

    // Só o que mudou em relação ao perfil carregado.
    const corpo: PerfilPatch = {}
    if (nome !== perfil?.nome) corpo.nome = nome
    if (telefone !== perfil?.telefone) corpo.telefone = telefone
    if (ehGuincho && placa) {
      ;(corpo as { placa?: string }).placa = placa
    }
    if (Object.keys(corpo).length === 0) {
      toast('info', 'Nenhuma alteração para salvar.')
      return
    }

    setEnviando(true)
    try {
      const resposta = await atualizarPerfilParcial(ator, corpo)
      setPerfil((atual) => (atual ? { ...atual, nome, telefone } : atual))
      if (ehGuincho) setValor('placa', '')
      toast('sucesso', resposta.data)
    } catch (erro) {
      const normalizado = extrairErro(erro)
      if (normalizado.campos) {
        setErrosCampos(normalizado.campos)
      } else {
        setMensagem(mensagemDoErro(erro))
      }
    } finally {
      setEnviando(false)
    }
  }

  if (carregando) return <LoadingPagina rotulo="Carregando perfil..." />

  return (
    <div className="form-secao">
      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}

      <div className="linha-dados">
        <span className="rotulo">E-mail (login)</span>
        <span>{perfil?.login ?? usuario?.nomeUsuario}</span>
      </div>
      {ehEntusiasta && perfil && (
        <div className="linha-dados">
          <span className="rotulo">Sua reputação</span>
          <span>
            {perfil.notaMediaEntusiasta !== null && perfil.quantidadeAvaliacoes !== null
              ? `${formatarNota(perfil.notaMediaEntusiasta)} ★ (${perfil.quantidadeAvaliacoes} avaliação(ões))`
              : 'Sem avaliações ainda'}
          </span>
        </div>
      )}
      <hr className="separador" />

      <form className="form-grid" onSubmit={aoSalvar}>
        <CampoTexto
          id="nome"
          rotulo="Nome"
          obrigatorio
          maxLength={100}
          value={valores.nome}
          erro={errosCampos.nome}
          onChange={(e) => setValor('nome', e.target.value)}
        />
        <CampoTexto
          id="telefone"
          rotulo="Telefone"
          obrigatorio
          maxLength={17}
          value={valores.telefone}
          erro={errosCampos.telefone}
          onChange={(e) => setValor('telefone', e.target.value)}
        />

        {ehGuincho && (
          <CampoTexto
            id="placa"
            rotulo="Nova placa do guincho"
            maxLength={7}
            value={valores.placa}
            erro={errosCampos.placa}
            ajuda="7 letras ou números. Deixe em branco para manter a placa atual."
            onChange={(e) => setValor('placa', apenasAlfanumericos(e.target.value, 7))}
          />
        )}

        <div className="campo-largo form-acoes">
          <Botao type="submit" carregando={enviando}>
            Salvar alterações
          </Botao>
        </div>
      </form>
    </div>
  )
}
