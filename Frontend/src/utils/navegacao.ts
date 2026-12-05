// ============================================================================
// Histórico das telas DESTA aba, usado pela seta de voltar (components/BotaoVoltar).
// O React Router numera cada entrada do histórico do navegador (history.state.idx);
// aqui fica o caminho de cada número, no sessionStorage (resiste ao F5 da aba).
// Com isso a seta sabe para onde volta: nunca sai do CarsHub, pula telas repetidas
// e não volta para telas de antes de sair da conta.
// ============================================================================

const CHAVE = 'carshub:navegacao'

interface Registro {
  /** caminhos[idx] = pathname + search da entrada idx do histórico. */
  caminhos: (string | null)[]
  /** Entradas abaixo deste idx não contam (telas de antes de sair da conta). */
  inicio: number
}

function ler(): Registro {
  try {
    const bruto = sessionStorage.getItem(CHAVE)
    if (bruto) {
      const registro = JSON.parse(bruto) as Partial<Registro>
      if (Array.isArray(registro.caminhos) && typeof registro.inicio === 'number') {
        return { caminhos: registro.caminhos, inicio: registro.inicio }
      }
    }
  } catch {
    // sessionStorage indisponível ou corrompido: recomeça vazio.
  }
  return { caminhos: [], inicio: 0 }
}

function gravar(registro: Registro) {
  try {
    sessionStorage.setItem(CHAVE, JSON.stringify(registro))
  } catch {
    // Sem sessionStorage a seta usa só a tela "de cima" (rotaPai).
  }
}

/** Posição da entrada atual no histórico (o React Router grava idx em history.state). */
export function posicaoAtual(): number {
  const estado = window.history.state as { idx?: unknown } | null
  return typeof estado?.idx === 'number' ? estado.idx : 0
}

/**
 * Registra a tela atual. tipo = PUSH, POP ou REPLACE (useNavigationType).
 * novaNavegacao = as telas anteriores deixam de contar (usado ao sair da conta).
 */
export function registrarTela(caminho: string, tipo: string, novaNavegacao: boolean) {
  const registro = ler()
  const idx = posicaoAtual()
  // Num PUSH o navegador descarta as entradas "para frente".
  if (tipo === 'PUSH') registro.caminhos = registro.caminhos.slice(0, idx)
  registro.caminhos[idx] = caminho
  if (novaNavegacao || registro.inicio > idx) registro.inicio = idx
  gravar(registro)
}

/**
 * Quantos passos voltar até a tela anterior que serve: diferente da atual e
 * aceita (ex.: só telas públicas para quem não está logado). null = não há.
 */
export function passosParaVoltar(atual: string, aceitar: (caminho: string) => boolean): number | null {
  const registro = ler()
  const idx = posicaoAtual()
  const limite = Math.min(registro.inicio, idx)
  for (let i = idx - 1; i >= limite; i--) {
    const caminho = registro.caminhos[i]
    if (!caminho) return null
    if (caminho !== atual && aceitar(caminho)) return idx - i
  }
  return null
}

/** Caminho da entrada imediatamente anterior (null = não há ou não conta). */
export function caminhoAnterior(): string | null {
  const registro = ler()
  const idx = posicaoAtual()
  return idx - 1 >= Math.min(registro.inicio, idx) ? (registro.caminhos[idx - 1] ?? null) : null
}

// ---------------------------------------------------------------------------
// Tela "de cima" de cada tela: destino da seta quando não há histórico
// (link aberto direto, F5 numa aba nova...). Telas principais não têm; o login
// também não (é a entrada de quem não está logado, inclusive depois de sair).
// ---------------------------------------------------------------------------
const ROTAS_PAI: [RegExp, (m: RegExpMatchArray) => string][] = [
  [/^\/garagem\/novo$/, () => '/garagem'],
  [/^\/garagem\/([^/]+)\/(editar|historico)$/, (m) => `/garagem/${m[1]}`],
  [/^\/garagem\/[^/]+$/, () => '/garagem'],
  [/^\/eventos\/[^/]+$/, () => '/eventos'],
  [/^\/clubes\/novo$/, () => '/clubes'],
  [/^\/clubes\/([^/]+)\/editar$/, (m) => `/clubes/${m[1]}`],
  [/^\/clubes\/[^/]+$/, () => '/clubes'],
  [/^\/meus-eventos\/novo$/, () => '/meus-eventos'],
  [/^\/meus-eventos\/([^/]+)\/editar$/, (m) => `/meus-eventos/${m[1]}`],
  [/^\/meus-eventos\/[^/]+$/, () => '/meus-eventos'],
  [/^\/servicos\/novo-(mecanico|guincho)$/, () => '/servicos'],
  [/^\/servicos\/[^/]+\/[^/]+$/, () => '/servicos'],
  [/^\/prestador\/servicos\/[^/]+$/, () => '/meus-servicos'],
  [/^\/(cadastro|esqueci-senha|confirmar-codigo)$/, () => '/login'],
  [/^\/redefinir-senha$/, () => '/esqueci-senha'],
]

export function rotaPai(pathname: string): string | null {
  for (const [padrao, destino] of ROTAS_PAI) {
    const encontrado = pathname.match(padrao)
    if (encontrado) return destino(encontrado)
  }
  return null
}

const PAGINAS_DE_ACESSO = ['/login', '/cadastro', '/esqueci-senha', '/redefinir-senha', '/confirmar-codigo']

function semBusca(caminho: string): string {
  const fim = caminho.search(/[?#]/)
  return fim === -1 ? caminho : caminho.slice(0, fim)
}

/** Login, cadastro e recuperação de senha. */
export function ehPaginaDeAcesso(caminho: string): boolean {
  return PAGINAS_DE_ACESSO.includes(semBusca(caminho))
}

/** Telas abertas a quem não está logado: as de acesso e o catálogo de eventos. */
export function ehPaginaPublica(caminho: string): boolean {
  return ehPaginaDeAcesso(caminho) || /^\/eventos(\/[^/]+)?$/.test(semBusca(caminho))
}
