import { useState } from 'react'

// Muestra /logo.png; si el archivo no está, muestra las letras EP.
export default function Logo({ className = 'h-10 w-10' }: { className?: string }) {
  const [fallo, setFallo] = useState(false)
  if (fallo) {
    return (
      <div className={`${className} flex items-center justify-center rounded-lg bg-esmeralda-500 font-bold text-marino-950`}>
        EP
      </div>
    )
  }
  return <img src="/logo.png" alt="OEGPP" className={`${className} object-contain`} onError={() => setFallo(true)} />
}