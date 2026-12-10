import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import RutaProtegida from './auth/RutaProtegida'
import Layout from './components/Layout'
import Inicio from './pages/Inicio'
import Login from './pages/Login'
import NoEncontrada from './pages/NoEncontrada'
import Clientes from './pages/Clientes'
import Cursos from './pages/Cursos'
import Matriculas from './pages/Matriculas'
import Historial from './pages/Historial'
import RegistroHistorico from './pages/RegistroHistorico'
import NotasAcademicas from './pages/NotasAcademicas'
import Certificados from './pages/Certificados'
import Diplomas from './pages/Diplomas'
import Reportes from './pages/Reportes'
import RutaConPermiso from './auth/RutaConPermiso'
import Usuarios from './pages/Usuarios'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route element={<RutaProtegida />}>
            <Route element={<Layout />}>
              <Route index element={<Inicio />} />
              <Route path="clientes" element={<Clientes />} />
              <Route path="cursos" element={<Cursos />} />
              <Route path="matriculas" element={<Matriculas />} />
              <Route path="notas-academicas" element={<NotasAcademicas />} />
              <Route path="certificados" element={<Certificados />} />
              <Route path="diplomas" element={<Diplomas />} />
              <Route path="historial" element={<Historial />} />
              <Route path="registro-historico" element={<RegistroHistorico />} />
              <Route path="reportes" element={<Reportes />} />

              <Route element={<RutaConPermiso permiso="USUARIOS_VER" />}>
                <Route 
                  path="administracion/usuarios" 
                  element={<Usuarios />} 
                />
              </Route>

            </Route>
          </Route>
          <Route path="*" element={<NoEncontrada />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}