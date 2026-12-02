// Endpoints da garagem do colecionador (/api/carshub/colecionador/carros).
// Cadastro: multipart (parte "dados" em Blob JSON + "arquivos"). Edição: dados em
// JSON (PATCH) e fotos pelo endpoint próprio (PUT .../fotos), independentes.
import type { AxiosProgressEvent } from 'axios'
import { api, multipartComDados } from './client'
import type {
  CarroPatchDTO,
  CarroRegistroDTO,
  CarroRespostaDTO,
  HistoricoManutencaoResponseDTO,
  PaginaRespostaDTO,
} from '../types/api'

type AoProgredir = (evento: AxiosProgressEvent) => void

/** POST /colecionador/carros — multipart "dados" + "arquivos" (opcional, até MAX_FOTOS, na ordem; a 1ª é a capa). */
export function registrarCarro(dados: CarroRegistroDTO, arquivos: File[] = [], aoProgredir?: AoProgredir) {
  const form = multipartComDados(dados)
  arquivos.forEach((arquivo) => form.append('arquivos', arquivo))
  return api.post<CarroRespostaDTO>('/colecionador/carros', form, { onUploadProgress: aoProgredir })
}

/** GET /colecionador/carros?pagina&tamanho — garagem paginada (projeção resumida + fotoCapa). */
export function listarCarros(pagina = 0, tamanho = 5) {
  return api.get<PaginaRespostaDTO<CarroRespostaDTO>>('/colecionador/carros', {
    params: { pagina, tamanho },
  })
}

/** GET /colecionador/carros/{idCarro} — detalhe COMPLETO (todos os campos + fotosCarro na ordem). */
export function buscarCarro(idCarro: string) {
  return api.get<CarroRespostaDTO>(`/colecionador/carros/${idCarro}`)
}

/** PATCH /colecionador/carros/{id} — JSON só com os dados alterados. Não mexe nas fotos. */
export function atualizarCarroParcial(idCarro: string, dados: CarroPatchDTO) {
  return api.patch<CarroRespostaDTO>(`/colecionador/carros/${idCarro}`, dados)
}

/**
 * PUT /colecionador/carros/{id}/fotos — lista FINAL de fotos na ordem (a 1ª é a capa):
 * URL atual mantida ou "novo:N" (N-ésimo arquivo de "arquivos"). Fotos fora da lista são removidas.
 */
export function salvarFotosCarro(idCarro: string, fotos: string[], arquivos: File[], aoProgredir?: AoProgredir) {
  const form = multipartComDados({ fotos })
  arquivos.forEach((arquivo) => form.append('arquivos', arquivo))
  return api.put<CarroRespostaDTO>(`/colecionador/carros/${idCarro}/fotos`, form, { onUploadProgress: aoProgredir })
}

/** DELETE /colecionador/carros/{id} — 204 (último carro revoga o título de colecionador). */
export function removerCarro(idCarro: string) {
  return api.delete(`/colecionador/carros/${idCarro}`)
}

/** GET /colecionador/carros/{id}/historico-manutencoes?pagina&tamanho — janela (mec+guincho FINALIZADO). */
export function listarHistoricoManutencoes(idCarro: string, pagina = 0, tamanho = 5) {
  return api.get<PaginaRespostaDTO<HistoricoManutencaoResponseDTO>>(
    `/colecionador/carros/${idCarro}/historico-manutencoes`,
    { params: { pagina, tamanho } },
  )
}
