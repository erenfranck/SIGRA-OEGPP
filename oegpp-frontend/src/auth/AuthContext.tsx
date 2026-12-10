import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { EVENTO_SESION_EXPIRADA, api, borrarSesion, guardarSesion, leerSesion } from '../api/client'
import type { Sesion } from '../api/client'

interface LoginRespuesta {
  token: string
  expiraEnSegundos: number
  usuario: string
  rol: string
  permisos: string[]
}

interface Contexto {
  sesion: Sesion | null
  login: (usuario: string, password: string) => Promise<void>
  logout: () => void
  puede: (permiso: string) => boolean
}

const AuthContext = createContext<Contexto | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [sesion, setSesion] = useState<Sesion | null>(() => leerSesion())

  const login = useCallback(async (usuario: string, password: string) => {
    const r = await api<LoginRespuesta>('/api/auth/login', {
      method: 'POST',
      cuerpo: { usuario, password },
    })
    const nueva: Sesion = {
      token: r.token,
      usuario: r.usuario,
      rol: r.rol,
      permisos: r.permisos,
      expiraEn: Date.now() + r.expiraEnSegundos * 1000,
    }
    guardarSesion(nueva)
    setSesion(nueva)
  }, [])

  const logout = useCallback(() => {
    borrarSesion()
    setSesion(null)
  }, [])

  useEffect(() => {
    const alExpirar = () => setSesion(null)
    window.addEventListener(EVENTO_SESION_EXPIRADA, alExpirar)
    return () => window.removeEventListener(EVENTO_SESION_EXPIRADA, alExpirar)
  }, [])

  const valor = useMemo<Contexto>(
    () => ({
      sesion,
      login,
      logout,
      puede: (permiso: string) => sesion?.permisos.includes(permiso) ?? false,
    }),
    [sesion, login, logout],
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth(): Contexto {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider')
  return ctx
}