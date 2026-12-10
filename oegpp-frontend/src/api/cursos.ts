import { api } from './client'

export interface Curso {
  idCurso: number
  codigo: string
  nombre: string
  descripcion: string | null
  horasAcademicas: number
  modalidad: string
  estado: string
  fechaInicio: string | null
  fechaFin: string | null
}

export interface CursoRequest {
  codigo: string
  nombre: string
  descripcion: string
  horasAcademicas: number
  modalidad: string
  estado: string
  fechaInicio: string | null
  fechaFin: string | null
}

const RUTA = '/api/cursos'

export const cursosApi = {
  listar: () =>
    api<Curso[]>(RUTA),

  obtener: (id: number) =>
    api<Curso>(`${RUTA}/${id}`),

  crear: (datos: CursoRequest) =>
    api<Curso>(RUTA, {
      method: 'POST',
      cuerpo: datos,
    }),

  actualizar: (id: number, datos: CursoRequest) =>
    api<Curso>(`${RUTA}/${id}`, {
      method: 'PUT',
      cuerpo: datos,
    }),

  eliminar: (id: number) =>
    api<void>(`${RUTA}/${id}`, {
      method: 'DELETE',
    }),
}
