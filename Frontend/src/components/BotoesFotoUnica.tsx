import { useRef, useState } from 'react'
import { Botao } from './Botao'
import { ACEITAR_IMAGENS, ehTelaDeToque } from '../utils/fotos'

interface BotoesFotoUnicaProps {
  /** Rótulo no computador (só galeria), ex.: "Enviar foto inicial". */
  rotulo: string
  /** Câmera aberta no celular: traseira ('environment') ou frontal ('user'). */
  camera: 'environment' | 'user'
  rotuloCamera?: string
  variante?: 'primario' | 'secundario' | 'texto'
  carregando?: boolean
  disabled?: boolean
  aoEscolher: (arquivo: File) => void
}

/**
 * Origem de UMA foto. No computador, um botão que abre a galeria; no celular,
 * "Tirar foto" (abre a câmera) e "Galeria".
 */
export function BotoesFotoUnica({
  rotulo,
  camera,
  rotuloCamera = 'Tirar foto',
  variante = 'primario',
  carregando = false,
  disabled = false,
  aoEscolher,
}: BotoesFotoUnicaProps) {
  const galeriaRef = useRef<HTMLInputElement>(null)
  const cameraRef = useRef<HTMLInputElement>(null)
  const [mostrarCamera] = useState(ehTelaDeToque)

  function aoMudar(input: HTMLInputElement) {
    const arquivo = input.files?.[0]
    input.value = ''
    if (arquivo) aoEscolher(arquivo)
  }

  return (
    <>
      {mostrarCamera && (
        <Botao variante={variante} carregando={carregando} disabled={disabled} onClick={() => cameraRef.current?.click()}>
          {rotuloCamera}
        </Botao>
      )}
      <Botao
        variante={mostrarCamera && variante === 'primario' ? 'secundario' : variante}
        carregando={carregando}
        disabled={disabled}
        onClick={() => galeriaRef.current?.click()}
      >
        {mostrarCamera ? 'Galeria' : rotulo}
      </Botao>
      <input ref={galeriaRef} type="file" accept={ACEITAR_IMAGENS} hidden onChange={(e) => aoMudar(e.target)} />
      <input
        ref={cameraRef}
        type="file"
        accept={ACEITAR_IMAGENS}
        capture={camera}
        hidden
        onChange={(e) => aoMudar(e.target)}
      />
    </>
  )
}
