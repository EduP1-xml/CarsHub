// Serviços ofertados do mecânico (/api/carshub/mecanicos/servicos-ofertados).
import { api } from './client'
import type {
  ImpactoServicosOfertadosDTO,
  ServicosOfertados,
  ServicosOfertadosMecanicoDTO,
} from '../types/api'

/** GET — lista atual + possuiServicoAtivo (PENDENTE/CHEGOU bloqueia a alteração). */
export function buscarServicosOfertados() {
  return api.get<ServicosOfertadosMecanicoDTO>('/mecanicos/servicos-ofertados')
}

/** POST /simulacao — métricas da troca nos chamados abertos, sem gravar. 409 = bloqueado. */
export function simularServicosOfertados(servicosOfertados: ServicosOfertados[]) {
  return api.post<ImpactoServicosOfertadosDTO>('/mecanicos/servicos-ofertados/simulacao', { servicosOfertados })
}

/** PUT — grava a troca e recalcula a rede do mecânico; devolve o impacto real. 409 = bloqueado. */
export function atualizarServicosOfertados(servicosOfertados: ServicosOfertados[]) {
  return api.put<ImpactoServicosOfertadosDTO>('/mecanicos/servicos-ofertados', { servicosOfertados })
}
