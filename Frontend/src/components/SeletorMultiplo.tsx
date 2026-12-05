import { useMemo, useState } from 'react'

export interface OpcaoSeletor {
  valor: string
  rotulo: string
  /** Título do grupo na lista (ex.: a marca, na lista de modelos). */
  grupo?: string
}

interface SeletorMultiploProps {
  /** id do campo de busca. */
  id: string
  /** Nome da lista para leitores de tela ("Marcas aceitas"). */
  rotulo: string
  opcoes: OpcaoSeletor[]
  selecionados: string[]
  aoMudar: (valores: string[]) => void
  placeholderBusca: string
  /** Texto do chip de um valor marcado (padrão: o rótulo da opção). */
  rotuloDoValor?: (valor: string) => string
  ajuda?: string
}

/** Sem acento, minúsculo e só letras e números: "Citroën C4" → "citroenc4". */
function normalizar(texto: string): string {
  return texto
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]/g, '')
}

/**
 * Lista de seleção múltipla com busca, como nos filtros de classificados (OLX):
 * os valores marcados ficam em chips (o × desmarca) e a lista, com caixas de
 * seleção, rola e se agrupa quando as opções têm grupo (ex.: modelos por marca).
 * Reutilizável em qualquer filtro de carro (clube, evento e os que vierem).
 */
export function SeletorMultiplo({
  id,
  rotulo,
  opcoes,
  selecionados,
  aoMudar,
  placeholderBusca,
  rotuloDoValor,
  ajuda,
}: SeletorMultiploProps) {
  const [busca, setBusca] = useState('')
  const marcados = useMemo(() => new Set(selecionados), [selecionados])
  const rotuloPorValor = useMemo(() => new Map(opcoes.map((opcao) => [opcao.valor, opcao.rotulo])), [opcoes])
  const textoDoChip = (valor: string) => rotuloDoValor?.(valor) ?? rotuloPorValor.get(valor) ?? valor

  // A busca olha o grupo e o rótulo: "volks" lista os modelos da Volkswagen.
  const grupos = useMemo(() => {
    const termo = normalizar(busca)
    const filtradas = termo
      ? opcoes.filter((opcao) => normalizar(`${opcao.grupo ?? ''} ${opcao.rotulo}`).includes(termo))
      : opcoes
    const resultado: { titulo?: string; itens: OpcaoSeletor[] }[] = []
    for (const opcao of filtradas) {
      const ultimo = resultado[resultado.length - 1]
      if (ultimo && ultimo.titulo === opcao.grupo) ultimo.itens.push(opcao)
      else resultado.push({ titulo: opcao.grupo, itens: [opcao] })
    }
    return resultado
  }, [busca, opcoes])

  function alternar(valor: string, marcar: boolean) {
    aoMudar(marcar ? [...selecionados, valor] : selecionados.filter((v) => v !== valor))
  }

  return (
    <div className="seletor-multiplo">
      {selecionados.length > 0 && (
        <div className="seletor-multiplo-marcados">
          {selecionados.map((valor) => (
            <span key={valor} className="chip seletor-multiplo-chip">
              {textoDoChip(valor)}
              <button
                type="button"
                aria-label={`Desmarcar ${textoDoChip(valor)}`}
                title="Desmarcar"
                onClick={() => alternar(valor, false)}
              >
                ×
              </button>
            </span>
          ))}
          <button type="button" className="botao botao-texto" onClick={() => aoMudar([])}>
            Limpar
          </button>
        </div>
      )}

      <input
        id={id}
        type="search"
        className="campo-input"
        placeholder={placeholderBusca}
        aria-label={placeholderBusca}
        value={busca}
        onChange={(e) => setBusca(e.target.value)}
        // Enter na busca não envia o formulário do clube ou do evento.
        onKeyDown={(e) => {
          if (e.key === 'Enter') e.preventDefault()
        }}
      />

      <div className="seletor-multiplo-lista" role="group" aria-label={rotulo}>
        {grupos.length === 0 && <p className="seletor-multiplo-vazio">Nada encontrado para “{busca}”.</p>}
        {grupos.map((grupo, indice) => (
          <div key={`${grupo.titulo ?? ''}-${indice}`}>
            {grupo.titulo && <div className="seletor-multiplo-grupo">{grupo.titulo}</div>}
            {grupo.itens.map((opcao) => (
              <label key={opcao.valor} className="seletor-multiplo-opcao">
                <input
                  type="checkbox"
                  checked={marcados.has(opcao.valor)}
                  onChange={(e) => alternar(opcao.valor, e.target.checked)}
                />
                {opcao.rotulo}
              </label>
            ))}
          </div>
        ))}
      </div>

      {ajuda && <span className="campo-ajuda">{ajuda}</span>}
    </div>
  )
}
