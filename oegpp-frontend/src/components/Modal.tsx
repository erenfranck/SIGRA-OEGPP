import { useEffect, useState, type ReactNode } from 'react'
import { createPortal } from 'react-dom'

interface ModalProps {
  titulo: string
  onCerrar: () => void
  children: ReactNode
  ancho?: string
  bloqueado?: boolean
  error?: string
}

// Cuadro flotante al frente de la pantalla para registrar o editar datos.
// Se cierra con la X, con Escape o al hacer clic fuera del cuadro.
export default function Modal({
  titulo,
  onCerrar,
  children,
  ancho = 'max-w-2xl',
  bloqueado = false,
  error = '',
}: ModalProps) {
  const [cerrando, setCerrando] = useState(false)

  const pedirCierre = () => {
    if (bloqueado || cerrando) return
    setCerrando(true)
  }

  useEffect(() => {
    const alPulsar = (e: KeyboardEvent) => {
      if (e.key === 'Escape') pedirCierre()
    }
    window.addEventListener('keydown', alPulsar)
    return () => window.removeEventListener('keydown', alPulsar)
  })

  return createPortal(
    <div
      className={`oegpp-modal-fondo fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4 ${cerrando ? 'oegpp-modal-salida' : ''}`}
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) pedirCierre()
      }}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={titulo}
        className={`oegpp-modal-contenido w-full ${ancho} overflow-y-auto rounded-3xl p-6 shadow-2xl ${cerrando ? 'oegpp-modal-contenido-salida' : ''}`}
        onAnimationEnd={(e) => {
          if (cerrando && e.target === e.currentTarget) onCerrar()
        }}
        style={{
          background: 'var(--ui-panel)',
          color: 'var(--ui-text)',
          maxHeight: '90vh',
        }}
      >
        <div className="mb-5 flex items-center justify-between">
          <h2 className="text-xl font-bold">{titulo}</h2>
          <button
            type="button"
            disabled={bloqueado}
            onClick={pedirCierre}
            aria-label="Cerrar formulario"
            className="text-xl"
          >
            ×
          </button>
        </div>
        {error && (
          <p role="alert" className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">
            {error}
          </p>
        )}
        {children}
      </div>
    </div>,
    document.body,
  )
}
