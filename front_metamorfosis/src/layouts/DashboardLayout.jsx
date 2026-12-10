import { useMemo, useState } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import {
  Activity,
  BadgeCheck,
  CreditCard,
  History,
  LayoutDashboard,
  LogOut,
  Menu,
  Nfc,
  Settings,
  Users,
  X,
} from 'lucide-react'
import BrandLogo from '../components/BrandLogo'
import Button from '../components/ui/Button'

function DashboardLayout({ onLogout }) {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const location = useLocation()

  const navigation = useMemo(
    () => [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/rfid', label: 'Control RFID', icon: BadgeCheck },
      { to: '/tarjetas', label: 'Tarjetas RFID', icon: Nfc },
      { to: '/socios', label: 'Socios', icon: Users },
      { to: '/historial', label: 'Historial', icon: History },
      { to: '/membresias', label: 'Membresias', icon: CreditCard },
      { to: '/configuracion', label: 'Configuracion', icon: Settings },
    ],
    [],
  )

  return (
    <div className="min-h-screen bg-surface-950 text-white">
      <div className="flex min-h-screen">
        <aside
          className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col border-r border-white/10 bg-surface-900/95 p-5 backdrop-blur-xl transition duration-300 lg:static lg:translate-x-0 ${
            sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
          }`}
        >
          <div className="flex items-center justify-between">
            <BrandLogo />
            <button
              className="rounded-2xl border border-white/10 p-2 text-slate-300 lg:hidden"
              onClick={() => setSidebarOpen(false)}
            >
              <X className="h-5 w-5" />
            </button>
          </div>

          <div className="mt-8 rounded-3xl border border-cyan-400/15 bg-gradient-to-br from-accent-blue/15 to-accent-green/10 p-4">
            <p className="text-xs uppercase tracking-[0.3em] text-cyan-200/70">
              Centro de control
            </p>
            <h2 className="mt-2 text-lg font-semibold">Acceso inteligente</h2>
            <p className="mt-2 text-sm text-slate-300">
              Monitorea ingresos, valida membresias y opera el lector RFID.
            </p>
          </div>

          <nav className="mt-8 space-y-2">
            {navigation.map((item) => {
              const Icon = item.icon

              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={() => setSidebarOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-2xl px-4 py-3 text-sm font-medium transition ${
                      isActive
                        ? 'bg-gradient-to-r from-accent-blue/20 to-cyan-400/10 text-white shadow-glow'
                        : 'text-slate-400 hover:bg-white/5 hover:text-white'
                    }`
                  }
                >
                  <Icon className="h-5 w-5" />
                  <span>{item.label}</span>
                </NavLink>
              )
            })}
          </nav>

          <div className="mt-auto pt-8">
            <Button
              variant="secondary"
              className="w-full justify-center"
              onClick={onLogout}
            >
              <LogOut className="h-4 w-4" />
              Cerrar sesion
            </Button>
          </div>
        </aside>

        <div className="flex min-h-screen flex-1 flex-col">
          <header className="sticky top-0 z-30 border-b border-white/10 bg-surface-950/85 px-4 py-4 backdrop-blur-xl sm:px-6">
            <div className="flex items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <button
                  className="rounded-2xl border border-white/10 p-2 text-slate-200 lg:hidden"
                  onClick={() => setSidebarOpen(true)}
                >
                  <Menu className="h-5 w-5" />
                </button>
                <div>
                  <p className="text-xs uppercase tracking-[0.35em] text-cyan-300/70">
                    Operacion activa
                  </p>
                  <h2 className="text-lg font-semibold capitalize">
                    {location.pathname.replace('/', '') || 'dashboard'}
                  </h2>
                </div>
              </div>

              <div className="hidden items-center gap-3 rounded-2xl border border-white/10 bg-white/5 px-4 py-3 sm:flex">
                <Activity className="h-4 w-4 text-emerald-300" />
                <span className="text-sm text-slate-300">
                  Lector principal conectado
                </span>
              </div>
            </div>
          </header>

          {sidebarOpen && (
            <button
              className="fixed inset-0 z-30 bg-slate-950/60 backdrop-blur-sm lg:hidden"
              onClick={() => setSidebarOpen(false)}
            />
          )}

          <main className="relative z-10 flex-1 p-4 sm:p-6 xl:p-8">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  )
}

export default DashboardLayout
