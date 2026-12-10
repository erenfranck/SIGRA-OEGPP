import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from './AuthContext'

interface Props {
  permiso: string
}

export default function RutaConPermiso({ permiso }: Props) {
  const { puede } = useAuth()

  if (!puede(permiso)) {
    return <Navigate to="/" replace />
  }

  return <Outlet />
}
