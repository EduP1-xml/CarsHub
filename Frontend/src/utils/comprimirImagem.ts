/**
 * REGRA DO PROJETO: toda imagem é comprimida no navegador antes do envio,
 * para reduzir o uso de rede (principalmente em dados móveis).
 *
 *   - no máximo 1920px no maior lado (sem ampliar imagens menores);
 *   - JPEG com qualidade 0,85, com a orientação EXIF já aplicada;
 *   - fundo branco (um PNG transparente não fica com fundo preto);
 *   - o nome passa a terminar em .jpg (o backend valida pela extensão).
 *
 * Se a versão comprimida ficar MAIOR que a original (imagem pequena ou já
 * otimizada) ou o navegador não conseguir ler a imagem, a original é mantida.
 * Uma foto típica de celular (3 a 8 MB) cai para cerca de 0,5 a 1,5 MB.
 */
const LADO_MAXIMO = 1920
const QUALIDADE_JPEG = 0.85

export async function comprimirImagem(arquivo: File): Promise<File> {
  let bitmap: ImageBitmap
  try {
    bitmap = await createImageBitmap(arquivo, { imageOrientation: 'from-image' })
  } catch {
    return arquivo
  }

  try {
    const escala = Math.min(1, LADO_MAXIMO / Math.max(bitmap.width, bitmap.height))
    const largura = Math.max(1, Math.round(bitmap.width * escala))
    const altura = Math.max(1, Math.round(bitmap.height * escala))

    const canvas = document.createElement('canvas')
    canvas.width = largura
    canvas.height = altura
    const contexto = canvas.getContext('2d')
    if (!contexto) return arquivo

    contexto.fillStyle = '#ffffff'
    contexto.fillRect(0, 0, largura, altura)
    contexto.drawImage(bitmap, 0, 0, largura, altura)

    const blob = await new Promise<Blob | null>((resolver) => canvas.toBlob(resolver, 'image/jpeg', QUALIDADE_JPEG))
    if (!blob || blob.size >= arquivo.size) return arquivo

    const base = arquivo.name.replace(/\.[^.]*$/, '') || 'foto'
    return new File([blob], `${base}.jpg`, { type: 'image/jpeg', lastModified: Date.now() })
  } finally {
    bitmap.close()
  }
}
