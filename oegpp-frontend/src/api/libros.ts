
import { api } from './client'

export interface LibroResponse {
  idLibro: number
  nombre: string
  tipo: string
  numero: number
  estado: string
}

export const librosApi = {
  listar(tipo?: 'CURSO' | 'DIPLOMA') {
    const ruta = tipo
      ? `/api/libros?tipo=${tipo}`
      : '/api/libros'

    return api<LibroResponse[]>(ruta)
  },
}



