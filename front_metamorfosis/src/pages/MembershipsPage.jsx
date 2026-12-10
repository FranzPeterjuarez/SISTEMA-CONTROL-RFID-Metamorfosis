import { useEffect, useState } from 'react'
import { AlertTriangle, CalendarClock, RefreshCw } from 'lucide-react'
import Badge from '../components/ui/Badge'
import Card from '../components/ui/Card'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import { members as mockMembers, membershipPlans as mockPlans } from '../data/mockData'
import membresiaService from '../services/membresiaService'
import socioService from '../services/socioService'

function MembershipsPage() {
  const [plans, setPlans] = useState(mockPlans)
  const [members, setMembers] = useState(mockMembers)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function loadData() {
      try {
        const [plansData, membersData] = await Promise.all([
          membresiaService.listar(),
          socioService.listar(),
        ])
        if (plansData && plansData.length > 0) {
          setPlans(plansData.map((p) => ({
            id: p.id,
            name: p.nombre,
            price: p.precioFormateado || '$' + (p.precio || 0),
            duration: p.duracionFormateada || p.duracionDias + ' dias',
            status: p.estado || 'Activo',
            renewals: p.renovaciones || 0,
            description: p.descripcion || '',
          })))
        }
        if (membersData && membersData.length > 0) {
          setMembers(membersData.map((s) => ({
            id: s.id,
            name: s.nombre,
            membership: s.membresia || '',
            expiresAt: s.fechaFinMembresia || '',
            status: s.estado === 'Vencido' ? 'Vencido' : s.estado === 'Suspendido' ? 'Suspendido' : 'Activo',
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

  const expiringMembers = members.filter((member) => member.status !== 'Activo')

  if (loading) {
    return <LoadingSpinner label="Cargando membresias..." />
  }

  return (
    <div className="space-y-6">
      <Card className="p-6">
        <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
          Panel comercial
        </p>
        <h1 className="mt-2 text-3xl font-semibold text-white">Membresias</h1>
        <p className="mt-2 max-w-2xl text-slate-400">
          Visualiza planes, estados de renovacion y alertas de vencimiento.
        </p>
      </Card>

      <section className="grid gap-4 xl:grid-cols-4">
        {plans.map((plan) => (
          <Card key={plan.id} className="p-5">
            <div className="flex items-start justify-between gap-3">
              <div>
                <p className="text-sm text-slate-400">Plan</p>
                <h2 className="mt-2 text-xl font-semibold text-white">
                  {plan.name}
                </h2>
              </div>
              <Badge tone={plan.status === 'Activo' ? 'success' : 'warning'}>
                {plan.status}
              </Badge>
            </div>

            <div className="mt-5 rounded-3xl border border-white/10 bg-gradient-to-br from-accent-blue/10 to-accent-green/10 p-4">
              <p className="text-4xl font-semibold text-white">{plan.price}</p>
              <p className="mt-1 text-sm text-slate-400">{plan.duration}</p>
            </div>

            <p className="mt-5 text-sm text-slate-300">{plan.description}</p>

            <div className="mt-5 flex items-center justify-between text-sm text-slate-400">
              <span>Renovaciones</span>
              <span className="font-semibold text-white">{plan.renewals}</span>
            </div>
          </Card>
        ))}
      </section>

      <section className="grid gap-6 xl:grid-cols-[0.9fr_1.1fr]">
        <Card className="p-5">
          <div className="flex items-center gap-3">
            <div className="rounded-2xl bg-amber-500/10 p-3 text-amber-300">
              <AlertTriangle className="h-5 w-5" />
            </div>
            <div>
              <h3 className="text-lg font-semibold text-white">
                Alertas visuales
              </h3>
              <p className="text-sm text-slate-400">
                Socios con renovacion requerida o acceso restringido.
              </p>
            </div>
          </div>

          <div className="mt-5 space-y-3">
            {expiringMembers.map((member) => (
              <div
                key={member.id}
                className="rounded-2xl border border-white/10 bg-white/5 p-4"
              >
                <div className="flex items-center justify-between gap-3">
                  <div>
                    <p className="font-medium text-white">{member.name}</p>
                    <p className="text-sm text-slate-400">
                      {member.membership} · {member.expiresAt}
                    </p>
                  </div>
                  <Badge
                    tone={member.status === 'Vencido' ? 'warning' : 'danger'}
                  >
                    {member.status}
                  </Badge>
                </div>
              </div>
            ))}
          </div>
        </Card>

        <Card className="p-5">
          <div className="grid gap-4 md:grid-cols-2">
            <div className="rounded-3xl border border-white/10 bg-white/5 p-5">
              <CalendarClock className="h-6 w-6 text-cyan-300" />
              <p className="mt-4 text-sm text-slate-400">Proximo corte</p>
              <h3 className="mt-2 text-2xl font-semibold text-white">
                18 de mayo
              </h3>
              <p className="mt-2 text-sm text-slate-300">
                14 membresias requieren seguimiento dentro de 7 dias.
              </p>
            </div>

            <div className="rounded-3xl border border-white/10 bg-white/5 p-5">
              <RefreshCw className="h-6 w-6 text-emerald-300" />
              <p className="mt-4 text-sm text-slate-400">Tasa de renovacion</p>
              <h3 className="mt-2 text-2xl font-semibold text-white">83%</h3>
              <p className="mt-2 text-sm text-slate-300">
                Rendimiento estable del ciclo mensual en la base local.
              </p>
            </div>
          </div>
        </Card>
      </section>
    </div>
  )
}

export default MembershipsPage
