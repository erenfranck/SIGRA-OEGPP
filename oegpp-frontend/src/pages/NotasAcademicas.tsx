
import { useEffect, useState, type FormEvent } from 'react'
import {
  notasApi,
  type MatriculaNota,
  type MatriculaDetalleNota,
  type ModuloNota,
} from '../api/notas'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

export default function NotasAcademicas() {
  const { puede } = useAuth()

  const [matriculas, setMatriculas] = useState<MatriculaNota[]>([])
  const [busqueda, setBusqueda] = useState('')
  const [detalle, setDetalle] = useState<MatriculaDetalleNota | null>(null)
  const [moduloSeleccionado, setModuloSeleccionado] = useState<ModuloNota | null>(null)
  const [nota, setNota] = useState('')
  const [observaciones, setObservaciones] = useState('')
  const [cargando, setCargando] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  const puedeGuardar = puede('NOTAS_CREAR') || puede('NOTAS_EDITAR')

  useEffect(() => {
    async function cargar() {
      try {
        setCargando(true)
        const datos = await notasApi.listarMatriculas()
        setMatriculas(datos)
      } catch (e) {
        setError(e instanceof Error ? e.message : 'Error al cargar matrículas')
      } finally {
        setCargando(false)
      }
    }
    void cargar()
  }, [])

  const filtradas = matriculas.filter((m) => {
    const texto = busqueda.trim().toLowerCase()
    return (
      m.cliente.toLowerCase().includes(texto) ||
      m.codigoMatricula.toLowerCase().includes(texto) ||
      m.curso.toLowerCase().includes(texto)
    )
  })

  async function seleccionarMatricula(idMatricula: number) {
    setError('')
    setMensaje('')
    setModuloSeleccionado(null)
    setDetalle(null)

    try {
      setCargando(true)
      const datos = await notasApi.obtenerMatricula(idMatricula)
      setDetalle(datos)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Error al consultar matrícula')
    } finally {
      setCargando(false)
    }
  }

  function seleccionarModulo(modulo: ModuloNota) {
    setModuloSeleccionado(modulo)
    setNota(modulo.nota === null ? '' : String(modulo.nota))
    setObservaciones(modulo.observaciones ?? '')
    setError('')
    setMensaje('')
  }

  async function guardarNota(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    if (!detalle || !moduloSeleccionado) return

    const numero = Number(nota)

    if (nota.trim() === '' || !Number.isFinite(numero) || numero < 0 || numero > 20) {
      setError('La nota debe estar entre 0 y 20.')
      return
    }

    if (!puedeGuardar) {
      setError('No tienes permisos para registrar notas.')
      return
    }

    try {
      setGuardando(true)
      setError('')
      setMensaje('')

      const actualizado = await notasApi.registrarNota(
        detalle.matricula.idMatricula,
        moduloSeleccionado.idModulo,
        {
          nota: numero,
          observaciones: observaciones.trim() || null,
        }
      )

      setDetalle(actualizado)
      setModuloSeleccionado(null)
      setMensaje('La nota académica se guardó correctamente.')

      setMatriculas((actuales) =>
        actuales.map((m) =>
          m.idMatricula === actualizado.matricula.idMatricula
            ? actualizado.matricula
            : m
        )
      )
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo guardar la nota.')
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">
          Notas Académicas
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Consulta las matrículas y registra las calificaciones de sus módulos.
        </p>
      </div>

      {error && (
        <div role="alert" className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}

      {mensaje && (
        <div role="status" className="rounded-lg border border-green-200 bg-green-50 p-3 text-sm text-green-700">
          {mensaje}
        </div>
      )}

      <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <h2 className="mb-3 text-lg font-semibold">Buscar matrícula</h2>

        <input
          value={busqueda}
          onChange={(e) => setBusqueda(e.target.value)}
          placeholder="Buscar por estudiante, código de matrícula o curso"
          className="w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-blue-500"
        />

        <div className="mt-4 max-h-72 space-y-2 overflow-y-auto">
          {cargando && <p className="text-sm text-slate-500">Cargando...</p>}

          {!cargando && filtradas.length === 0 && (
            <p className="text-sm text-slate-500">No se encontraron matrículas.</p>
          )}

          {filtradas.map((m) => (
            <button
              key={m.idMatricula}
              type="button"
              onClick={() => seleccionarMatricula(m.idMatricula)}
              className={`w-full rounded-lg border p-3 text-left transition hover:bg-slate-50 ${
                detalle?.matricula.idMatricula === m.idMatricula
                  ? 'border-blue-500 bg-blue-50'
                  : 'border-slate-200'
              }`}
            >
              <div className="font-medium">{m.cliente}</div>
              <div className="text-sm text-slate-600">
                {m.codigoMatricula} · {m.curso}
              </div>
              <div className="mt-1 text-xs text-slate-500">
                Estado: {m.estado}
              </div>
            </button>
          ))}
        </div>
      </section>

      {detalle && (
        <section className="space-y-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <div>
            <h2 className="text-lg font-semibold">Detalle académico</h2>
            <p className="text-sm text-slate-600">
              {detalle.matricula.cliente} — {detalle.matricula.curso}
            </p>
            <p className="mt-1 text-sm">
              Estado de matrícula: <strong>{detalle.matricula.estado}</strong>
            </p>
            <p className="text-sm">
              Promedio final:{' '}
              <strong>{detalle.matricula.notaFinal ?? 'Sin nota'}</strong>
            </p>
          </div>

          <div className="overflow-x-auto oegpp-tabla-scroll">
            <table className="w-full border-collapse text-left text-sm">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Módulo</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Nota</th>
                  <th className="p-3">Acción</th>
                </tr>
              </thead>
              <tbody>
                {detalle.modulos.map((modulo) => (
                  <tr key={modulo.idMatriculaModulo} className="border-b">
                    <td className="p-3">
                      <div className="font-medium">{modulo.modulo}</div>
                      <div className="text-xs text-slate-500">{modulo.codigoModulo}</div>
                    </td>
                    <td className="p-3">{modulo.estado}</td>
                    <td className="p-3">{modulo.nota ?? 'Sin nota'}</td>
                    <td className="p-3">
                      <button
                        type="button"
                        onClick={() => seleccionarModulo(modulo)}
                        disabled={!puedeGuardar || ['ANULADO', 'CANCELADO'].includes(detalle.matricula.estado) || ['ANULADO', 'CANCELADO'].includes(modulo.estado)}
                        className="rounded-lg bg-blue-600 px-3 py-1.5 text-white disabled:cursor-not-allowed disabled:opacity-50"
                      >
                        {modulo.nota === null ? 'Registrar nota' : 'Editar nota'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {moduloSeleccionado && (
            <Modal
              titulo={`Calificación: ${moduloSeleccionado.modulo}`}
              onCerrar={() => setModuloSeleccionado(null)}
              bloqueado={guardando}
              error={error}
            >
            <form onSubmit={guardarNota} className="space-y-4">

              <div>
                <label className="mb-1 block text-sm font-medium">
                  Nota (0 a 20)
                </label>
                <input
                  type="number"
                  min="0"
                  max="20"
                  step="0.01"
                  required
                  value={nota}
                  onChange={(e) => setNota(e.target.value)}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2"
                />
              </div>

              <div>
                <label className="mb-1 block text-sm font-medium">
                  Observaciones
                </label>
                <textarea
                  value={observaciones}
                  onChange={(e) => setObservaciones(e.target.value)}
                  rows={3}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2"
                  placeholder="Observaciones opcionales"
                />
              </div>

              <div className="flex flex-wrap gap-2">
                <button
                  type="submit"
                  disabled={guardando}
                  className="rounded-lg bg-blue-600 px-4 py-2 text-white disabled:opacity-50"
                >
                  {guardando ? 'Guardando...' : 'Guardar nota'}
                </button>
                <button
                  type="button"
                  onClick={() => setModuloSeleccionado(null)}
                  className="rounded-lg border border-slate-300 px-4 py-2"
                >
                  Cancelar
                </button>
              </div>
            </form>
            </Modal>
          )}
        </section>
      )}
    </div>
  )
}
