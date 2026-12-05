// Seta de voltar e navegações que "voltam" (salvar, cancelar, excluir) sem
// deixar no histórico uma tela que não faz mais sentido (ex.: o formulário já
// enviado). Regras do histórico em utils/navegacao.ts.
import { useCallback, useEffect } from 'react'
import { useLocation, useNavigate, useNavigationType } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import {
  caminhoAnterior,
  ehPaginaDeAcesso,
  ehPaginaPublica,
  passosParaVoltar,
  registrarTela,
  rotaPai,
} from '../utils/navegacao'

/** Estado de navegação que zera o histórico da seta (as telas anteriores deixam de contar). */
export const NOVA_NAVEGACAO = { novaNavegacao: true }

/** Registra cada tela aberta (uma vez, no Layout). */
export function useRegistrarNavegacao() {
  const localizacao = useLocation()
  const tipo = useNavigationType()
  useEffect(() => {
    const novaNavegacao = (localizacao.state as { novaNavegacao?: boolean } | null)?.novaNavegacao === true
    registrarTela(localizacao.pathname + localizacao.search, tipo, novaNavegacao)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [localizacao.key])
}

/**
 * Destino da seta: a tela anterior desta aba (pulando repetidas e as que o
 * usuário não pode abrir agora); sem ela, a tela "de cima" (ex.: detalhe do
 * carro → Minha garagem). podeVoltar = false nas telas principais abertas direto.
 */
export function useVoltar(): { podeVoltar: boolean; voltar: () => void } {
  const navigate = useNavigate()
  const localizacao = useLocation()
  const { autenticado } = useAuth()

  const aceitar = (caminho: string) => (autenticado ? !ehPaginaDeAcesso(caminho) : ehPaginaPublica(caminho))
  // Logo após sair da conta o registro ainda não marcou o novo início (ele é gravado
  // depois de desenhar a tela): o estado da navegação já diz que não há tela anterior.
  const novaNavegacao = (localizacao.state as { novaNavegacao?: boolean } | null)?.novaNavegacao === true
  const passos = novaNavegacao ? null : passosParaVoltar(localizacao.pathname + localizacao.search, aceitar)
  const pai = rotaPai(localizacao.pathname)
  const destinoPai = pai && aceitar(pai) ? pai : null

  const voltar = () => {
    if (passos !== null) navigate(-passos)
    else if (destinoPai) navigate(destinoPai, { replace: true })
  }

  return { podeVoltar: passos !== null || destinoPai !== null, voltar }
}

/**
 * Ir para `destino` como quem volta: se a tela anterior é o destino, volta uma
 * (o formulário enviado fica "para frente"); senão troca a tela atual pelo
 * destino. Assim a seta, no destino, não leva de volta ao formulário.
 */
export function useVoltarPara(): (destino: string) => void {
  const navigate = useNavigate()
  return useCallback(
    (destino: string) => {
      if (caminhoAnterior() === destino) navigate(-1)
      else navigate(destino, { replace: true })
    },
    [navigate],
  )
}
