
import { api } from './client'

export interface ClienteHistoricoRequest {
  tipoDocumento: string | null
  numeroDocumento: string | null
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string | null
}

export interface CertificadoHistoricoRequest {
  idModulo: number
  idLibro: number
  folio: number | null
  numeroRegistro: string | null
  fechaEmision: string
  horasAcademicas: number | null
}

export interface DiplomaHistoricoRequest {
  idLibro: number
  folio: number | null
  numeroRegistro: string | null
  fechaEmision: string
  horasAcademicas: number | null
}

export interface HistoricoRequest {
  idCliente: number | null
  cliente: ClienteHistoricoRequest | null
  idCurso: number
  certificados: CertificadoHistoricoRequest[]
  diploma: DiplomaHistoricoRequest | null
}

export interface HistoricoResponse {
  [campo: string]: unknown
}

export const historicoApi = {
  registrar(datos: HistoricoRequest) {
    return api<HistoricoResponse>('/api/historico', {
      method: 'POST',
      cuerpo: datos,
    })
  },
}
