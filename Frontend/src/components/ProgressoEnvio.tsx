interface ProgressoEnvioProps {
  /** 0 a 100; null = nada sendo enviado. */
  percentual: number | null
}

/** Barra "Enviando fotos… 60%" (importante no celular, com até 5 fotos). */
export function ProgressoEnvio({ percentual }: ProgressoEnvioProps) {
  if (percentual === null) return null
  return (
    <div className="progresso-envio" aria-live="polite">
      <span>Enviando fotos… {percentual}%</span>
      <progress max={100} value={percentual} aria-label="Progresso do envio das fotos" />
    </div>
  )
}

/** Converte o evento de progresso do axios em percentual (0 a 100). */
export function percentualDoEnvio(evento: { loaded: number; total?: number }): number {
  if (!evento.total) return 0
  return Math.min(100, Math.round((evento.loaded / evento.total) * 100))
}
