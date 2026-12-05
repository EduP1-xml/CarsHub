// Formulário do filtro de carro (clube e evento). Cada característica tem um checkbox
// "usar este critério"; desmarcado = qualquer valor passa. Ao marcar:
//   enum (cor, carroceria...) → checkboxes dos valores aceitos · marca e modelo → lista
//   do catálogo com busca e várias escolhas · número → mínimo/máximo
//   som → um único checkbox "Exige som".
import { useMemo } from 'react'
import type { Marca, Modelo } from '../types/api'
import { MARCAS, modelosDaMarca, rotuloMarca, rotuloModelo, rotuloModeloComMarca } from '../utils/catalogoCarro'
import type { CriterioLista, EstadoFiltro, ItemFiltro } from './filtroCarro'
import { ajustarModelosAsMarcas, SECOES_FILTRO } from './filtroCarro'
import { SeletorMultiplo, type OpcaoSeletor } from './SeletorMultiplo'

const OPCOES_MARCAS: OpcaoSeletor[] = MARCAS.map((marca) => ({ valor: marca, rotulo: rotuloMarca(marca) }))
const SEM_MARCAS: Marca[] = []

/** Modelos das marcas escolhidas (sem marca escolhida: de todas), agrupados por marca; "Outro modelo" por último. */
function opcoesModelos(marcas: Marca[]): OpcaoSeletor[] {
  const fontes = marcas.length > 0 ? MARCAS.filter((marca) => marcas.includes(marca)) : MARCAS
  const opcoes: OpcaoSeletor[] = fontes.flatMap((marca) =>
    modelosDaMarca(marca).map((modelo) => ({ valor: modelo, rotulo: rotuloModelo(modelo), grupo: rotuloMarca(marca) })),
  )
  opcoes.push({ valor: 'OUTRO', rotulo: 'Outro modelo (fora da lista)', grupo: 'Outros' })
  return opcoes
}

interface FiltroCarroFormProps {
  valor: EstadoFiltro
  aoMudar: (proximo: EstadoFiltro) => void
  /** Prefixo dos ids dos inputs (para não colidir quando houver dois formulários). */
  idBase?: string
}

export function FiltroCarroForm({ valor, aoMudar, idBase = 'filtro' }: FiltroCarroFormProps) {
  const marcasDoFiltro = valor.ativos.marcas ? valor.listas.marcas : SEM_MARCAS
  const opcoesDeModelo = useMemo(() => opcoesModelos(marcasDoFiltro), [marcasDoFiltro])

  // Ligar "Marca" ou mudar as marcas tira da lista os modelos de outras marcas.
  function alternarAtivo(chave: keyof EstadoFiltro['ativos'], ativo: boolean) {
    aoMudar(ajustarModelosAsMarcas({ ...valor, ativos: { ...valor.ativos, [chave]: ativo } }))
  }

  function mudarLista(chave: CriterioLista, valores: string[]) {
    const listas = { ...valor.listas, [chave]: valores } as EstadoFiltro['listas']
    aoMudar(ajustarModelosAsMarcas({ ...valor, listas }))
  }

  function renderizarCorpo(item: Exclude<ItemFiltro, { tipo: 'som' }>) {
    const id = `${idBase}-${item.chave}`

    if (item.tipo === 'enum') {
      const marcados = valor.enums[item.chave]
      return (
        <div className="filtro-opcoes" role="group" aria-label={`${item.rotulo} aceitos`}>
          {Object.entries(item.labels).map(([valorEnum, rotulo]) => {
            const marcado = marcados.includes(valorEnum)
            return (
              <label key={valorEnum} className={`chip chip-clicavel${marcado ? ' chip-marcado' : ''}`}>
                <input
                  type="checkbox"
                  className="filtro-checkbox"
                  checked={marcado}
                  onChange={(e) =>
                    aoMudar({
                      ...valor,
                      enums: {
                        ...valor.enums,
                        [item.chave]: e.target.checked
                          ? [...marcados, valorEnum]
                          : marcados.filter((v) => v !== valorEnum),
                      },
                    })
                  }
                />
                {rotulo}
              </label>
            )
          })}
        </div>
      )
    }

    if (item.tipo === 'lista') {
      if (item.chave === 'marcas') {
        return (
          <SeletorMultiplo
            id={id}
            rotulo="Marcas aceitas"
            opcoes={OPCOES_MARCAS}
            selecionados={valor.listas.marcas}
            aoMudar={(marcas) => mudarLista('marcas', marcas)}
            placeholderBusca="Buscar marca"
          />
        )
      }
      return (
        <SeletorMultiplo
          id={id}
          rotulo="Modelos aceitos"
          opcoes={opcoesDeModelo}
          selecionados={valor.listas.modelos}
          aoMudar={(modelos) => mudarLista('modelos', modelos)}
          placeholderBusca="Buscar modelo ou marca"
          rotuloDoValor={(modelo) => rotuloModeloComMarca(modelo as Modelo)}
          ajuda={
            marcasDoFiltro.length > 0
              ? 'Aparecem só os modelos das marcas marcadas.'
              : 'Marque marcas acima para ver só os modelos delas.'
          }
        />
      )
    }

    const faixa = valor.faixas[item.chave]
    const atualizar = (campo: 'min' | 'max', texto: string) =>
      aoMudar({ ...valor, faixas: { ...valor.faixas, [item.chave]: { ...faixa, [campo]: texto } } })
    return (
      <div className="filtro-faixa">
        <label className="campo" htmlFor={`${id}-min`}>
          <span className="campo-rotulo">Mínimo</span>
          <input
            id={`${id}-min`}
            type="number"
            className="campo-input"
            min={item.min}
            max={item.max}
            step={item.step ?? 1}
            value={faixa.min}
            onChange={(e) => atualizar('min', e.target.value)}
          />
        </label>
        <label className="campo" htmlFor={`${id}-max`}>
          <span className="campo-rotulo">Máximo</span>
          <input
            id={`${id}-max`}
            type="number"
            className="campo-input"
            min={item.min}
            max={item.max}
            step={item.step ?? 1}
            value={faixa.max}
            onChange={(e) => atualizar('max', e.target.value)}
          />
        </label>
        <span className="campo-ajuda">Deixe um lado vazio para não limitar.</span>
      </div>
    )
  }

  return (
    <div className="filtro-carro">
      {SECOES_FILTRO.map((secao) => (
        <fieldset key={secao.titulo} className="filtro-secao">
          <legend>{secao.titulo}</legend>
          {secao.itens.map((item) => {
            if (item.tipo === 'som') {
              return (
                <div key="som" className="filtro-criterio">
                  <label className="filtro-criterio-toggle">
                    <input
                      type="checkbox"
                      checked={valor.som}
                      onChange={(e) => aoMudar({ ...valor, som: e.target.checked })}
                    />
                    {item.rotulo}
                  </label>
                </div>
              )
            }
            const ativo = !!valor.ativos[item.chave]
            return (
              <div key={item.chave} className={`filtro-criterio${ativo ? ' filtro-criterio-ativo' : ''}`}>
                <label className="filtro-criterio-toggle">
                  <input type="checkbox" checked={ativo} onChange={(e) => alternarAtivo(item.chave, e.target.checked)} />
                  {item.rotulo}
                  {!ativo && <span className="campo-ajuda"> · qualquer valor</span>}
                </label>
                {ativo && renderizarCorpo(item)}
              </div>
            )
          })}
        </fieldset>
      ))}
    </div>
  )
}
