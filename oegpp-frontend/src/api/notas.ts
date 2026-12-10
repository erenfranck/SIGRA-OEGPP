
import { api } from './client'

export interface ModuloNota {
  idMatriculaModulo: number
  idModulo: number
  codigoModulo: string
  modulo: string
  orden: number
  estado: string
  nota: number | null
  fechaInicio: string | null
  fechaCulminacion: string | null
  observaciones: string | null
}

export interface MatriculaNota {
  idMatricula: number
  codigoMatricula: string
  idCliente: number
  cliente: string
  idCurso: number
  curso: string
  fechaMatricula: string | null
  fechaInicio: string | null
  fechaFin: string | null
  estado: string
  notaFinal: number | null
  observaciones: string | null
}

export interface MatriculaDetalleNota {
  matricula: MatriculaNota
  modulos: ModuloNota[]
}

export interface NotaRequest {
  nota: number
  observaciones: string | null
}

export const notasApi = {
  listarMatriculas(idCliente?: number) {
    const ruta = idCliente === undefined
      ? '/api/matriculas'
      : `/api/matriculas?idCliente=${idCliente}`

    return api<MatriculaNota[]>(ruta)
  },

  obtenerMatricula(idMatricula: number) {
    return api<MatriculaDetalleNota>(
      `/api/matriculas/${idMatricula}`
    )
  },

  registrarNota(
    idMatricula: number,
    idModulo: number,
    datos: NotaRequest
  ) {
    return api<MatriculaDetalleNota>(
      `/api/matriculas/${idMatricula}/modulos/${idModulo}/nota`,
      {
        method: 'PUT',
        cuerpo: datos,
      }
    )
  },
}
