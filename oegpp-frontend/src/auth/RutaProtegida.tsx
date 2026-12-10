import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'

// Si no hay sesión iniciada, manda al login y recuerda a dónde quería ir.
export default function RutaProtegida() {
  const { sesion } = useAuth()
  const ubicacion = useLocation()
  if (!sesion) {
    return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />
  }
  return <Outlet />
}