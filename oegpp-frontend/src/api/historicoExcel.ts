import { ApiError, EVENTO_SESION_EXPIRADA, borrarSesion, leerSesion } from './client'

const BASE: string = import.meta.env.VITE_API_URL ?? ''

export type RegistroRevision = {
  hoja: string
  fila: number
  tipo: string
  codigo: string
  dni: string
  curso: string
  numeroRegistro: string
  estado: string
  observaciones: string[]
  clienteExiste: boolean
  cursoExiste: boolean
  libroExiste: boolean
  numeroLibro: number
  folio: number | null
  duplicado: boolean
  folioOcupado: boolean
}

export type RevisionExcel = {
  total: number
  aptos: number
  observados: number
  puedeImportar: boolean
  registros: RegistroRevision[]
}

export type ImportacionExcel = {
  mensaje: string
  totalImportados: number
  idsDiplomas: number[]
}

async function enviarExcel<T>(ruta: string, archivo: File): Promise<T> {
  const sesion = leerSesion()
  if (!sesion) throw new ApiError('Debes iniciar sesión nuevamente.', 401)

  const formulario = new FormData()
  formulario.append('archivo', archivo)

  let respuesta: Response
  try {
    respuesta = await fetch(`${BASE}/api/historico/excel/${ruta}`, {
      method: 'POST',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${sesion.token}`,
      },
      body: formulario,
    })
  } catch {
    throw new ApiError('No se pudo conectar con el servidor.', 0)
  }

  const texto = await respuesta.text()
  let datos: unknown = null
  if (texto) {
    try { datos = JSON.parse(texto) } catch { /* respuesta no JSON */ }
  }

  if (!respuesta.ok) {
    if (respuesta.status === 401) {
      borrarSesion()
      window.dispatchEvent(new Event(EVENTO_SESION_EXPIRADA))
    }
    const error = datos as { mensaje?: string; detail?: string } | null
    throw new ApiError(
      error?.mensaje ?? error?.detail ?? `Error al procesar el Excel (${respuesta.status}).`,
      respuesta.status,
    )
  }

  if (datos === null || typeof datos !== 'object' || Array.isArray(datos)) {
    throw new ApiError('El servidor devolvió una respuesta inesperada.', 500)
  }
  return datos as T
}

export const historicoExcelApi = {
  revision: (archivo: File) => enviarExcel<RevisionExcel>('revision', archivo),
  importar: (archivo: File) => enviarExcel<ImportacionExcel>('importar', archivo),
}
