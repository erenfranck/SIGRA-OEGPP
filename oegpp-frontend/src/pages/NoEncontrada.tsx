import { Link } from 'react-router-dom'

export default function NoEncontrada() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center p-6 text-center">
      <p className="text-6xl font-semibold text-esmeralda-600">404</p>
      <p className="mt-2 text-slate-600">La página que buscas no existe.</p>
      <Link to="/" className="mt-6 rounded-lg bg-esmeralda-500 px-4 py-2 font-semibold text-marino-950 hover:bg-esmeralda-400">
        Volver al inicio
      </Link>
    </div>
  )
}