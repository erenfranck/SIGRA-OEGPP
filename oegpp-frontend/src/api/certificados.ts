
import { api } from './client'

export interface Certificado {
  idCertificado: number
  idMatricula: number
  codigoMatricula: string
  idModulo: number
  modulo: string
  cliente: string
  codigoCertificado: string
  codigoVerificacion: string
  fechaEmision: string | null
  estado: string
  idLibro: number | null
  libro: string | null
  folio: number | null
  numeroRegistro: string | null
  horasAcademicas: number | null
  observaciones: string | null
}

export interface EmisionCertificadoRequest {
  idLibro: number
  folio: number | null
  numeroRegistro: string | null
}

export interface AnulacionCertificadoRequest {
  motivo: string
}

export const certificadosApi = {
  listar(idMatricula?: number) {
    const ruta = idMatricula === undefined
      ? '/api/certificados'
      : `/api/certificados?idMatricula=${idMatricula}`

    return api<Certificado[]>(ruta)
  },

  obtener(idCertificado: number) {
    return api<Certificado>(
      `/api/certificados/${idCertificado}`
    )
  },

  emitir(
    idMatricula: number,
    idModulo: number,
    datos: EmisionCertificadoRequest
  ) {
    return api<Certificado>(
      `/api/matriculas/${idMatricula}/modulos/${idModulo}/certificado`,
      {
        method: 'POST',
        cuerpo: datos
      }
    )
  },

  anular(idCertificado: number, motivo: string) {
    return api<Certificado>(
      `/api/certificados/${idCertificado}/anular`,
      {
        method: 'PATCH',
        cuerpo: { motivo }
      }
    )
  }
}
