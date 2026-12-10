// Base de la API: vacia en desarrollo (usa el proxy de Vite). Para produccion: VITE_API_URL.
const BASE: string = import.meta.env.VITE_API_URL ?? ''
const CLAVE = 'oegpp_sesion'

export const EVENTO_SESION_EXPIRADA = 'oegpp:sesion-expirada'

export interface Sesion {
  token: string
  usuario: string
  rol: string
  permisos: string[]
  expiraEn: number
}

export function leerSesion(): Sesion | null {
  try {
    const crudo = localStorage.getItem(CLAVE)
    if (!crudo) return null
    const s = JSON.parse(crudo) as Sesion
    if (!s.token || Date.now() >= s.expiraEn) {
      localStorage.removeItem(CLAVE)
      return null
    }
    return s
  } catch {
    return null
  }
}

export function guardarSesion(s: Sesion): void {
  try {
    localStorage.setItem(CLAVE, JSON.stringify(s))
  } catch {
    // sin almacenamiento disponible: la sesion vive solo mientras la pagina este abierta
  }
}

export function borrarSesion(): void {
  try {
    localStorage.removeItem(CLAVE)
  } catch {
    // nada que borrar
  }
}

export class ApiError extends Error {
  status: number
  campos?: Record<string, string>

  constructor(mensaje: string, status: number, campos?: Record<string, string>) {
    super(mensaje)
    this.status = status
    this.campos = campos
  }
}

function mensajePorEstado(estado: number): string {
  switch (estado) {
    case 401:
      return 'Tu sesión expiró. Inicia sesión nuevamente.'
    case 403:
      return 'No tienes permiso para realizar esta acción.'
    case 404:
      return 'No se encontró lo solicitado.'
    default:
      return 'Ocurrió un error inesperado.'
  }
}

interface Opciones {
  method?: string
  cuerpo?: unknown
}

export async function api<T = void>(ruta: string, opciones: Opciones = {}): Promise<T> {
  const sesion = leerSesion()
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (opciones.cuerpo !== undefined) headers['Content-Type'] = 'application/json'
  if (sesion) headers.Authorization = `Bearer ${sesion.token}`

  let resp: Response
  try {
    resp = await fetch(BASE + ruta, {
      method: opciones.method ?? 'GET',
      headers,
      body: opciones.cuerpo !== undefined ? JSON.stringify(opciones.cuerpo) : undefined,
    })
  } catch {
    throw new ApiError('No se pudo conectar con el servidor. ¿Está encendido el backend?', 0)
  }

  const texto = await resp.text()
  let datos: unknown = null
  if (texto) {
    try {
      datos = JSON.parse(texto)
    } catch {
      datos = null
    }
  }

  if (!resp.ok) {
    const d = (datos ?? {}) as { mensaje?: string; campos?: Record<string, string> }
    if (resp.status === 401 && sesion && ruta !== '/api/auth/login') {
      borrarSesion()
      window.dispatchEvent(new Event(EVENTO_SESION_EXPIRADA))
    }
    throw new ApiError(d.mensaje ?? mensajePorEstado(resp.status), resp.status, d.campos)
  }
  return datos as T
}