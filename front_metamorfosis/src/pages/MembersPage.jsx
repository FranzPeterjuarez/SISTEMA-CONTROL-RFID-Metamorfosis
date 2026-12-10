import { useEffect, useMemo, useState } from 'react'
import { Eye, Filter, Search, SquarePen, UserRoundCheck } from 'lucide-react'
import DataTable from '../components/tables/DataTable'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import Input from '../components/ui/Input'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import { members as mockMembers } from '../data/mockData'
import socioService from '../services/socioService'

function MembersPage() {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('Todos')
  const [members, setMembers] = useState(mockMembers)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function loadMembers() {
      try {
        const data = await socioService.listar()
        if (data && data.length > 0) {
          setMembers(data.map((s) => ({
            id: s.id,
            name: s.nombre,
            rfid: s.rfid || '',
            status: s.estado === 'Vencido' ? 'Vencido' : s.estado === 'Suspendido' ? 'Suspendido' : 'Activo',
            membership: s.membresia || '',
            expiresAt: s.fechaFinMembresia || '',
            avatar: s.avatar || s.nombre.substring(0, 2).toUpperCase(),
            visits: s.visitas || 0,
            lastAccessAt: s.ultimoAcceso || '',
          })))
        }
      } catch (e) {
        console.log('API no disponible, usando datos mock')
      } finally {
        setLoading(false)
      }
    }
    loadMembers()
  }, [])

  const filteredMembers = useMemo(
    () =>
      members.filter((member) => {
        const matchesSearch = [member.name, member.rfid, member.membership]
          .join(' ')
          .toLowerCase()
          .includes(search.toLowerCase())

        const matchesStatus =
          statusFilter === 'Todos' || member.status === statusFilter

        return matchesSearch && matchesStatus
      }),
    [search, statusFilter, members],
  )

  const columns = [
    {
      key: 'name',
      label: 'Socio',
      render: (row) => (
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-accent-blue/20 to-accent-green/20 text-sm font-semibold text-white">
            {row.avatar}
          </div>
          <div>
            <p className="font-medium text-white">{row.name}</p>
            <p className="text-xs text-slate-400">{row.lastAccessAt}</p>
          </div>
        </div>
      ),
    },
    { key: 'rfid', label: 'Codigo RFID' },
    {
      key: 'status',
      label: 'Estado',
      render: (row) => (
        <Badge
          tone={
            row.status === 'Activo'
              ? 'success'
              : row.status === 'Vencido'
                ? 'warning'
                : 'danger'
          }
        >
          {row.status}
        </Badge>
      ),
    },
    { key: 'membership', label: 'Membresia' },
    { key: 'expiresAt', label: 'Vencimiento' },
    {
      key: 'actions',
      label: 'Acciones',
      render: () => (
        <div className="flex gap-2">
          <button className="rounded-xl border border-white/10 bg-white/5 p-2 text-slate-300 transition hover:text-white">
            <Eye className="h-4 w-4" />
          </button>
          <button className="rounded-xl border border-white/10 bg-white/5 p-2 text-slate-300 transition hover:text-cyan-200">
            <SquarePen className="h-4 w-4" />
          </button>
        </div>
      ),
    },
  ]

  if (loading) {
    return <LoadingSpinner label="Cargando socios..." />
  }

  return (
    <div className="space-y-6">
      <Card className="p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
              Gestion operativa
            </p>
            <h1 className="mt-2 text-3xl font-semibold text-white">
              Gestion de socios
            </h1>
          </div>
          <Button variant="secondary">
            <UserRoundCheck className="h-4 w-4" />
            Vista general
          </Button>
        </div>

        <div className="mt-6 grid gap-4 lg:grid-cols-[1fr_auto_auto]">
          <div className="relative">
            <Search className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
            <Input
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Buscar por nombre, RFID o plan"
              className="pl-11"
            />
          </div>

          <div className="relative">
            <Filter className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
            <select
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-2xl border border-white/10 bg-white/5 py-3 pl-11 pr-10 text-sm text-white outline-none transition focus:border-cyan-400/40"
            >
              <option className="bg-slate-900">Todos</option>
              <option className="bg-slate-900">Activo</option>
              <option className="bg-slate-900">Vencido</option>
              <option className="bg-slate-900">Suspendido</option>
            </select>
          </div>

          <div className="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-slate-300">
            {filteredMembers.length} socios visibles
          </div>
        </div>
      </Card>

      <Card className="p-5">
        <DataTable columns={columns} data={filteredMembers} />
      </Card>
    </div>
  )
}

export default MembersPage
