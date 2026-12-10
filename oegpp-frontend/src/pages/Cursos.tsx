import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'
import { cursosApi, type Curso, type CursoRequest } from '../api/cursos'
import ModulosCurso from '../components/ModulosCurso'

const VACIO: CursoRequest = {
  codigo: '',
  nombre: '',
  descripcion: '',
  horasAcademicas: 1,
  modalidad: 'VIRTUAL',
  estado: 'ACTIVO',
  fechaInicio: null,
  fechaFin: null,
}

const campo = 'w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-emerald-500'
const principal = 'rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50'

export default function Cursos() {
  const { puede } = useAuth()
  const [cursos, setCursos] = useState<Curso[]>([])
  const [busqueda, setBusqueda] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [formulario, setFormulario] = useState(false)
  const [editando, setEditando] = useState<number | null>(null)
  const [datos, setDatos] = useState<CursoRequest>({ ...VACIO })
  const [guardando, setGuardando] = useState(false)
  const [cursoSeleccionado, setCursoSeleccionado] = useState<Curso | null>(null)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError('')
    try {
      setCursos(await cursosApi.listar())
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Error al cargar cursos')
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    void cargar()
  }, [cargar])

  function nuevo() {
    setDatos({ ...VACIO })
    setEditando(null)
    setFormulario(true)
    setError('')
    setMensaje('')
  }

  function editar(curso: Curso) {
    setDatos({
      codigo: curso.codigo,
      nombre: curso.nombre,
      descripcion: curso.descripcion ?? '',
      horasAcademicas: curso.horasAcademicas,
      modalidad: curso.modalidad,
      estado: curso.estado,
      fechaInicio: curso.fechaInicio,
      fechaFin: curso.fechaFin,
    })
    setEditando(curso.idCurso)
    setFormulario(true)
    setError('')
    setMensaje('')
  }

  function cambiar<K extends keyof CursoRequest>(clave: K, valor: CursoRequest[K]) {
    setDatos(anterior => ({ ...anterior, [clave]: valor }))
  }

  async function guardar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    if (datos.fechaInicio && datos.fechaFin && datos.fechaFin < datos.fechaInicio) {
      setError('La fecha de fin no puede ser anterior a la fecha de inicio.')
      return
    }

    setGuardando(true)
    setError('')
    setMensaje('')
    try {
      if (editando === null) {
        await cursosApi.crear({ ...datos, modalidad: 'VIRTUAL' })
        setMensaje('Curso registrado correctamente.')
      } else {
        await cursosApi.actualizar(editando, { ...datos, modalidad: 'VIRTUAL' })
        setMensaje('Curso actualizado correctamente.')
      }
      setFormulario(false)
      await cargar()
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo guardar el curso')
    } finally {
      setGuardando(false)
    }
  }

  const filtrados = cursos.filter(c =>
    `${c.codigo} ${c.nombre} ${c.modalidad}`.toLowerCase().includes(busqueda.toLowerCase())
  )

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Gestión de cursos</h1>
          <p className="mt-1 text-sm text-slate-500">
            Administración de la oferta académica de OEGPP
          </p>
        </div>
        {puede('CURSOS_CREAR') && (
          <button className={principal} onClick={nuevo}>+ Nuevo curso</button>
        )}
      </div>

      {error && (
        <div role="alert" className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}
      {mensaje && (
        <div role="status" className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700">
          {mensaje}
        </div>
      )}

      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div className="mb-4 flex flex-wrap gap-3">
          <input
            className={`${campo} max-w-sm`}
            placeholder="Buscar por código, nombre o modalidad"
            value={busqueda}
            onChange={e => setBusqueda(e.target.value)}
          />
          <button className="rounded-lg border px-4 py-2 text-sm" onClick={() => void cargar()}>
            Actualizar
          </button>
        </div>

        <div className="overflow-x-auto oegpp-tabla-scroll">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-100 text-slate-600">
              <tr>
                <th className="p-3">Código</th>
                <th className="p-3">Curso</th>
                <th className="p-3">Horas</th>
                <th className="p-3">Modalidad</th>
                <th className="p-3">Estado</th>
                <th className="p-3">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {filtrados.map(curso => (
                <tr key={curso.idCurso} className="border-b border-slate-100">
                  <td className="p-3 font-medium">{curso.codigo}</td>
                  <td className="p-3">{curso.nombre}</td>
                  <td className="p-3">{curso.horasAcademicas}</td>
                  <td className="p-3">{curso.modalidad}</td>
                  <td className="p-3">
                    <span className={`rounded-full px-2 py-1 text-xs font-medium ${
                      curso.estado === 'ACTIVO'
                        ? 'bg-emerald-100 text-emerald-700'
                        : 'bg-slate-200 text-slate-600'
                    }`}>
                      {curso.estado}
                    </span>
                  </td>
                  <td className="p-3">
  <div className="flex flex-wrap gap-3">
    {puede('CURSOS_EDITAR') && (
      <button
        className="font-medium text-blue-700 hover:underline"
        onClick={() => editar(curso)}
      >
        Editar
      </button>
    )}

    {puede('MODULOS_VER') && (
      <button
        className="font-medium text-emerald-700 hover:underline"
        onClick={() => {
          setCursoSeleccionado(curso)
          setFormulario(false)
        }}
      >
        Ver módulos
      </button>
    )}
  </div>
</td>
                </tr>
              ))}
            </tbody>
          </table>
          {cargando && <p className="p-5 text-center text-slate-500">Cargando cursos...</p>}
          {!cargando && filtrados.length === 0 && (
            <p className="p-5 text-center text-slate-500">No se encontraron cursos.</p>
          )}
        </div>
      </div>

      {formulario && (
        <Modal
          titulo={editando === null ? 'Registrar curso' : 'Editar curso'}
          onCerrar={() => setFormulario(false)}
          bloqueado={guardando}
          error={error}
        >
          <form onSubmit={guardar} className="space-y-4">
            <div className="grid gap-4 md:grid-cols-2">
              <label className="space-y-1">
                <span className="text-sm font-medium">Código *</span>
                <input className={campo} maxLength={30} required value={datos.codigo}
                  onChange={e => cambiar('codigo', e.target.value)} />
              </label>
              <label className="space-y-1">
                <span className="text-sm font-medium">Nombre *</span>
                <input className={campo} maxLength={150} required value={datos.nombre}
                  onChange={e => cambiar('nombre', e.target.value)} />
              </label>
              <label className="space-y-1">
                <span className="text-sm font-medium">Horas académicas *</span>
                <input className={campo} type="number" min={1} required value={datos.horasAcademicas}
                  onChange={e => cambiar('horasAcademicas', Number(e.target.value))} />
              </label>
              <label className="space-y-1">
  <span className="text-sm font-medium">Modalidad *</span>
  <input
    type="text"
    className={`${campo} bg-slate-100`}
    value="VIRTUAL"
    readOnly
  />
</label>
              <label className="space-y-1">
                <span className="text-sm font-medium">Fecha de inicio</span>
                <input className={campo} type="date" value={datos.fechaInicio ?? ''}
                  onChange={e => cambiar('fechaInicio', e.target.value || null)} />
              </label>
              <label className="space-y-1">
                <span className="text-sm font-medium">Fecha de fin</span>
                <input className={campo} type="date" value={datos.fechaFin ?? ''}
                  onChange={e => cambiar('fechaFin', e.target.value || null)} />
              </label>
              <label className="space-y-1">
                <span className="text-sm font-medium">Estado</span>
                <select className={campo} value={datos.estado}
                  onChange={e => cambiar('estado', e.target.value)}>
                  <option value="ACTIVO">Activo</option>
                  <option value="INACTIVO">Inactivo</option>
                </select>
              </label>
              <label className="space-y-1 md:col-span-2">
                <span className="text-sm font-medium">Descripción</span>
                <textarea className={campo} rows={3} value={datos.descripcion}
                  onChange={e => cambiar('descripcion', e.target.value)} />
              </label>
            </div>
            <div className="flex justify-end gap-3">
              <button type="button" className="rounded-lg border px-4 py-2 text-sm"
                onClick={() => setFormulario(false)}>
                Cancelar
              </button>
              <button className={principal} disabled={guardando}>
                {guardando ? 'Guardando...' : 'Guardar curso'}
              </button>
            </div>
          </form>
        </Modal>
      )}
      {cursoSeleccionado && puede('MODULOS_VER') && (
        <ModulosCurso
          curso={cursoSeleccionado}
          onCerrar={() => setCursoSeleccionado(null)}
        />
      )}
    </div>
  )
}
