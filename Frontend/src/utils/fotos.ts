import { comprimirImagem } from './comprimirImagem'

/**
 * FOTOS — regras únicas do frontend, espelho do backend:
 *   - MAX_FOTOS                 ↔ app.fotos.maximo (carro, evento e clube);
 *   - MAX_BYTES_POR_FOTO        ↔ spring.servlet.multipart.max-file-size;
 *   - MAX_BYTES_TOTAL_FOTOS     ↔ app.fotos.tamanho-maximo-total (só as fotos).
 * A foto de perfil continua sendo UMA para todos os tipos de usuário.
 */
export const MAX_FOTOS = 5
export const MAX_BYTES_POR_FOTO = 20 * 1024 * 1024
export const MAX_BYTES_TOTAL_FOTOS = 100 * 1024 * 1024

/** Tipos aceitos (iguais ao backend). Com image/jpeg no accept, o iPhone já converte HEIC para JPEG. */
export const ACEITAR_IMAGENS = 'image/jpeg,image/png,.jpg,.jpeg,.png'

/** Tela de toque (celular/tablet): é onde os botões de câmera aparecem. */
export const ehTelaDeToque = () =>
  typeof window !== 'undefined' && !!window.matchMedia?.('(pointer: coarse)').matches
export const temMouse = () => typeof window !== 'undefined' && !!window.matchMedia?.('(pointer: fine)').matches

export const AJUDA_FOTO_UNICA = 'JPG, JPEG ou PNG · até 20MB'
export const AJUDA_FOTOS = 'JPG, JPEG ou PNG · até 20MB por foto · até 100MB no total'

/**
 * Pré-validação de UMA imagem (espelho de UX; a regra final é do backend:
 * 415 formato, 413 tamanho, 400 nome). Roda no arquivo já comprimido.
 */
export function validarImagemLocal(arquivo: File): string | null {
  const extensao = arquivo.name.toLowerCase().split('.').pop() ?? ''
  if (!['jpg', 'jpeg', 'png'].includes(extensao)) {
    return 'Formato de arquivo inválido. Por favor, envie apenas imagens (JPG, JPEG ou PNG).'
  }
  if (arquivo.size > MAX_BYTES_POR_FOTO) {
    return 'A foto excede o limite de 20MB.'
  }
  if (arquivo.name.includes('..')) {
    return 'Nome de arquivo inválido.'
  }
  return null
}

/**
 * Prepara UMA imagem para envio: confere formato e nome no arquivo original,
 * comprime no navegador (obrigatório em todo upload da aplicação, para gastar
 * menos rede) e confere o tamanho JÁ COMPRIMIDO.
 */
export async function prepararFoto(arquivo: File): Promise<{ arquivo: File | null; erro: string | null }> {
  const invalido = validarImagemLocal(arquivo)
  if (invalido) return { arquivo: null, erro: invalido }

  const comprimido = await comprimirImagem(arquivo)
  const grandeDemais = validarImagemLocal(comprimido)
  if (grandeDemais) return { arquivo: null, erro: grandeDemais }
  return { arquivo: comprimido, erro: null }
}

/** Soma das fotos de um envio (só as fotos; os dados do formulário não entram na conta). */
export function validarTotalDasFotos(arquivos: File[]): string | null {
  const total = arquivos.reduce((soma, arquivo) => soma + arquivo.size, 0)
  return total > MAX_BYTES_TOTAL_FOTOS ? 'O conjunto de fotos excede o limite de 100MB por envio.' : null
}
