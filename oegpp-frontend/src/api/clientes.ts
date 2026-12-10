import { api } from './client'

export interface Cliente {
  idCliente: number
  tipoDocumento: string
  numeroDocumento: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string | null
  nombreCompleto: string
  correo: string | null
  telefono: string | null
  direccion: string | null
  estado: string
  fechaRegistro: string | null
}

export interface ClienteRequest {
  tipoDocumento: string
  numeroDocumento: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string
  correo: string
  telefono: string
  direccion: string
}

const RUTA = '/api/clientes'

export const clientesApi = {
  listar: (buscar = '', estado = '') => {
    const params = new URLSearchParams()
    if (buscar.trim()) params.set('buscar', buscar.trim())
    if (estado) params.set('estado', estado)

    const query = params.toString()
    return api<Cliente[]>(`${RUTA}${query ? `?${query}` : ''}`)
  },

  obtener: (id: number) =>
    api<Cliente>(`${RUTA}/${id}`),

  porDocumento: (numero: string) =>
    api<Cliente[]>(`${RUTA}/documento/${encodeURIComponent(numero)}`),

  crear: (datos: ClienteRequest) =>
    api<Cliente>(RUTA, { method: 'POST', cuerpo: datos }),

  actualizar: (id: number, datos: ClienteRequest) =>
    api<Cliente>(`${RUTA}/${id}`, { method: 'PUT', cuerpo: datos }),

  activar: (id: number) =>
    api<Cliente>(`${RUTA}/${id}/activar`, { method: 'PATCH' }),

  desactivar: (id: number) =>
    api<Cliente>(`${RUTA}/${id}/desactivar`, { method: 'PATCH' }),
}
