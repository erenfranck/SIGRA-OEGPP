
import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import {
  obtenerResumenReportes,
  obtenerAniosReportes,
  obtenerReportesDelAnio,
  type ResumenReportes,
  type ReporteMensual,
  type ReportesDelAnio,
} from '../api/reportes'

const TIPOS = [
  { clave: 'matriculas', titulo: 'Matrículas' },
  { clave: 'certificados', titulo: 'Certificados' },
  { clave: 'diplomas', titulo: 'Diplomas' },
  { clave: 'culminaciones', titulo: 'Módulos culminados' },
] as const

function GraficoMensual({
  titulo,
  datos,
}: {
  titulo: string
  datos: ReporteMensual[]
}) {
  const maximo = Math.max(1, ...datos.map(d => d.total))
  const total = datos.reduce((suma, d) => suma + d.total, 0)

  return (
    <section className="rounded-xl border bg-white p-5 shadow-sm">
      <div className="mb-5 flex items-center justify-between">
        <h2 className="font-semibold text-slate-800">{titulo}</h2>
        <span className="text-sm text-slate-500">
          Total anual: {total}
        </span>
      </div>

      <div className="space-y-3">
        {datos.map(d => (
          <div
            key={d.mes}
            className="grid grid-cols-[70px_1fr_35px] items-center gap-3"
          >
            <span className="text-xs text-slate-600">
              {d.nombreMes}
            </span>

            <div className="h-5 overflow-hidden rounded bg-slate-100">
              <div
                className="h-full rounded bg-blue-700 transition-all"
                style={{
                  width: `${(d.total / maximo) * 100}%`,
                }}
              />
            </div>

            <span className="text-right text-sm font-medium">
              {d.total}
            </span>
          </div>
        ))}
      </div>
    </section>
  )
}

export default function Reportes() {
  const { puede } = useAuth()
  const [resumen, setResumen] = useState<ResumenReportes | null>(null)
  const [anios, setAnios] = useState<number[]>([])
  const [anio, setAnio] = useState(new Date().getFullYear())
  const [reportes, setReportes] = useState<ReportesDelAnio | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [actualizacion, setActualizacion] = useState(0)

  const autorizado = puede('REPORTES_VER')

  useEffect(() => {
    if (!autorizado) {
      setCargando(false)
      return
    }

    let activo = true

    async function cargarInicial() {
      try {
        const [datosResumen, listaAnios] = await Promise.all([
          obtenerResumenReportes(),
          obtenerAniosReportes(),
        ])

        if (!activo) return

        setResumen(datosResumen)
        setAnios(listaAnios)
        setAnio(anterior =>
          listaAnios.includes(anterior)
            ? anterior
            : (listaAnios[0] ?? new Date().getFullYear())
        )
      } catch (err) {
        if (activo) {
          setError(
            err instanceof Error
              ? err.message
              : 'No se pudieron cargar los indicadores'
          )
        }
      }
    }

    void cargarInicial()

    return () => {
      activo = false
    }
  }, [autorizado, actualizacion])

  useEffect(() => {
    if (!autorizado) return

    let activo = true

    async function cargarMensuales() {
      setCargando(true)
      setError('')

      try {
        const datos = await obtenerReportesDelAnio(anio)
        if (activo) setReportes(datos)
      } catch (err) {
        if (activo) {
          setError(
            err instanceof Error
              ? err.message
              : 'No se pudieron cargar los reportes mensuales'
          )
          setReportes(null)
        }
      } finally {
        if (activo) setCargando(false)
      }
    }

    void cargarMensuales()

    return () => {
      activo = false
    }
  }, [anio, autorizado, actualizacion])

  if (!autorizado) {
    return (
      <div className="rounded-xl border bg-white p-6 text-red-700">
        No tienes permiso para consultar reportes.
      </div>
    )
  }

  const indicadores = [
    { titulo: 'Clientes registrados', valor: resumen?.clientes ?? 0 },
    { titulo: 'Matrículas', valor: resumen?.matriculas ?? 0 },
    { titulo: 'Certificados emitidos', valor: resumen?.certificados ?? 0 },
    { titulo: 'Diplomas emitidos', valor: resumen?.diplomas ?? 0 },
    {
      titulo: 'Módulos culminados',
      valor: resumen?.modulosCulminados ?? 0,
    },
  ]

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-800">
            Reportes Académicos y Estadísticos
          </h1>
          <p className="text-sm text-slate-500">
            Indicadores y evolución mensual de la actividad académica
          </p>
        </div>

        <button
          type="button"
          onClick={() => setActualizacion(v => v + 1)}
          className="rounded-lg bg-blue-700 px-4 py-2 text-sm text-white"
        >
          Actualizar datos
        </button>
      </div>

      {error && (
        <div className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
        {indicadores.map(item => (
          <div
            key={item.titulo}
            className="rounded-xl border bg-white p-5 shadow-sm"
          >
            <p className="text-sm text-slate-500">{item.titulo}</p>
            <p className="mt-2 text-3xl font-bold text-slate-800">
              {resumen ? item.valor : '—'}
            </p>
          </div>
        ))}
      </div>

      <div className="flex flex-wrap items-center gap-3 rounded-xl border bg-white p-4">
        <label
          htmlFor="anio-reporte"
          className="text-sm font-medium text-slate-700"
        >
          Año del reporte
        </label>

        <select
          id="anio-reporte"
          value={anio}
          onChange={e => setAnio(Number(e.target.value))}
          className="rounded-lg border px-3 py-2 text-sm"
        >
          {[...new Set([anio, ...anios])].sort((a, b) => b - a).map(a => (
            <option key={a} value={a}>{a}</option>
          ))}
        </select>
      </div>

      {cargando ? (
        <p className="text-slate-500">Cargando estadísticas...</p>
      ) : reportes ? (
        <div className="grid gap-5 xl:grid-cols-2">
          {TIPOS.map(tipo => (
            <GraficoMensual
              key={tipo.clave}
              titulo={`${tipo.titulo} — ${anio}`}
              datos={reportes[tipo.clave]}
            />
          ))}
        </div>
      ) : (
        <p className="text-slate-500">
          No se encontraron estadísticas para mostrar.
        </p>
      )}
    </div>
  )
}
