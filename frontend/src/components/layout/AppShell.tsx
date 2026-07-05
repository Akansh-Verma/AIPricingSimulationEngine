import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { Activity, BarChart3, FileText, ShieldCheck, Upload, LogOut, Search, LayoutGrid, FolderUp, ListTree } from 'lucide-react'
import { Button } from '../ui/button'
import { cn } from '../../lib/utils'
import { useMemo } from 'react'

const navigation = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutGrid },
  { to: '/files', label: 'File Library', icon: FileText },
  { to: '/upload', label: 'Upload', icon: FolderUp },
  { to: '/compare', label: 'Comparison', icon: BarChart3 },
  { to: '/details', label: 'Details', icon: ListTree },
  { to: '/audit', label: 'Audit Log', icon: ShieldCheck },
  { to: '/health', label: 'API Health', icon: Activity },
]

export function AppShell() {
  const navigate = useNavigate()
  const role = useMemo(() => localStorage.getItem('role') || 'ANALYST', [])

  function logout() {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('role')
    navigate('/login')
  }

  return (
    <div className="min-h-screen bg-[radial-gradient(circle_at_top_left,_rgba(59,130,246,0.16),_transparent_28%),linear-gradient(135deg,_#f8fafc_0%,_#eef2ff_100%)] text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <div className="mx-auto flex max-w-7xl flex-col gap-6 px-4 py-4 lg:flex-row lg:px-6">
        <aside className="w-full rounded-3xl border border-slate-200/70 bg-white/80 p-4 shadow-sm backdrop-blur dark:border-slate-800 dark:bg-slate-950/70 lg:w-72">
          <div className="mb-6 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-900">
              <Upload size={18} />
            </div>
            <div>
              <p className="text-[11px] uppercase tracking-[0.32em] text-slate-500">Pricing Platform</p>
              <h2 className="text-lg font-semibold">AIPricing</h2>
            </div>
          </div>

          <nav className="space-y-1">
            {navigation.map((item) => {
              const Icon = item.icon
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) =>
                    cn(
                      'flex items-center gap-3 rounded-2xl px-3 py-2.5 text-sm font-medium transition',
                      isActive ? 'bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-950' : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800',
                    )
                  }
                >
                  <Icon size={16} />
                  {item.label}
                </NavLink>
              )
            })}
          </nav>

          <div className="mt-6 rounded-2xl border border-emerald-200/70 bg-emerald-50 p-3 text-sm text-emerald-700 dark:border-emerald-900/60 dark:bg-emerald-950/40 dark:text-emerald-300">
            <div className="flex items-center gap-2">
              <ShieldCheck size={16} />
              <span className="font-semibold">Role: {role}</span>
            </div>
            <p className="mt-1 text-xs opacity-80">Secure workspace for pricing analysts and admins.</p>
          </div>

          <Button variant="outline" className="mt-6 w-full justify-start gap-2" onClick={logout}>
            <LogOut size={16} />
            Logout
          </Button>
        </aside>

        <main className="flex-1 space-y-6">
          <header className="flex flex-wrap items-center justify-between rounded-3xl border border-slate-200/70 bg-white/80 px-4 py-3 shadow-sm backdrop-blur dark:border-slate-800 dark:bg-slate-950/70">
            <div>
              <p className="text-sm font-medium text-slate-500">Enterprise pricing workspace</p>
              <h1 className="text-xl font-semibold tracking-tight">AI Pricing Simulation Engine</h1>
            </div>
            <div className="flex items-center gap-2 rounded-2xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
              <Search size={16} />
              <span className="text-slate-500">Live market pricing review</span>
            </div>
          </header>

          <Outlet />
        </main>
      </div>
    </div>
  )
}
