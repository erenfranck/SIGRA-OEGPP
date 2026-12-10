
import { api } from './client'

export interface Matricula {
  idMatricula: number
  codigoMatricula: string
  idCliente: number
  cliente: string
  idCurso: number
  curso: string
  fechaMatricula: string
  fechaInicio: string | null
  fechaFin: string | null
  estado: string
  notaFinal: number | null
  observaciones: string | null
}

export interface MatriculaRequest {
  idCliente: number
  idCurso: number
  fechaInicio: string | null
  fechaFin: string | null
  observaciones: string
}

export interface MatriculaUpdateRequest {
  fechaInicio: string | null
  fechaFin: string | null
  observaciones: string
}

export interface ModuloNota {
  idMatriculaModulo: number
  codigoModulo: string
  modulo: string
  orden: number
  estado: string
  nota: number | null
  fechaInicio: string | null
  fechaCulminacion: string | null
  observaciones: string | null
}

export interface MatriculaDetalle {
  matricula: Matricula
  modulos: ModuloNota[]
}

const RUTA = '/api/matriculas'

export const matriculasApi = {
  listar: (idCliente?: number) =>
    api<Matricula[]>(
      idCliente === undefined
        ? RUTA
        : `${RUTA}?idCliente=${idCliente}`
    ),

  obtener: (id: number) =>
    api<MatriculaDetalle>(`${RUTA}/${id}`),

  crear: (datos: MatriculaRequest) =>
    api<MatriculaDetalle>(RUTA, {
      method: 'POST',
      cuerpo: datos,
    }),

  actualizar: (id: number, datos: MatriculaUpdateRequest) =>
    api<MatriculaDetalle>(`${RUTA}/${id}`, {
      method: 'PUT',
      cuerpo: datos,
    }),

  anular: (id: number) =>
    api<void>(`${RUTA}/${id}`, {
      method: 'DELETE',
    }),
}
