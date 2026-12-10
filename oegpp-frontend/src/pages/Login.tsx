
import { useState, type FormEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { ApiError } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import Logo from '../components/Logo'

export default function Login() {
  const { sesion, login } = useAuth()
  const navegar = useNavigate()
  const ubicacion = useLocation()

  const [usuario, setUsuario] = useState('')
  const [password, setPassword] = useState('')
  const [mostrarPassword, setMostrarPassword] = useState(false)
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState('')

  const destino =
    (ubicacion.state as { desde?: string } | null)?.desde ?? '/'

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    if (cargando) return

    setCargando(true)
    setError('')

    try {
      await login(usuario.trim(), password)
      navegar(destino, { replace: true })
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : 'No se pudo iniciar sesión.',
      )
    } finally {
      setCargando(false)
    }
  }

  if (sesion) return <Navigate to="/" replace />

  return (
    <main className="relative flex min-h-screen flex-col overflow-hidden bg-[#071216] text-[#dae4ea]">

      {/* Fondo ambiental estático */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            'radial-gradient(ellipse at 18% 35%, rgba(16,185,129,.10), transparent 42%), radial-gradient(ellipse at 85% 85%, rgba(34,211,238,.06), transparent 38%)',
        }}
      />

      {/* Barra superior */}
      <header className="relative z-10 flex items-center justify-between border-b border-white/5 bg-[#081115]/80 px-5 py-4 sm:px-10">
        <div className="flex items-center gap-3">
          <Logo className="h-9 w-9" />
          <span className="text-lg font-bold tracking-wide text-white">
            OEGPP
          </span>
          <span className="hidden border-l border-white/15 pl-3 text-[10px] font-semibold uppercase tracking-widest text-slate-500 sm:inline">
            Portal académico
          </span>
        </div>

        <div className="flex items-center gap-2 rounded-lg border border-emerald-500/15 bg-emerald-500/5 px-3 py-2 text-xs text-emerald-300">
          <span className="h-2 w-2 rounded-full bg-emerald-400" />
          Acceso institucional
        </div>
      </header>

      {/* Contenido */}
      <div className="relative z-10 flex flex-1 items-center justify-center px-4 py-10 sm:px-8">
        <div className="grid w-full max-w-6xl overflow-hidden rounded-[24px] border border-[#2c4141]/70 bg-[#101d21] shadow-[0_30px_100px_rgba(0,0,0,.35)] lg:grid-cols-[1.15fr_.85fr]">

          {/* Panel institucional */}
          <section className="relative hidden flex-col justify-between overflow-hidden border-r border-white/5 bg-[#142226] p-10 lg:flex">

            <div
              aria-hidden="true"
              className="pointer-events-none absolute inset-0"
              style={{
                background:
                  'radial-gradient(circle at 50% 55%, rgba(16,185,129,.11), transparent 55%)',
              }}
            />

            <div className="relative">
              <div className="mb-8 flex items-center gap-3">
                <Logo className="h-10 w-10" />
                <div>
                  <p className="font-bold tracking-wider text-white">
                    OEGPP
                  </p>
                  <p className="text-[10px] uppercase tracking-widest text-emerald-400">
                    Gestión académica
                  </p>
                </div>
              </div>

              <span className="inline-flex rounded-full border border-emerald-500/20 bg-emerald-500/10 px-3 py-1.5 text-[11px] font-semibold uppercase tracking-wider text-emerald-300">
                Tecnología para la educación
              </span>

              <h1 className="mt-7 max-w-lg text-3xl font-bold leading-tight tracking-tight text-white xl:text-4xl">
                Transformando la
                <span className="block bg-gradient-to-r from-emerald-400 to-cyan-300 bg-clip-text text-transparent">
                  gestión académica
                </span>
              </h1>

              <p className="mt-4 max-w-lg text-sm leading-7 text-slate-400">
                Una plataforma para administrar cursos, matrículas,
                certificados y diplomas de manera organizada,
                segura y eficiente.
              </p>
            </div>

            {/* Ilustración ligera construida con CSS */}
            <div className="relative my-12 flex min-h-[280px] items-center justify-center">
              <div className="absolute h-56 w-72 rounded-full bg-emerald-400/10 blur-3xl" />

              <div className="absolute left-[4%] top-[22%] h-36 w-48 -rotate-12 rounded-xl border border-cyan-400/20 bg-[#142e36]/80 p-4 opacity-60 shadow-xl">
                <div className="mb-4 h-2 w-16 rounded bg-cyan-400/30" />
                <div className="mb-2 h-1.5 w-full rounded bg-white/10" />
                <div className="h-1.5 w-3/4 rounded bg-white/10" />
              </div>

              <div className="absolute right-[4%] top-[24%] h-36 w-48 rotate-12 rounded-xl border border-emerald-400/20 bg-[#14302d]/80 p-4 opacity-60 shadow-xl">
                <div className="mb-4 h-2 w-16 rounded bg-emerald-400/30" />
                <div className="mb-2 h-1.5 w-full rounded bg-white/10" />
                <div className="h-1.5 w-3/4 rounded bg-white/10" />
              </div>

              <div className="relative z-10 w-72 -rotate-3 rounded-2xl border border-emerald-400/35 bg-gradient-to-br from-[#173d3c] via-[#102b31] to-[#101b24] p-6 shadow-[0_20px_70px_rgba(16,185,129,.16)] transition-transform duration-300 hover:rotate-0">
                <div className="flex items-center justify-between">
                  <Logo className="h-8 w-8" />
                  <span className="text-[9px] tracking-[.2em] text-emerald-300">
                    OEGPP
                  </span>
                </div>

                <div className="my-7 flex flex-col items-center">
                  <div className="flex h-16 w-16 items-center justify-center rounded-full border-2 border-emerald-400/50 bg-emerald-400/10 text-3xl text-emerald-300">
                    ✓
                  </div>
                  <p className="mt-4 text-center text-xs font-semibold uppercase tracking-[.18em] text-emerald-200">
                    Certificación académica
                  </p>
                  <p className="mt-2 text-center text-[10px] text-slate-400">
                    Gestión y emisión de documentos
                  </p>
                </div>

                <div className="space-y-2">
                  <div className="h-1.5 rounded-full bg-emerald-400/20" />
                  <div className="mx-auto h-1.5 w-3/4 rounded-full bg-cyan-400/15" />
                </div>
              </div>
            </div>

            <div className="relative grid grid-cols-3 gap-3">
              {[
                ['Cursos', 'Organización'],
                ['Matrículas', 'Seguimiento'],
                ['Diplomas', 'Emisión'],
              ].map(([titulo, subtitulo]) => (
                <div
                  key={titulo}
                  className="rounded-xl border border-white/5 bg-white/[.04] p-3"
                >
                  <p className="text-xs font-semibold text-emerald-300">
                    {titulo}
                  </p>
                  <p className="mt-1 text-[10px] text-slate-500">
                    {subtitulo}
                  </p>
                </div>
              ))}
            </div>
          </section>

          {/* Panel de autenticación real */}
          <section className="flex min-h-[570px] items-center justify-center bg-[#091317] px-6 py-12 sm:px-12">
            <div className="w-full max-w-sm">

              <div className="mb-8">
                <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-emerald-500/20 bg-emerald-500/10 px-3 py-1.5 text-xs text-emerald-300">
                  <span className="h-2 w-2 rounded-full bg-emerald-400" />
                  Acceso institucional
                </div>

                <h2 className="text-3xl font-bold tracking-tight text-white">
                  Bienvenido de nuevo
                </h2>
                <p className="mt-3 text-sm leading-6 text-slate-400">
                  Ingresa tus credenciales para acceder a la plataforma.
                </p>
              </div>

              <form onSubmit={enviar} className="space-y-5">

                {error && (
                  <div
                    role="alert"
                    className="rounded-xl border border-red-500/25 bg-red-500/10 px-4 py-3 text-sm text-red-300"
                  >
                    {error}
                  </div>
                )}

                <div>
                  <label
                    htmlFor="usuario"
                    className="mb-2 block text-sm font-medium text-slate-300"
                  >
                    Usuario
                  </label>
                  <input
                    id="usuario"
                    value={usuario}
                    onChange={e => setUsuario(e.target.value)}
                    autoComplete="username"
                    placeholder="Ingresa tu usuario"
                    autoFocus
                    required
                    maxLength={100}
                    className="w-full rounded-xl border border-[#344348] bg-[#202e33] px-4 py-3.5 text-sm text-white outline-none transition-colors placeholder:text-slate-500 focus:border-emerald-400 focus:ring-2 focus:ring-emerald-400/15"
                  />
                </div>

                <div>
                  <label
                    htmlFor="password"
                    className="mb-2 block text-sm font-medium text-slate-300"
                  >
                    Contraseña
                  </label>

                  <div className="relative">
                    <input
                      id="password"
                      type={mostrarPassword ? 'text' : 'password'}
                      value={password}
                      onChange={e => setPassword(e.target.value)}
                      autoComplete="current-password"
                      placeholder="Ingresa tu contraseña"
                      required
                      className="w-full rounded-xl border border-[#344348] bg-[#202e33] px-4 py-3.5 pr-24 text-sm text-white outline-none transition-colors placeholder:text-slate-500 focus:border-emerald-400 focus:ring-2 focus:ring-emerald-400/15"
                    />

                    <button
                      type="button"
                      onClick={() => setMostrarPassword(v => !v)}
                      aria-label={
                        mostrarPassword
                          ? 'Ocultar contraseña'
                          : 'Mostrar contraseña'
                      }
                      aria-pressed={mostrarPassword}
                      className="absolute inset-y-0 right-3 my-auto rounded-lg px-3 text-xs text-emerald-300 hover:bg-white/5"
                    >
                      {mostrarPassword ? 'Ocultar' : 'Mostrar'}
                    </button>
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={cargando}
                  className="flex w-full items-center justify-center gap-3 rounded-xl bg-[#4edea3] px-5 py-3.5 font-semibold text-[#063729] transition-colors hover:bg-[#70efb7] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-400 disabled:cursor-not-allowed disabled:opacity-60"
                >
                  {cargando ? (
                    <>
                      <span className="h-4 w-4 animate-spin rounded-full border-2 border-emerald-950/20 border-t-emerald-950 motion-reduce:animate-none" />
                      Ingresando...
                    </>
                  ) : (
                    <>
                      Iniciar sesión
                      <span aria-hidden="true">→</span>
                    </>
                  )}
                </button>
              </form>

              <div className="mt-8 rounded-xl border border-white/5 bg-white/[.03] px-4 py-3 text-center">
                <p className="text-xs text-slate-400">
                  Acceso exclusivo para usuarios autorizados
                </p>
              </div>

              <p className="mt-12 text-center text-xs text-slate-600">
                © {new Date().getFullYear()} OEGPP — Sistema de Gestión Académica
              </p>
            </div>
          </section>
        </div>
      </div>
    </main>
  )
}
