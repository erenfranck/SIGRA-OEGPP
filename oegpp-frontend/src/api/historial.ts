
import { api } from './client'

export interface ClienteHistorial {
  idCliente: number
  tipoDocumento: string
  numeroDocumento: string
  nombres: string
  apellidoPaterno: string
  apellidoMaterno: string
  nombreCompleto: string
  correo: string | null
  telefono: string | null
  direccion: string | null
  estado: string
  fechaRegistro: string | null
}

export interface CertificadoHistorial {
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

export interface DiplomaHistorial {
  idDiploma: number
  idMatricula: number
  codigoMatricula: string
  cliente: string
  curso: string
  codigoDiploma: string
  codigoVerificacion: string
  fechaEmision: string | null
  fechaCulminacion: string | null
  horasAcademicas: number | null
  estado: string
  idLibro: number | null
  libro: string | null
  folio: number | null
  numeroRegistro: string | null
  observaciones: string | null
}

export interface ModuloHistorial {
  idModulo: number
  codigoModulo: string
  modulo: string
  orden: number
  estado: string
  nota: number | null
  fechaCulminacion: string | null
  certificado: CertificadoHistorial | null
}

export interface MatriculaHistorial {
  idMatricula: number
  codigoMatricula: string
  curso: string
  estado: string
  fechaMatricula: string
  fechaFin: string | null
  notaFinal: number | null
  modulos: ModuloHistorial[]
  diploma: DiplomaHistorial | null
}

export interface ResponsableHistorial {
  tipo: 'CLIENTE' | 'MATRICULA' | 'CERTIFICADO' | 'DIPLOMA'
  idRegistro: number
  usuario: string
  nombre: string
  fechaHora: string | null
}

export interface HistorialResponse {
  cliente: ClienteHistorial
  matriculas: MatriculaHistorial[]
  responsables?: ResponsableHistorial[]
}

export const historialApi = {
  porCliente(idCliente: number) {
    return api<HistorialResponse>(
      `/api/historial/cliente/${idCliente}`
    )
  },

  porDocumento(numero: string) {
    return api<HistorialResponse[]>(
      `/api/historial/documento/${encodeURIComponent(numero.trim())}`
    )
  },
}
