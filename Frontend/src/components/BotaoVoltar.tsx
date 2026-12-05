import { useVoltar } from '../hooks/useNavegacao'

/**
 * Seta de voltar no topo de todas as telas (como nos aplicativos de celular).
 * Volta para a tela anterior desta aba ou, sem ela, para a tela "de cima".
 * Não aparece nas telas principais abertas direto (não há para onde voltar).
 */
export function BotaoVoltar() {
  const { podeVoltar, voltar } = useVoltar()
  if (!podeVoltar) return null
  return (
    <button type="button" className="botao-voltar" onClick={voltar} aria-label="Voltar para a tela anterior">
      <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true" focusable="false">
        <path
          d="M15 18l-6-6 6-6"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.25"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
      </svg>
      Voltar
    </button>
  )
}
