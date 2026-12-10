import { useState } from 'react'
import { NavLink, Outlet, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import Logo from './Logo'
import ThemeToggle from './ThemeToggle'

type Item = { to: string; nombre: string; icono: string; permiso?: string; fin?: boolean }
const MENU: Item[] = [
  { to: '/', nombre: 'Dashboard', icono: '▦', fin: true },
  { to: '/clientes', nombre: 'Clientes', icono: '♙', permiso: 'CLIENTES_VER' },
  { to: '/cursos', nombre: 'Cursos', icono: '▤', permiso: 'CURSOS_VER' },
  { to: '/matriculas', nombre: 'Matrículas', icono: '▣', permiso: 'MATRICULAS_VER' },
  { to: '/notas-academicas', nombre: 'Notas académicas', icono: '✓', permiso: 'MATRICULAS_VER' },
  { to: '/certificados', nombre: 'Certificados', icono: '♧', permiso: 'CERTIFICADOS_VER' },
  { to: '/diplomas', nombre: 'Diplomas', icono: '◈', permiso: 'DIPLOMAS_VER' },
  { to: '/historial', nombre: 'Historial académico', icono: '◷', permiso: 'CLIENTES_VER' },
  { to: '/registro-historico', nombre: 'Registro histórico', icono: '▥', permiso: 'CERTIFICADOS_EMITIR' },
  { to: '/reportes', nombre: 'Reportes y métricas', icono: '▥', permiso: 'REPORTES_VER' },
  { to: '/administracion/usuarios', nombre: 'Colaboradores', icono: '👥', permiso: 'USUARIOS_VER' },
]
export default function Layout() {
  const { sesion, logout, puede } = useAuth()
  const navegar = useNavigate()
  const location = useLocation()
  const [menuAbierto, setMenuAbierto] = useState(false)
  const [gruposAbiertos, setGruposAbiertos] = useState<string[]>(['Gestión académica'])
  const alternarGrupo = (grupo: string) => {
    setGruposAbiertos(actual =>
      actual.includes(grupo)
        ? actual.filter(g => g !== grupo)
        : [...actual, grupo]
    )
  }
  const [busqueda, setBusqueda] = useState('')
  const [notificaciones, setNotificaciones] = useState(false)
  const items = MENU.filter(i => !i.permiso || puede(i.permiso))
  const salir = () => { logout(); navegar('/login', { replace: true }) }
  return <div className="oegpp-shell">
    <aside className={`oegpp-sidebar ${menuAbierto ? 'is-open' : ''}`}>
      <div className="oegpp-brand"><Logo className="h-10 w-10"/><div><strong>OEGPP S.A.C.</strong><small>GESTIÓN ACADÉMICA</small></div></div>
      <nav className="oegpp-nav" aria-label="Navegación principal">
        {items.filter(i => i.to === '/').map(i => (
          <NavLink key={i.to} to={i.to} end className={({isActive}) => `oegpp-nav-link ${isActive ? 'is-active' : ''}`} onClick={() => setMenuAbierto(false)}>
            {i.nombre}
          </NavLink>
        ))}
        {[
          { nombre: 'Gestión académica', rutas: ['/clientes', '/cursos', '/matriculas', '/notas-academicas'] },
          { nombre: 'Certificaciones', rutas: ['/certificados', '/diplomas', '/registro-historico', '/historial'] },
          { nombre: 'Administración', rutas: ['/administracion/usuarios', '/reportes'] }
        ].map(grupo => {
          const disponibles = grupo.rutas.map(ruta => items.find(i => i.to === ruta)).filter((i): i is Item => Boolean(i))
          if (!disponibles.length) return null
          const abierto = gruposAbiertos.includes(grupo.nombre)
          const activo = disponibles.some(i => location.pathname === i.to || location.pathname.startsWith(i.to + '/'))
          return (
            <div key={grupo.nombre} className="oegpp-nav-group">
              <button
                type="button"
                className={`oegpp-nav-link oegpp-nav-group-button ${activo ? 'oegpp-nav-group-active' : ''}`}
                aria-expanded={abierto}
                onClick={() => alternarGrupo(grupo.nombre)}
                style={{width:'100%',display:'flex',alignItems:'center',justifyContent:'space-between',textAlign:'left',cursor:'pointer'}}
              >
                <span>{grupo.nombre}</span>
                <span aria-hidden="true">{abierto ? '⌄' : '›'}</span>
              </button>
              {abierto && (
                <div className="oegpp-nav-submenu" style={{paddingLeft: '14px'}}>
                  {disponibles.map(i => (
                    <NavLink
                      key={i.to}
                      to={i.to}
                      onClick={() => setMenuAbierto(false)}
                      className={({isActive}) => `oegpp-nav-link ${isActive ? 'is-active' : ''}`}
                    >
                      {i.nombre}
                    </NavLink>
                  ))}
                </div>
              )}
            </div>
          )
        })}
      </nav>
      <div className="oegpp-sidebar-bottom"><p className="oegpp-eyebrow">ACCESOS RÁPIDOS</p>{puede('MATRICULAS_VER') && <button onClick={() => navegar('/matriculas')}>＋ Nueva matrícula</button>}{puede('CLIENTES_VER') && <button onClick={() => navegar('/clientes')}>＋ Registrar participante</button>}<div className="oegpp-user"><div className="oegpp-avatar">{sesion?.usuario?.slice(0,2).toUpperCase() || 'OE'}</div><div><strong>{sesion?.usuario}</strong><small>{sesion?.rol}</small></div></div><button className="oegpp-signout" onClick={salir}>Cerrar sesión ↗</button></div>
    </aside>
    {menuAbierto && <button aria-label="Cerrar menú" className="oegpp-overlay" onClick={() => setMenuAbierto(false)}/>}
    <div className="oegpp-workspace"><header className="oegpp-topbar"><button className="oegpp-icon-button oegpp-menu-button" onClick={() => setMenuAbierto(true)} aria-label="Abrir menú">☰</button><div className="oegpp-search"><span>⌕</span><input aria-label="Buscar módulos" placeholder="Buscar módulos..." value={busqueda} onChange={e => setBusqueda(e.target.value)}/>{busqueda && <div className="oegpp-search-results">{items.filter(i => i.nombre.toLowerCase().includes(busqueda.toLowerCase())).map(i => <button key={i.to} onClick={() => { navegar(i.to); setBusqueda('') }}>{i.nombre}</button>)}{!items.some(i => i.nombre.toLowerCase().includes(busqueda.toLowerCase())) && <small>Sin módulos coincidentes</small>}</div>}</div><div className="oegpp-notification-wrap"><button className="oegpp-icon-button" aria-label="Notificaciones" aria-expanded={notificaciones} onClick={() => setNotificaciones(v => !v)}>♧</button>{notificaciones && <div className="oegpp-notifications"><strong>Notificaciones</strong><p>No hay notificaciones nuevas.</p></div>}</div><ThemeToggle/><span className="oegpp-top-avatar">{sesion?.usuario?.slice(0,1).toUpperCase()}</span></header><main className="oegpp-main"><div key={location.pathname} className="oegpp-pagina-animada"><Outlet/></div></main></div>
  </div>
}


