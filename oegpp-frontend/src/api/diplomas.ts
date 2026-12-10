
import { api } from './client'

export interface Diploma {
  idDiploma: number
  idMatricula: number
  codigoMatricula: string
  cliente: string
  curso: string
  codigoDiploma: string
  codigoVerificacion: string
  fechaEmision: string | null
  estado: string
  idLibro: number | null
  libro: string | null
  folio: number | null
  numeroRegistro: string | null
  observaciones: string | null
}

export interface EmisionDiplomaRequest {
  idLibro: number
  folio: number | null
  numeroRegistro: string | null
}

export const diplomasApi = {
  listar(idMatricula?: number) {
    const ruta = idMatricula === undefined
      ? '/api/diplomas'
      : `/api/diplomas?idMatricula=${idMatricula}`

    return api<Diploma[]>(ruta)
  },

  obtener(idDiploma: number) {
    return api<Diploma>(`/api/diplomas/${idDiploma}`)
  },

  emitir(idMatricula: number, datos: EmisionDiplomaRequest) {
    return api<Diploma>(
      `/api/matriculas/${idMatricula}/diploma`,
      {
        method: 'POST',
        cuerpo: datos
      }
    )
  },

  anular(idDiploma: number, motivo: string) {
    return api<Diploma>(
      `/api/diplomas/${idDiploma}/anular`,
      {
        method: 'PATCH',
        cuerpo: { motivo }
      }
    )
  }
}
