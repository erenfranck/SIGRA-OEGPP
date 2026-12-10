
import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { clientesApi, type Cliente } from '../api/clientes'
import { cursosApi, type Curso } from '../api/cursos'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'
import {
  matriculasApi,
  type Matricula,
  type MatriculaRequest,
  type MatriculaDetalle,
  type MatriculaUpdateRequest,
} from '../api/matriculas'


export default function Matriculas() {
  const [matriculas, setMatriculas] = useState<Matricula[]>([])
  const [busqueda, setBusqueda] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [clientes, setClientes] = useState<Cliente[]>([])
const [cursos, setCursos] = useState<Curso[]>([])
const [mostrarFormulario, setMostrarFormulario] = useState(false)
const [guardando, setGuardando] = useState(false)
const [mensaje, setMensaje] = useState('')
const { puede } = useAuth()
const [detalle, setDetalle] = useState<MatriculaDetalle | null>(null)
const [cargandoDetalle, setCargandoDetalle] = useState(false)

const [matriculaEditando, setMatriculaEditando] = useState<Matricula | null>(null)
const [guardandoEdicion, setGuardandoEdicion] = useState(false)

const [datosEdicion, setDatosEdicion] = useState<MatriculaUpdateRequest>({
  fechaInicio: null,
  fechaFin: null,
  observaciones: '',
})


const [datos, setDatos] = useState<MatriculaRequest>({
  idCliente: 0,
  idCurso: 0,
  fechaInicio: null,
  fechaFin: null,
  observaciones: '',
})

  const cargar = useCallback(async () => {
    setCargando(true)
    setError('')

    try {
      const datos = await matriculasApi.listar()
      setMatriculas(datos)
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : 'No se pudieron cargar las matrículas'
      )
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    void cargar()
  }, [cargar])
  
async function nuevaMatricula() {
  setError('')
  setMensaje('')

  try {
    const [listaClientes, listaCursos] = await Promise.all([
      clientesApi.listar(),
      cursosApi.listar(),
    ])

    setClientes(listaClientes.filter(c => c.estado === 'ACTIVO'))
    setCursos(listaCursos.filter(c => c.estado === 'ACTIVO'))

    setDatos({
      idCliente: 0,
      idCurso: 0,
      fechaInicio: null,
      fechaFin: null,
      observaciones: '',
    })

    setMostrarFormulario(true)
  } catch (e) {
    setError(e instanceof Error ? e.message : 'Error al cargar datos')
  }
}

async function guardarMatricula(e: FormEvent<HTMLFormElement>) {
  e.preventDefault()

  if (!datos.idCliente || !datos.idCurso) {
    setError('Selecciona un cliente y un curso.')
    return
  }

  if (
    datos.fechaInicio &&
    datos.fechaFin &&
    datos.fechaFin < datos.fechaInicio
  ) {
    setError('La fecha final no puede ser anterior a la inicial.')
    return
  }

  setGuardando(true)
  setError('')
  setMensaje('')

  try {
    await matriculasApi.crear(datos)
    setMostrarFormulario(false)
    await cargar()
    setMensaje('Matrícula registrada correctamente.')
  } catch (e) {
    setError(e instanceof Error ? e.message : 'Error al registrar matrícula')
  } finally {
    setGuardando(false)
  }
}


async function verDetalle(id: number) {
  setError('')
  setDetalle(null)
  setCargandoDetalle(true)

  try {
    const resultado = await matriculasApi.obtener(id)
    setDetalle(resultado)
  } catch (e) {
    setError(
      e instanceof Error
        ? e.message
        : 'No se pudo consultar el detalle de la matrícula'
    )
  } finally {
    setCargandoDetalle(false)
  }
}

function editarMatricula(matricula: Matricula) {
  setError('')
  setMensaje('')
  setMatriculaEditando(matricula)

  setDatosEdicion({
    fechaInicio: matricula.fechaInicio,
    fechaFin: matricula.fechaFin,
    observaciones: matricula.observaciones ?? '',
  })
}

async function guardarEdicion(e: FormEvent<HTMLFormElement>) {
  e.preventDefault()

  if (!matriculaEditando) return

  if (
    datosEdicion.fechaInicio &&
    datosEdicion.fechaFin &&
    datosEdicion.fechaFin < datosEdicion.fechaInicio
  ) {
    setError('La fecha final no puede ser anterior a la inicial.')
    return
  }

  setGuardandoEdicion(true)
  setError('')
  setMensaje('')

  try {
    await matriculasApi.actualizar(
      matriculaEditando.idMatricula,
      datosEdicion
    )

    setMatriculaEditando(null)
    setDetalle(null)
    await cargar()
    setMensaje('Matrícula actualizada correctamente.')
  } catch (e) {
    setError(
      e instanceof Error
        ? e.message
        : 'No se pudo actualizar la matrícula'
    )
  } finally {
    setGuardandoEdicion(false)
  }
}

async function anularMatricula(matricula: Matricula) {
  if (
    matricula.estado === 'ANULADO' ||
    matricula.estado === 'CULMINADO'
  ) {
    setError('Esta matrícula no puede anularse.')
    return
  }

  const confirmado = window.confirm(
    `¿Estás seguro de anular la matrícula ${matricula.codigoMatricula}?\n\nEsta acción cambiará su estado a ANULADO.`
  )

  if (!confirmado) return

  setError('')
  setMensaje('')

  try {
    await matriculasApi.anular(matricula.idMatricula)

    setDetalle(null)
    setMatriculaEditando(null)

    await cargar()

    setMensaje('Matrícula anulada correctamente.')
  } catch (e) {
    setError(
      e instanceof Error
        ? e.message
        : 'No se pudo anular la matrícula'
    )
  }
}


  const filtradas = matriculas.filter((m) =>
    `${m.codigoMatricula} ${m.cliente} ${m.curso}`
      .toLowerCase()
      .includes(busqueda.trim().toLowerCase())
  )

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">
          Gestión de Matrículas
        </h1>
        {puede('MATRICULAS_CREAR') && (
  <button
    type="button"
    onClick={() => void nuevaMatricula()}
    className="mt-4 rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-700"
  >
    + Nueva matrícula
  </button>
)}
        <p className="mt-1 text-sm text-slate-600">
          Registro y consulta de cursos asociados a los clientes de OEGPP.
        </p>
      </div>

      {error && (
        <div
          role="alert"
          className="rounded-lg bg-red-50 p-4 text-red-700"
        >
          {error}
        </div>
      )}
            {mensaje && (
        <p
          role="status"
          className="rounded-lg bg-emerald-50 p-3 text-emerald-700"
        >
          {mensaje}
        </p>
      )}

      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div className="mb-4 flex flex-wrap gap-3">
          <input
            type="search"
            placeholder="Buscar por cliente, curso o código"
            value={busqueda}
            onChange={(e) => setBusqueda(e.target.value)}
            className="w-full max-w-md rounded-lg border border-slate-300 px-3 py-2"
          />

          <button
            type="button"
            onClick={() => void cargar()}
            disabled={cargando}
            className="rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white disabled:opacity-50"
          >
            Actualizar
          </button>
        </div>

        <div className="overflow-x-auto oegpp-tabla-scroll">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-100">
              <tr>
                <th className="p-3">Código</th>
                <th className="p-3">Cliente</th>
                <th className="p-3">Curso</th>
                <th className="p-3">Fecha de matrícula</th>
                <th className="p-3">Estado</th>
                <th className="p-3">Nota final</th>
                <th className="p-3">Acciones</th>
              </tr>
            </thead>

            <tbody>
              {filtradas.map((m) => (
                <tr
                  key={m.idMatricula}
                  className="border-b border-slate-100"
                >
                  <td className="p-3 font-medium">
                    {m.codigoMatricula}
                  </td>
                  <td className="p-3">{m.cliente}</td>
                  <td className="p-3">{m.curso}</td>
                  <td className="p-3">{m.fechaMatricula}</td>
                  <td className="p-3">
                    <span className="rounded-full bg-slate-100 px-2 py-1">
                      {m.estado}
                    </span>
                  </td>
                  <td className="p-3">
                    {m.notaFinal ?? 'Sin nota'}
                  </td>
                  <td className="p-3">
  <button
    type="button"
    onClick={() => void verDetalle(m.idMatricula)}
    className="rounded-lg bg-blue-600 px-3 py-2 text-white hover:bg-blue-700"
  >
    Ver detalle
  </button>
  {puede('MATRICULAS_EDITAR') && m.estado !== 'ANULADO' && (
  <button
    type="button"
    onClick={() => editarMatricula(m)}
    className="ml-2 rounded-lg bg-amber-500 px-3 py-2 text-white hover:bg-amber-600"
  >
    Editar
  </button>
)}

{puede('MATRICULAS_ELIMINAR') &&
  m.estado !== 'ANULADO' &&
  m.estado !== 'CULMINADO' && (
    <button
      type="button"
      onClick={() => void anularMatricula(m)}
      className="ml-2 rounded-lg bg-red-600 px-3 py-2 text-white hover:bg-red-700"
    >
      Anular
    </button>
)}

</td>
                </tr>
              ))}
            </tbody>
          </table>

          {cargando && (
            <p className="p-5 text-center text-slate-500">
              Cargando matrículas...
            </p>
          )}

          
          {!cargando && !error && filtradas.length === 0 && (
            <p className="p-5 text-center text-slate-500">
              No se encontraron matrículas registradas.
            </p>
          )}
        </div>
      </div>
      
{cargandoDetalle && (
  <p className="text-sm text-slate-500">
    Cargando detalle de matrícula...
  </p>
)}

{detalle && (
  <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <div className="mb-5 flex items-center justify-between">
      <h2 className="text-xl font-bold text-slate-900">
        Detalle de matrícula
      </h2>

      <button
        type="button"
        onClick={() => setDetalle(null)}
        className="rounded-lg border border-slate-300 px-3 py-2"
      >
        Cerrar
      </button>
    </div>

    <div className="mb-6 grid gap-4 text-sm md:grid-cols-2">
      <p><strong>Código:</strong> {detalle.matricula.codigoMatricula}</p>
      <p><strong>Cliente:</strong> {detalle.matricula.cliente}</p>
      <p><strong>Curso:</strong> {detalle.matricula.curso}</p>
      <p><strong>Estado:</strong> {detalle.matricula.estado}</p>
      <p><strong>Fecha de matrícula:</strong> {detalle.matricula.fechaMatricula}</p>
      <p><strong>Fecha de inicio:</strong> {detalle.matricula.fechaInicio ?? 'No registrada'}</p>
      <p><strong>Fecha de fin:</strong> {detalle.matricula.fechaFin ?? 'No registrada'}</p>
      <p><strong>Nota final:</strong> {detalle.matricula.notaFinal ?? 'Sin nota'}</p>
    </div>

    <h3 className="mb-3 text-lg font-semibold">
      Módulos del curso
    </h3>

    <div className="overflow-x-auto oegpp-tabla-scroll">
      <table className="w-full text-left text-sm">
        <thead className="bg-slate-100">
          <tr>
            <th className="p-3">Código</th>
            <th className="p-3">Módulo</th>
            <th className="p-3">Estado</th>
            <th className="p-3">Nota</th>
            <th className="p-3">Fecha de culminación</th>
          </tr>
        </thead>

        <tbody>
          {[...detalle.modulos]
            .sort((a, b) => a.orden - b.orden)
            .map(modulo => (
              <tr
                key={modulo.idMatriculaModulo}
                className="border-b border-slate-100"
              >
                <td className="p-3">{modulo.codigoModulo}</td>
                <td className="p-3">{modulo.modulo}</td>
                <td className="p-3">{modulo.estado}</td>
                <td className="p-3">
                  {modulo.nota ?? 'Sin nota'}
                </td>
                <td className="p-3">
                  {modulo.fechaCulminacion ?? 'Pendiente'}
                </td>
              </tr>
            ))}
        </tbody>
      </table>

      {detalle.modulos.length === 0 && (
        <p className="p-4 text-center text-slate-500">
          Esta matrícula no tiene módulos asociados.
        </p>
      )}
    </div>
  </div>
)}


{matriculaEditando && (
  <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <h2 className="mb-4 text-xl font-bold text-slate-900">
      Editar matrícula
    </h2>

    <p className="mb-4 text-sm text-slate-600">
      {matriculaEditando.codigoMatricula} — {matriculaEditando.cliente}
      {' — '}
      {matriculaEditando.curso}
    </p>

    <form onSubmit={guardarEdicion} className="space-y-4">
      <div className="grid gap-4 md:grid-cols-2">
        <label className="block space-y-1">
          <span className="text-sm font-medium">Fecha de inicio</span>
          <input
            type="date"
            value={datosEdicion.fechaInicio ?? ''}
            onChange={e =>
              setDatosEdicion(d => ({
                ...d,
                fechaInicio: e.target.value || null,
              }))
            }
            className="w-full rounded-lg border border-slate-300 p-2"
          />
        </label>

        <label className="block space-y-1">
          <span className="text-sm font-medium">Fecha de fin</span>
          <input
            type="date"
            value={datosEdicion.fechaFin ?? ''}
            onChange={e =>
              setDatosEdicion(d => ({
                ...d,
                fechaFin: e.target.value || null,
              }))
            }
            className="w-full rounded-lg border border-slate-300 p-2"
          />
        </label>
      </div>

      <label className="block space-y-1">
        <span className="text-sm font-medium">Observaciones</span>
        <textarea
          rows={3}
          value={datosEdicion.observaciones}
          onChange={e =>
            setDatosEdicion(d => ({
              ...d,
              observaciones: e.target.value,
            }))
          }
          className="w-full rounded-lg border border-slate-300 p-2"
        />
      </label>

      <div className="flex justify-end gap-3">
        <button
          type="button"
          onClick={() => setMatriculaEditando(null)}
          disabled={guardandoEdicion}
          className="rounded-lg border border-slate-300 px-4 py-2"
        >
          Cancelar
        </button>

        <button
          type="submit"
          disabled={guardandoEdicion}
          className="rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white disabled:opacity-50"
        >
          {guardandoEdicion ? 'Guardando...' : 'Guardar cambios'}
        </button>
      </div>  
    </form>
  </div>
)}


      {/* FORMULARIO PARA REGISTRAR MATRÍCULAS */}
      {mostrarFormulario && (
        <Modal
          titulo="Registrar nueva matrícula"
          onCerrar={() => setMostrarFormulario(false)}
          bloqueado={guardando}
          error={error}
        >

          <form onSubmit={guardarMatricula} className="space-y-4">
            <div className="grid gap-4 md:grid-cols-2">
              <label className="space-y-1">
                <span className="text-sm font-medium">Cliente *</span>
                <select
                  required
                  value={datos.idCliente || ''}
                  onChange={e =>
                    setDatos(d => ({
                      ...d,
                      idCliente: Number(e.target.value),
                    }))
                  }
                  className="w-full rounded-lg border border-slate-300 p-2"
                >
                  <option value="">Seleccionar cliente</option>
                  {clientes.map(c => (
                    <option key={c.idCliente} value={c.idCliente}>
                      {c.nombreCompleto} - {c.numeroDocumento}
                    </option>
                  ))}
                </select>
              </label>

              <label className="space-y-1">
                <span className="text-sm font-medium">Curso *</span>
                <select
                  required
                  value={datos.idCurso || ''}
                  onChange={e =>
                    setDatos(d => ({
                      ...d,
                      idCurso: Number(e.target.value),
                    }))
                  }
                  className="w-full rounded-lg border border-slate-300 p-2"
                >
                  <option value="">Seleccionar curso</option>
                  {cursos.map(c => (
                    <option key={c.idCurso} value={c.idCurso}>
                      {c.codigo} - {c.nombre}
                    </option>
                  ))}
                </select>
              </label>

              <label className="space-y-1">
                <span className="text-sm font-medium">
                  Fecha de inicio
                </span>
                <input
                  type="date"
                  value={datos.fechaInicio ?? ''}
                  onChange={e =>
                    setDatos(d => ({
                      ...d,
                      fechaInicio: e.target.value || null,
                    }))
                  }
                  className="w-full rounded-lg border border-slate-300 p-2"
                />
              </label>

              <label className="space-y-1">
                <span className="text-sm font-medium">
                  Fecha de fin
                </span>
                <input
                  type="date"
                  value={datos.fechaFin ?? ''}
                  onChange={e =>
                    setDatos(d => ({
                      ...d,
                      fechaFin: e.target.value || null,
                    }))
                  }
                  className="w-full rounded-lg border border-slate-300 p-2"
                />
              </label>
            </div>

            <label className="block space-y-1">
              <span className="text-sm font-medium">Observaciones</span>
              <textarea
                rows={3}
                value={datos.observaciones}
                onChange={e =>
                  setDatos(d => ({
                    ...d,
                    observaciones: e.target.value,
                  }))
                }
                className="w-full rounded-lg border border-slate-300 p-2"
              />
            </label>

            <div className="flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setMostrarFormulario(false)}
                className="rounded-lg border border-slate-300 px-4 py-2"
              >
                Cancelar
              </button>

              <button
                type="submit"
                disabled={guardando}
                className="rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white disabled:opacity-50"
              >
                {guardando ? 'Guardando...' : 'Guardar matrícula'}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  )
}

