
import { api } from './client'

export interface ResumenReportes {
  clientes: number
  matriculas: number
  certificados: number
  diplomas: number
  modulosCulminados: number
}

export interface ReporteMensual {
  mes: number
  nombreMes: string
  total: number
}

export type TipoReporte =
  | 'matriculas'
  | 'certificados'
  | 'diplomas'
  | 'culminaciones'

// Obtener indicadores generales
export function obtenerResumenReportes(): Promise<ResumenReportes> {
  return api<ResumenReportes>('/api/reportes/resumen')
}

// Obtener años disponibles automáticamente
export function obtenerAniosReportes(): Promise<number[]> {
  return api<number[]>('/api/reportes/anios')
}

// Obtener estadísticas mensuales por año
export function obtenerReporteMensual(
  tipo: TipoReporte,
  anio: number
): Promise<ReporteMensual[]> {
  return api<ReporteMensual[]>(
    `/api/reportes/${tipo}?anio=${encodeURIComponent(anio)}`
  )
}

// Obtener todos los reportes mensuales del año
export async function obtenerReportesDelAnio(anio: number) {
  const [matriculas, certificados, diplomas, culminaciones] =
    await Promise.all([
      obtenerReporteMensual('matriculas', anio),
      obtenerReporteMensual('certificados', anio),
      obtenerReporteMensual('diplomas', anio),
      obtenerReporteMensual('culminaciones', anio),
    ])

  return {
    matriculas,
    certificados,
    diplomas,
    culminaciones,
  }
}

export type ReportesDelAnio = Awaited<
  ReturnType<typeof obtenerReportesDelAnio>
>
