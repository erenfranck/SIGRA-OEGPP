
import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import Modal from './Modal'
import { modulosApi, type Modulo, type ModuloRequest } from '../api/modulos'
import type { Curso } from '../api/cursos'

interface Props {
  curso: Curso
  onCerrar: () => void
}

const campo =
  'w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm focus:border-emerald-500 outline-none'

const boton =
  'rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50'

export default function ModulosCurso({ curso, onCerrar }: Props) {
  const { puede } = useAuth()

  const [modulos, setModulos] = useState<Modulo[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [formulario, setFormulario] = useState(false)
  const [editando, setEditando] = useState<number | null>(null)
  const [guardando, setGuardando] = useState(false)

  const [datos, setDatos] = useState<ModuloRequest>({
    idCurso: curso.idCurso,
    codigo: '',
    nombre: '',
    descripcion: '',
    orden: 1,
    horasAcademicas: 1,
    estado: 'ACTIVO',
  })

  const cargar = useCallback(async () => {
    setCargando(true)
    setError('')

    try {
      setModulos(await modulosApi.listar(curso.idCurso))
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : 'No se pudieron cargar los módulos'
      )
    } finally {
      setCargando(false)
    }
  }, [curso.idCurso])

  useEffect(() => {
    void cargar()
  }, [cargar])

  function nuevo() {
    setEditando(null)

    setDatos({
      idCurso: curso.idCurso,
      codigo: '',
      nombre: '',
      descripcion: '',
      orden: modulos.length + 1,
      horasAcademicas: 1,
      estado: 'ACTIVO',
    })

    setError('')
    setMensaje('')
    setFormulario(true)
  }

  function editar(modulo: Modulo) {
    setEditando(modulo.idModulo)

    setDatos({
      idCurso: curso.idCurso,
      codigo: modulo.codigo,
      nombre: modulo.nombre,
      descripcion: modulo.descripcion ?? '',
      orden: modulo.orden,
      horasAcademicas: modulo.horasAcademicas,
      estado: modulo.estado,
    })

    setError('')
    setMensaje('')
    setFormulario(true)
  }

  function cambiar<K extends keyof ModuloRequest>(
    clave: K,
    valor: ModuloRequest[K]
  ) {
    setDatos(actual => ({
      ...actual,
      [clave]: valor,
    }))
  }

  async function guardar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    setGuardando(true)
    setError('')
    setMensaje('')

    try {
      if (editando === null) {
        await modulosApi.crear(datos)
        setMensaje('Módulo registrado correctamente.')
      } else {
        await modulosApi.actualizar(editando, datos)
        setMensaje('Módulo actualizado correctamente.')
      }

      setFormulario(false)
      await cargar()
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : 'No se pudo guardar el módulo'
      )
    } finally {
      setGuardando(false)
    }
  }

  return (
    <section className="space-y-5 rounded-xl border border-emerald-200 bg-white p-5 shadow-sm">

      {/* Encabezado */}
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Módulos académicos
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            {curso.codigo} — {curso.nombre}
          </p>
        </div>

        <button
          type="button"
          onClick={onCerrar}
          className="rounded-lg border px-4 py-2 text-sm hover:bg-slate-50"
        >
          Cerrar
        </button>
      </div>

      {/* Opciones */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-sm text-slate-600">
          Módulos registrados: <strong>{modulos.length}</strong>
        </p>

        {puede('MODULOS_CREAR') && (
          <button
            type="button"
            className={boton}
            onClick={nuevo}
          >
            + Nuevo módulo
          </button>
        )}
      </div>

      {/* Mensajes */}
      {error && (
        <p
          role="alert"
          className="rounded-lg bg-red-50 p-3 text-sm text-red-700"
        >
          {error}
        </p>
      )}

      {mensaje && (
        <p
          role="status"
          className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700"
        >
          {mensaje}
        </p>
      )}

      {/* Tabla */}
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-100 text-slate-600">
            <tr>
              <th className="p-3">Orden</th>
              <th className="p-3">Código</th>
              <th className="p-3">Módulo</th>
              <th className="p-3">Horas</th>
              <th className="p-3">Estado</th>
              <th className="p-3">Acciones</th>
            </tr>
          </thead>

          <tbody>
            {[...modulos]
              .sort((a, b) => a.orden - b.orden)
              .map(modulo => (
                <tr
                  key={modulo.idModulo}
                  className="border-b border-slate-100"
                >
                  <td className="p-3">{modulo.orden}</td>
                  <td className="p-3">{modulo.codigo}</td>
                  <td className="p-3 font-medium">{modulo.nombre}</td>
                  <td className="p-3">{modulo.horasAcademicas}</td>

                  <td className="p-3">
                    <span
                      className={
                        modulo.estado === 'ACTIVO'
                          ? 'text-emerald-700'
                          : 'text-slate-500'
                      }
                    >
                      {modulo.estado}
                    </span>
                  </td>

                  <td className="p-3">
                    {puede('MODULOS_EDITAR') && (
                      <button
                        type="button"
                        className="font-medium text-blue-700 hover:underline"
                        onClick={() => editar(modulo)}
                      >
                        Editar
                      </button>
                    )}
                  </td>
                </tr>
              ))}
          </tbody>
        </table>

        {cargando && (
          <p className="p-4 text-center text-slate-500">
            Cargando módulos...
          </p>
        )}

        {!cargando && modulos.length === 0 && !error && (
          <p className="p-4 text-center text-slate-500">
            Este curso todavía no tiene módulos registrados.
          </p>
        )}
      </div>

      {/* Formulario */}
      {formulario && (
        <Modal
          titulo={editando === null ? 'Registrar módulo' : 'Editar módulo'}
          onCerrar={() => setFormulario(false)}
          bloqueado={guardando}
          error={error}
        >
        <form
          onSubmit={guardar}
          className="space-y-4"
        >

          <div className="grid gap-4 md:grid-cols-2">

            <label className="space-y-1">
              <span className="text-sm font-medium">
                Código *
              </span>

              <input
                className={campo}
                required
                maxLength={30}
                value={datos.codigo}
                onChange={e =>
                  cambiar('codigo', e.target.value)
                }
              />
            </label>

            <label className="space-y-1">
              <span className="text-sm font-medium">
                Nombre *
              </span>

              <input
                className={campo}
                required
                maxLength={150}
                value={datos.nombre}
                onChange={e =>
                  cambiar('nombre', e.target.value)
                }
              />
            </label>

            <label className="space-y-1">
              <span className="text-sm font-medium">
                Orden *
              </span>

              <input
                className={campo}
                type="number"
                min={1}
                required
                value={datos.orden}
                onChange={e =>
                  cambiar('orden', Number(e.target.value))
                }
              />
            </label>

            <label className="space-y-1">
              <span className="text-sm font-medium">
                Horas académicas *
              </span>

              <input
                className={campo}
                type="number"
                min={1}
                required
                value={datos.horasAcademicas}
                onChange={e =>
                  cambiar(
                    'horasAcademicas',
                    Number(e.target.value)
                  )
                }
              />
            </label>

            <label className="space-y-1">
              <span className="text-sm font-medium">
                Estado
              </span>

              <select
                className={campo}
                value={datos.estado}
                onChange={e =>
                  cambiar('estado', e.target.value)
                }
              >
                <option value="ACTIVO">Activo</option>
                <option value="INACTIVO">Inactivo</option>
              </select>
            </label>

            <label className="space-y-1 md:col-span-2">
              <span className="text-sm font-medium">
                Descripción
              </span>

              <textarea
                className={campo}
                rows={3}
                value={datos.descripcion}
                onChange={e =>
                  cambiar('descripcion', e.target.value)
                }
              />
            </label>
          </div>

          <div className="flex justify-end gap-3">
            <button
              type="button"
              className="rounded-lg border px-4 py-2 text-sm"
              onClick={() => setFormulario(false)}
            >
              Cancelar
            </button>

            <button
              type="submit"
              disabled={guardando}
              className={boton}
            >
              {guardando
                ? 'Guardando...'
                : 'Guardar módulo'}
            </button>
          </div>
        </form>
        </Modal>
      )}
    </section>
  )
}
