import { useEffect, useState } from 'react'

type Tema = 'light' | 'dark'
const temaInicial = (): Tema => {
  const guardado = localStorage.getItem('oegpp-tema')
  if (guardado === 'light' || guardado === 'dark') return guardado
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}
export default function ThemeToggle() {
  const [tema, setTema] = useState<Tema>(temaInicial)
  useEffect(() => {
    document.documentElement.dataset.theme = tema
    localStorage.setItem('oegpp-tema', tema)
  }, [tema])
  return <button className="oegpp-icon-button" aria-label={tema === 'dark' ? 'Activar modo claro' : 'Activar modo oscuro'} title={tema === 'dark' ? 'Modo claro' : 'Modo oscuro'} onClick={() => setTema(t => t === 'dark' ? 'light' : 'dark')}>{tema === 'dark' ? '☀' : '☾'}</button>
}
