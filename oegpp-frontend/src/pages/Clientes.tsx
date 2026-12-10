import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'
import { clientesApi, type Cliente, type ClienteRequest } from '../api/clientes'

const VACIO: ClienteRequest = {
  tipoDocumento: 'DNI',
  numeroDocumento: '',
  nombres: '',
  apellidoPaterno: '',
  apellidoMaterno: '',
  correo: '',
  telefono: '',
  direccion: '',
}

export default function Clientes() {
  const { puede } = useAuth()
  const [clientes, setClientes] = useState<Cliente[]>([])
  const [buscar, setBuscar] = useState('')
  const [estado, setEstado] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [formulario, setFormulario] = useState(false)
  const [editando, setEditando] = useState<number | null>(null)
  const [datos, setDatos] = useState<ClienteRequest>({ ...VACIO })
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError('')
    try {
      const respuesta = await clientesApi.listar(buscar, estado)
      setClientes(respuesta)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Error al cargar clientes')
    } finally {
      setCargando(false)
    }
  }, [buscar, estado])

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

  function editar(cliente: Cliente) {
    setDatos({
      tipoDocumento: cliente.tipoDocumento,
      numeroDocumento: cliente.numeroDocumento,
      nombres: cliente.nombres,
      apellidoPaterno: cliente.apellidoPaterno,
      apellidoMaterno: cliente.apellidoMaterno ?? '',
      correo: cliente.correo ?? '',
      telefono: cliente.telefono ?? '',
      direccion: cliente.direccion ?? '',
    })
    setEditando(cliente.idCliente)
    setFormulario(true)
    setError('')
    setMensaje('')
  }

  function cambiar(campo: keyof ClienteRequest, valor: string) {
    setDatos(anterior => ({ ...anterior, [campo]: valor }))
  }

  async function guardar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setGuardando(true)
    setError('')
    setMensaje('')

    try {
      if (editando !== null) {
        await clientesApi.actualizar(editando, datos)
        setMensaje('Cliente actualizado correctamente.')
      } else {
        await clientesApi.crear(datos)
        setMensaje('Cliente registrado correctamente.')
      }
      setFormulario(false)
      await cargar()
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo guardar')
    } finally {
      setGuardando(false)
    }
  }

  async function cambiarEstado(cliente: Cliente) {
    const activar = cliente.estado !== 'ACTIVO'
    if (!window.confirm(
      `¿Deseas ${activar ? 'activar' : 'desactivar'} a ${cliente.nombreCompleto}?`
    )) return

    setError('')
    setMensaje('')
    try {
      if (activar) await clientesApi.activar(cliente.idCliente)
      else await clientesApi.desactivar(cliente.idCliente)

      setMensaje('Estado actualizado correctamente.')
      await cargar()
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo cambiar el estado')
    }
  }

  const campoClase = 'w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-emerald-500'
  const botonPrincipal = 'rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700'

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Gestión de clientes</h1>
          <p className="mt-1 text-sm text-slate-500">
            Registro y administración de personas en OEGPP
          </p>
        </div>
        {puede('CLIENTES_CREAR') && (
          <button onClick={nuevo} className={botonPrincipal}>
            + Nuevo cliente
          </button>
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
            className={`${campoClase} max-w-sm`}
            placeholder="Buscar por nombre o documento"
            value={buscar}
            onChange={e => setBuscar(e.target.value)}
          />
          <select
            className={`${campoClase} max-w-48`}
            value={estado}
            onChange={e => setEstado(e.target.value)}
          >
            <option value="">Todos los estados</option>
            <option value="ACTIVO">Activos</option>
            <option value="INACTIVO">Inactivos</option>
          </select>
          <button onClick={() => void cargar()} className="rounded-lg border px-4 py-2 text-sm">
            Actualizar
          </button>
        </div>

        <div className="overflow-x-auto oegpp-tabla-scroll">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-100 text-slate-600">
              <tr>
                <th className="p-3">Documento</th>
                <th className="p-3">Nombre completo</th>
                <th className="p-3">Correo</th>
                <th className="p-3">Estado</th>
                <th className="p-3">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {clientes.map(cliente => (
                <tr key={cliente.idCliente} className="border-b border-slate-100">
                  <td className="p-3">
                    {cliente.tipoDocumento} {cliente.numeroDocumento}
                  </td>
                  <td className="p-3 font-medium">{cliente.nombreCompleto}</td>
                  <td className="p-3">{cliente.correo || '—'}</td>
                  <td className="p-3">
                    <span className={`rounded-full px-2 py-1 text-xs font-medium ${
                      cliente.estado === 'ACTIVO'
                        ? 'bg-emerald-100 text-emerald-700'
                        : 'bg-slate-200 text-slate-600'
                    }`}>
                      {cliente.estado}
                    </span>
                  </td>
                  <td className="p-3">
                    <div className="flex gap-3">
                      {puede('CLIENTES_EDITAR') && (
                        <button
                          className="font-medium text-blue-700 hover:underline"
                          onClick={() => editar(cliente)}
                        >
                          Editar
                        </button>
                      )}
                      {puede('CLIENTES_ELIMINAR') && (
                        <button
                          className="font-medium text-slate-600 hover:underline"
                          onClick={() => void cambiarEstado(cliente)}
                        >
                          {cliente.estado === 'ACTIVO' ? 'Desactivar' : 'Activar'}
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {cargando && <p className="p-5 text-center text-slate-500">Cargando clientes...</p>}
          {!cargando && clientes.length === 0 && (
            <p className="p-5 text-center text-slate-500">No se encontraron clientes.</p>
          )}
        </div>
      </div>

      {formulario && (
        <Modal
          titulo={editando !== null ? 'Editar cliente' : 'Registrar nuevo cliente'}
          onCerrar={() => setFormulario(false)}
          bloqueado={guardando}
          error={error}
        >
          <form onSubmit={guardar} className="space-y-4">
            <div className="grid gap-4 md:grid-cols-2">
              {([
                ['tipoDocumento', 'Tipo de documento', true],
                ['numeroDocumento', 'Número de documento', true],
                ['nombres', 'Nombres', true],
                ['apellidoPaterno', 'Apellido paterno', true],
                ['apellidoMaterno', 'Apellido materno', false],
                ['correo', 'Correo electrónico', false],
                ['telefono', 'Teléfono', false],
                ['direccion', 'Dirección', false],
              ] as const).map(([campo, etiqueta, requerido]) => (
                <label key={campo} className="block space-y-1">
                  <span className="text-sm font-medium text-slate-700">{etiqueta}</span>
                  {campo === 'tipoDocumento' ? (
                    <select
                      className={campoClase}
                      value={datos[campo]}
                      onChange={e => cambiar(campo, e.target.value)}
                    >
                      <option value="DNI">DNI</option>
                      <option value="CE">Carné de extranjería</option>
                      <option value="PASAPORTE">Pasaporte</option>
                    </select>
                  ) : (
                    <input
                      className={campoClase}
                      type={campo === 'correo' ? 'email' : 'text'}
                      required={requerido}
                      value={datos[campo]}
                      onChange={e => cambiar(campo, e.target.value)}
                    />
                  )}
                </label>
              ))}
            </div>
            <div className="flex justify-end gap-3">
              <button
                type="button"
                className="rounded-lg border px-4 py-2 text-sm"
                onClick={() => setFormulario(false)}
              >
                Cancelar
              </button>
              <button disabled={guardando} className={botonPrincipal}>
                {guardando ? 'Guardando...' : 'Guardar cliente'}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  )
}
