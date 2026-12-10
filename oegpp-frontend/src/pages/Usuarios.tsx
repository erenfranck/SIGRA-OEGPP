import { useCallback, useEffect, useState } from 'react'
import { ApiError } from '../api/client'
import {
  listarUsuarios,
  listarRoles,
  crearUsuario,
  actualizarUsuario,
  cambiarEstadoUsuario,
} from '../api/usuarios'
import type {
  Usuario,
  Rol,
  CrearUsuario,
  ActualizarUsuario,
} from '../api/usuarios'
import { useAuth } from '../auth/AuthContext'

type Formulario = {
  usuario: string
  password: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string
  correo: string
  telefono: string
  idRol: string
}

const formularioVacio: Formulario = {
  usuario: '',
  password: '',
  nombres: '',
  apellidoPaterno: '',
  apellidoMaterno: '',
  correo: '',
  telefono: '',
  idRol: '',
}

function mensajeError(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'Ocurrió un error inesperado.'
}

export default function Usuarios() {
  const { puede, sesion } = useAuth()

  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [roles, setRoles] = useState<Rol[]>([])
  const [buscar, setBuscar] = useState('')
  const [estado, setEstado] = useState('')
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  const [modalAbierto, setModalAbierto] = useState(false)
  const [modalCerrando, setModalCerrando] = useState(false)

  const cerrarModal = () => {
    if (guardando || modalCerrando) return
    setModalCerrando(true)
  }
  const [editando, setEditando] = useState<Usuario | null>(null)
  const [formulario, setFormulario] = useState<Formulario>(formularioVacio)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError('')

    try {
      const [listaUsuarios, listaRoles] = await Promise.all([
        listarUsuarios(buscar, estado),
        listarRoles(),
      ])
      setUsuarios(listaUsuarios)
      setRoles(listaRoles)
    } catch (e) {
      setError(mensajeError(e))
    } finally {
      setCargando(false)
    }
  }, [buscar, estado])

  useEffect(() => {
    void cargar()
  }, [cargar])

  const abrirNuevo = () => {
    setEditando(null)
    setFormulario(formularioVacio)
    setError('')
    setModalCerrando(false)
    setModalAbierto(true)
  }

  const abrirEdicion = (usuario: Usuario) => {
    setEditando(usuario)
    setFormulario({
      usuario: usuario.usuario,
      password: '',
      nombres: usuario.nombres,
      apellidoPaterno: usuario.apellidoPaterno,
      apellidoMaterno: usuario.apellidoMaterno ?? '',
      correo: usuario.correo ?? '',
      telefono: usuario.telefono ?? '',
      idRol: String(usuario.idRol),
    })
    setError('')
    setModalCerrando(false)
    setModalAbierto(true)
  }

  const actualizarCampo = (campo: keyof Formulario, valor: string) => {
    setFormulario(actual => ({ ...actual, [campo]: valor }))
  }

  const guardar = async (evento: React.FormEvent<HTMLFormElement>) => {
    evento.preventDefault()

    if (guardando) return

    setGuardando(true)
    setError('')
    setMensaje('')

    try {
      const datosComunes: ActualizarUsuario = {
        nombres: formulario.nombres.trim(),
        apellidoPaterno: formulario.apellidoPaterno.trim(),
        apellidoMaterno: formulario.apellidoMaterno.trim(),
        correo: formulario.correo.trim(),
        telefono: formulario.telefono.trim(),
        idRol: Number(formulario.idRol),
      }

      if (!formulario.idRol || !Number.isInteger(datosComunes.idRol) || datosComunes.idRol <= 0) {
        throw new Error('Selecciona un rol válido.')
      }

      if (editando) {
        await actualizarUsuario(editando.idUsuario, datosComunes)
        setMensaje('Colaborador actualizado correctamente.')
      } else {
        const datos: CrearUsuario = {
          ...datosComunes,
          usuario: formulario.usuario.trim(),
          password: formulario.password,
        }
        await crearUsuario(datos)
        setMensaje('Colaborador registrado correctamente.')
      }

      setModalAbierto(false)
      await cargar()
    } catch (e) {
      setError(mensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  const cambiarEstado = async (usuario: Usuario) => {
    const activar = usuario.estado !== 'ACTIVO'
    const accion = activar ? 'activar' : 'desactivar'

    if (!window.confirm(`¿Deseas ${accion} la cuenta de ${usuario.nombreCompleto}?`)) {
      return
    }

    setGuardando(true)
    setError('')
    setMensaje('')

    try {
      await cambiarEstadoUsuario(usuario.idUsuario, activar)
      setMensaje(`Cuenta ${activar ? 'activada' : 'desactivada'} correctamente.`)
      await cargar()
    } catch (e) {
      setError(mensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  const activos = usuarios.filter(u => u.estado === 'ACTIVO').length
  const inactivos = usuarios.filter(u => u.estado !== 'ACTIVO').length
  const rolesActivos = roles.filter(r => r.estado === 'ACTIVO')

  return (
    <section className="oegpp-dashboard">
      <div className="oegpp-welcome">
        <div>
          <h1>
            Gestión de <span>colaboradores</span>
          </h1>
          <p>
            Administra las cuentas, los roles y el acceso del personal de OEGPP S.A.C.
          </p>
        </div>

        {puede('USUARIOS_CREAR') && (
          <button type="button" className="oegpp-primary" onClick={abrirNuevo}>
            + Nuevo colaborador
          </button>
        )}
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <div className="oegpp-card">
          <p className="text-sm" style={{ color: 'var(--ui-muted)' }}>Colaboradores encontrados</p>
          <strong className="mt-3 block text-3xl">{usuarios.length}</strong>
          <span className="mt-2 block text-xs" style={{ color: 'var(--ui-muted)' }}>
            Según los filtros actuales
          </span>
        </div>

        <div className="oegpp-card">
          <p className="text-sm" style={{ color: 'var(--ui-muted)' }}>Cuentas activas</p>
          <strong className="mt-3 block text-3xl text-emerald-500">{activos}</strong>
          <span className="mt-2 block text-xs" style={{ color: 'var(--ui-muted)' }}>
            {inactivos} inactivas en los resultados
          </span>
        </div>

        <div className="oegpp-card">
          <p className="text-sm" style={{ color: 'var(--ui-muted)' }}>Roles disponibles</p>
          <strong className="mt-3 block text-3xl">{rolesActivos.length}</strong>
          <span className="mt-2 block text-xs" style={{ color: 'var(--ui-muted)' }}>
            Roles habilitados en el sistema
          </span>
        </div>
      </div>

      <div className="oegpp-card">
        <div className="oegpp-card-heading">
          <h2>Directorio de colaboradores</h2>
          <span>Administración de usuarios</span>
        </div>

        <div className="mb-5 flex flex-wrap gap-3">
          <input
            type="search"
            placeholder="Buscar por nombre o usuario..."
            value={buscar}
            onChange={e => setBuscar(e.target.value)}
            aria-label="Buscar colaboradores"
            className="min-w-52 flex-1 rounded-xl border px-4 py-3 text-sm outline-none focus:border-emerald-500"
            style={{
              background: 'var(--ui-panel)',
              color: 'var(--ui-text)',
              borderColor: 'var(--ui-border)',
            }}
          />

          <select
            value={estado}
            onChange={e => setEstado(e.target.value)}
            aria-label="Filtrar por estado"
            className="rounded-xl border px-4 py-3 text-sm"
            style={{
              background: 'var(--ui-panel)',
              color: 'var(--ui-text)',
              borderColor: 'var(--ui-border)',
            }}
          >
            <option value="">Todos los estados</option>
            <option value="ACTIVO">Activos</option>
            <option value="INACTIVO">Inactivos</option>
          </select>

          <button
            type="button"
            onClick={() => void cargar()}
            disabled={cargando}
            className="rounded-xl border px-4 py-3 text-sm disabled:opacity-50"
            style={{ borderColor: 'var(--ui-border)' }}
          >
            Actualizar
          </button>
        </div>

        {mensaje && (
          <p role="status" className="mb-4 rounded-xl bg-emerald-50 p-3 text-sm text-emerald-700">
            {mensaje}
          </p>
        )}

        {error && (
          <p role="alert" className="mb-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">
            {error}
          </p>
        )}

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead style={{ background: 'var(--ui-hover)' }}>
              <tr>
                <th className="px-4 py-4">Colaborador</th>
                <th className="px-4 py-4">Usuario</th>
                <th className="px-4 py-4">Correo</th>
                <th className="px-4 py-4">Rol</th>
                <th className="px-4 py-4">Estado</th>
                <th className="px-4 py-4">Acciones</th>
              </tr>
            </thead>

            <tbody>
              {usuarios.map(usuario => (
                <tr key={usuario.idUsuario} className="border-b" style={{ borderColor: 'var(--ui-border)' }}>
                  <td className="px-4 py-4">
                    <div className="flex items-center gap-3">
                      <span className="oegpp-avatar">
                        {usuario.nombres.slice(0, 1).toUpperCase()}
                        {usuario.apellidoPaterno.slice(0, 1).toUpperCase()}
                      </span>
                      <div>
                        <strong className="block text-sm">{usuario.nombreCompleto}</strong>
                        <small style={{ color: 'var(--ui-muted)' }}>
                          ID #{usuario.idUsuario}
                        </small>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-4">{usuario.usuario}</td>
                  <td className="px-4 py-4">{usuario.correo || '—'}</td>
                  <td className="px-4 py-4">
                    <span className="rounded-lg px-3 py-1 text-xs" style={{ background: 'var(--ui-hover)' }}>
                      {usuario.rol}
                    </span>
                  </td>
                  <td className="px-4 py-4">
                    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
                      usuario.estado === 'ACTIVO'
                        ? 'bg-emerald-100 text-emerald-800'
                        : 'bg-slate-200 text-slate-700'
                    }`}>
                      {usuario.estado}
                    </span>
                  </td>
                  <td className="px-4 py-4">
                    <div className="flex flex-wrap gap-2">
                      {puede('USUARIOS_EDITAR') && (
                        <button
                          type="button"
                          onClick={() => abrirEdicion(usuario)}
                          className="rounded-lg border px-3 py-2 text-xs hover:text-emerald-500"
                          style={{ borderColor: 'var(--ui-border)' }}
                        >
                          Editar
                        </button>
                      )}

                      {usuario.estado === 'ACTIVO'
                        ? puede('USUARIOS_ELIMINAR') && (
                            <button
                              type="button"
                              disabled={guardando || usuario.usuario === sesion?.usuario}
                              onClick={() => void cambiarEstado(usuario)}
                              className="rounded-lg border border-red-200 px-3 py-2 text-xs text-red-500 disabled:opacity-40"
                            >
                              Desactivar
                            </button>
                          )
                        : puede('USUARIOS_EDITAR') && (
                            <button
                              type="button"
                              disabled={guardando}
                              onClick={() => void cambiarEstado(usuario)}
                              className="rounded-lg border border-emerald-300 px-3 py-2 text-xs text-emerald-500 disabled:opacity-40"
                            >
                              Activar
                            </button>
                          )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {cargando && (
            <p className="p-6 text-center text-sm" style={{ color: 'var(--ui-muted)' }}>
              Cargando colaboradores...
            </p>
          )}

          {!cargando && !error && usuarios.length === 0 && (
            <p className="p-6 text-center text-sm" style={{ color: 'var(--ui-muted)' }}>
              No se encontraron colaboradores.
            </p>
          )}
        </div>
      </div>

      {modalAbierto && (
        <div className={`oegpp-modal-fondo fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4 ${modalCerrando ? "oegpp-modal-salida" : ""}`}>
          <div
            role="dialog"
            aria-modal="true"
            aria-labelledby="titulo-formulario-colaborador"
            className={`oegpp-modal-contenido w-full max-w-2xl overflow-y-auto rounded-3xl p-6 shadow-2xl ${modalCerrando ? "oegpp-modal-contenido-salida" : ""}`}
            onAnimationEnd={(e) => {
              if (modalCerrando && e.target === e.currentTarget) {
                setModalAbierto(false)
                setModalCerrando(false)
              }
            }}
            style={{
              background: 'var(--ui-panel)',
              color: 'var(--ui-text)',
              maxHeight: '90vh',
            }}
          >
            <div className="mb-5 flex items-center justify-between">
              <h2 id="titulo-formulario-colaborador" className="text-xl font-bold">
                {editando ? 'Editar colaborador' : 'Nuevo colaborador'}
              </h2>
              <button
                type="button"
                disabled={guardando}
                onClick={cerrarModal}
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

            <form onSubmit={guardar} className="grid gap-4 sm:grid-cols-2">
              {!editando && (
                <>
                  <label className="grid gap-1 text-sm">
                    Usuario
                    <input
                      required
                      minLength={4}
                      maxLength={50}
                      pattern="[A-Za-z0-9._-]+"
                      value={formulario.usuario}
                      onChange={e => actualizarCampo('usuario', e.target.value)}
                      className="rounded-xl border p-3"
                    />
                  </label>

                  <label className="grid gap-1 text-sm">
                    Contraseña inicial
                    <input
                      required
                      type="password"
                      minLength={8}
                      maxLength={72}
                      autoComplete="new-password"
                      value={formulario.password}
                      onChange={e => actualizarCampo('password', e.target.value)}
                      className="rounded-xl border p-3"
                    />
                  </label>
                </>
              )}

              <label className="grid gap-1 text-sm">
                Nombres
                <input
                  required
                  maxLength={100}
                  value={formulario.nombres}
                  onChange={e => actualizarCampo('nombres', e.target.value)}
                  className="rounded-xl border p-3"
                />
              </label>

              <label className="grid gap-1 text-sm">
                Apellido paterno
                <input
                  required
                  maxLength={100}
                  value={formulario.apellidoPaterno}
                  onChange={e => actualizarCampo('apellidoPaterno', e.target.value)}
                  className="rounded-xl border p-3"
                />
              </label>

              <label className="grid gap-1 text-sm">
                Apellido materno
                <input
                  maxLength={100}
                  value={formulario.apellidoMaterno}
                  onChange={e => actualizarCampo('apellidoMaterno', e.target.value)}
                  className="rounded-xl border p-3"
                />
              </label>

              <label className="grid gap-1 text-sm">
                Correo electrónico
                <input
                  type="email"
                  maxLength={150}
                  value={formulario.correo}
                  onChange={e => actualizarCampo('correo', e.target.value)}
                  className="rounded-xl border p-3"
                />
              </label>

              <label className="grid gap-1 text-sm">
                Teléfono
                <input
                  maxLength={30}
                  value={formulario.telefono}
                  onChange={e => actualizarCampo('telefono', e.target.value)}
                  className="rounded-xl border p-3"
                />
              </label>

              <label className="grid gap-1 text-sm">
                Rol
                <select
                  required
                  value={formulario.idRol}
                  onChange={e => actualizarCampo('idRol', e.target.value)}
                  className="rounded-xl border p-3"
                >
                  <option value="">Seleccionar rol</option>
                  {rolesActivos.map(rol => (
                    <option key={rol.idRol} value={rol.idRol}>
                      {rol.nombre}
                    </option>
                  ))}
                </select>
              </label>

              <div className="mt-3 flex justify-end gap-3 sm:col-span-2">
                <button
                  type="button"
                  disabled={guardando}
                  onClick={cerrarModal}
                  className="rounded-xl border px-5 py-3 text-sm"
                  style={{ borderColor: 'var(--ui-border)' }}
                >
                  Cancelar
                </button>
                <button type="submit" disabled={guardando} className="oegpp-primary disabled:opacity-50">
                  {guardando ? 'Guardando...' : editando ? 'Guardar cambios' : 'Registrar colaborador'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </section>
  )
}


