import { api } from './client'

export interface Modulo {
  idModulo: number
  idCurso: number
  codigo: string
  nombre: string
  descripcion: string | null
  orden: number
  horasAcademicas: number
  estado: string
}

export interface ModuloRequest {
  idCurso: number
  codigo: string
  nombre: string
  descripcion: string
  orden: number
  horasAcademicas: number
  estado: string
}

const RUTA = '/api/modulos'

export const modulosApi = {
  listar: (idCurso?: number) =>
    api<Modulo[]>(
      idCurso === undefined
        ? RUTA
        : `${RUTA}?idCurso=${idCurso}`
    ),

  obtener: (id: number) =>
    api<Modulo>(`${RUTA}/${id}`),

  crear: (datos: ModuloRequest) =>
    api<Modulo>(RUTA, {
      method: 'POST',
      cuerpo: datos,
    }),

  actualizar: (id: number, datos: ModuloRequest) =>
    api<Modulo>(`${RUTA}/${id}`, {
      method: 'PUT',
      cuerpo: datos,
    }),

  eliminar: (id: number) =>
    api<void>(`${RUTA}/${id}`, {
      method: 'DELETE',
    }),
}
