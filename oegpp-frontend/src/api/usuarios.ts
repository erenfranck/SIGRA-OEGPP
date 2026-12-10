import { api } from './client'

export interface Usuario {
  idUsuario: number
  usuario: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string | null
  nombreCompleto: string
  correo: string | null
  telefono: string | null
  estado: string
  idRol: number
  rol: string
  fechaCreacion: string | null
}

export interface Rol {
  idRol: number
  nombre: string
  descripcion: string | null
  estado: string
}

export interface CrearUsuario {
  usuario: string
  password: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string
  correo: string
  telefono: string
  idRol: number
}

export type ActualizarUsuario = Omit<CrearUsuario, 'usuario' | 'password'>

export function listarUsuarios(buscar = '', estado = ''): Promise<Usuario[]> {
  const params = new URLSearchParams()
  if (buscar.trim()) params.set('buscar', buscar.trim())
  if (estado) params.set('estado', estado)
  const query = params.toString()
  return api<Usuario[]>(`/api/usuarios${query ? `?${query}` : ''}`)
}

export function listarRoles(): Promise<Rol[]> {
  return api<Rol[]>('/api/roles')
}

export function crearUsuario(datos: CrearUsuario): Promise<Usuario> {
  return api<Usuario>('/api/usuarios', {
    method: 'POST',
    cuerpo: datos,
  })
}

export function actualizarUsuario(id: number, datos: ActualizarUsuario): Promise<Usuario> {
  return api<Usuario>(`/api/usuarios/${id}`, {
    method: 'PUT',
    cuerpo: datos,
  })
}

export function cambiarEstadoUsuario(id: number, activar: boolean): Promise<Usuario> {
  return api<Usuario>(`/api/usuarios/${id}/${activar ? 'activar' : 'desactivar'}`, {
    method: 'PATCH',
  })
}

export function reiniciarPasswordUsuario(id: number, nuevaPassword: string): Promise<void> {
  return api<void>(`/api/usuarios/${id}/password`, {
    method: 'PATCH',
    cuerpo: { nuevaPassword },
  })
}
