import { useEffect, useState } from 'react'
import {
  Activity,
  AlertTriangle,
  CheckCircle2,
  ScanLine,
  Users,
} from 'lucide-react'
import AccessBarChart from '../components/charts/AccessBarChart'
import RecentAccessList from '../components/dashboard/RecentAccessList'
import StatCard from '../components/dashboard/StatCard'
import Badge from '../components/ui/Badge'
import Card from '../components/ui/Card'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import { dashboardStats as mockStats, accessTrend as mockTrend, accessLogs as mockLogs } from '../data/mockData'
import dashboardService from '../services/dashboardService'

function DashboardPage() {
  const [stats, setStats] = useState(mockStats)
  const [trend, setTrend] = useState(mockTrend)
  const [recent, setRecent] = useState(mockLogs.slice(0, 5))
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function loadData() {
      try {
        const [statsData, trendData, recentData] = await Promise.all([
          dashboardService.stats(),
          dashboardService.accessTrend(),
          dashboardService.recentAccess(),
        ])
        if (statsData) setStats(statsData)
        if (trendData) {
          setTrend(trendData.map((item) => ({
            day: item.day,
            value: item.value,
          })))
        }
        if (recentData) {
          setRecent(recentData.map((item) => ({
            id: item.id,
            name: item.nombre,
            date: item.fecha,
            time: item.horaIngreso,
            result: item.resultado,
            rfid: item.rfid || '',
          })))
        }
      } catch (e) {
        console.log('API no disponible, usando datos mock')
      } finally {
        setLoading(false)
      }
    }
    loadData()
  }, [])

  if (loading) {
    return <LoadingSpinner label="Cargando dashboard..." />
  }

  const icons = [Users, ScanLine, AlertTriangle, Activity]

  return (
    <div className="space-y-6">
      <section className="grid gap-4 xl:grid-cols-[1.4fr_0.8fr]">
        <Card className="overflow-hidden p-6">
          <div className="relative overflow-hidden rounded-[2rem] border border-cyan-400/10 bg-gradient-to-br from-accent-blue/20 via-surface-900/60 to-accent-green/10 p-6">
            <div className="absolute right-0 top-0 h-44 w-44 rounded-full bg-cyan-400/10 blur-3xl" />
            <Badge tone="info">Centro operativo</Badge>
            <h1 className="mt-4 max-w-2xl text-3xl font-semibold text-white sm:text-4xl">
              Panel principal de control de acceso para Metamorfosis Control
            </h1>
            <p className="mt-3 max-w-2xl text-slate-300">
              Supervisa el flujo de ingresos, el estado de las membresias y la
              disponibilidad del lector RFID desde un entorno premium.
            </p>
            <div className="mt-6 flex flex-wrap gap-3 text-sm text-slate-200">
              <span className="rounded-full border border-white/10 bg-white/5 px-4 py-2">
                Latencia promedio 0.8s
              </span>
              <span className="rounded-full border border-white/10 bg-white/5 px-4 py-2">
                Lectores online 2/2
              </span>
              <span className="rounded-full border border-white/10 bg-white/5 px-4 py-2">
                Alertas pendientes 5
              </span>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-slate-400">Estado del lector RFID</p>
              <h3 className="mt-2 text-2xl font-semibold text-white">
                Operacion estable
              </h3>
            </div>
            <CheckCircle2 className="h-10 w-10 text-emerald-300" />
          </div>

          <div className="mt-6 space-y-4">
            {[
              ['Puerto principal', 'COM-AX7', 'success'],
              ['Sincronizacion', 'Activa', 'info'],
              ['Ultimo chequeo', 'Hace 1 min', 'neutral'],
            ].map(([label, value, tone]) => (
              <div
                key={label}
                className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-4 py-3"
              >
                <span className="text-sm text-slate-400">{label}</span>
                <Badge tone={tone}>{value}</Badge>
              </div>
            ))}
          </div>
        </Card>
      </section>

      <section className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        {stats.map((item, index) => {
          const Icon = icons[index]
          return <StatCard key={item.label} item={item} icon={Icon} />
        })}
      </section>

      <section className="grid gap-6 xl:grid-cols-[1.2fr_0.8fr]">
        <AccessBarChart data={trend} />
        <RecentAccessList entries={recent} />
      </section>
    </div>
  )
}

export default DashboardPage
