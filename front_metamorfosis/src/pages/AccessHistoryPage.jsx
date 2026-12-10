import { useEffect, useMemo, useState } from 'react'
import { CalendarRange, Search } from 'lucide-react'
import DataTable from '../components/tables/DataTable'
import Badge from '../components/ui/Badge'
import Card from '../components/ui/Card'
import Input from '../components/ui/Input'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import { accessLogs as mockLogs } from '../data/mockData'
import asistenciaService from '../services/asistenciaService'

function AccessHistoryPage() {
  const [search, setSearch] = useState('')
  const [dateFilter, setDateFilter] = useState('')
  const [resultFilter, setResultFilter] = useState('Todos')
  const [logs, setLogs] = useState(mockLogs)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function loadLogs() {
      try {
        const data = await asistenciaService.listar()
        if (data && data.length > 0) {
          setLogs(data.map((a) => ({
            id: a.id,
            name: a.nombre,
            date: a.fecha,
            time: a.horaIngreso,
            result: a.resultado,
            rfid: a.rfid || '',
          })))
        }
      } catch (e) {
        console.log('API no disponible, usando datos mock')
      } finally {
        setLoading(false)
      }
    }
    loadLogs()
  }, [])

  const filteredLogs = useMemo(
    () =>
      logs.filter((log) => {
        const matchesSearch = [log.name, log.rfid, log.result]
          .join(' ')
          .toLowerCase()
          .includes(search.toLowerCase())

        const matchesDate = !dateFilter || log.date === dateFilter
        const matchesResult =
          resultFilter === 'Todos' || log.result === resultFilter

        return matchesSearch && matchesDate && matchesResult
      }),
    [search, dateFilter, resultFilter, logs],
  )

  const columns = [
    { key: 'name', label: 'Nombre' },
    { key: 'time', label: 'Hora' },
    { key: 'date', label: 'Fecha' },
    {
      key: 'result',
      label: 'Resultado',
      render: (row) => (
        <Badge tone={row.result === 'Permitido' ? 'success' : 'danger'}>
          {row.result}
        </Badge>
      ),
    },
    { key: 'rfid', label: 'RFID utilizado' },
  ]

  if (loading) {
    return <LoadingSpinner label="Cargando historial..." />
  }

  return (
    <div className="space-y-6">
      <Card className="p-6">
        <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
          Logs del sistema
        </p>
        <h1 className="mt-2 text-3xl font-semibold text-white">
          Historial de accesos
        </h1>
        <p className="mt-2 max-w-2xl text-slate-400">
          Revisa todas las validaciones realizadas por el sistema de control.
        </p>

        <div className="mt-6 grid gap-4 xl:grid-cols-[1fr_auto_auto]">
          <div className="relative">
            <Search className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
            <Input
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Buscar por socio o RFID"
              className="pl-11"
            />
          </div>

          <div className="relative">
            <CalendarRange className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
            <Input
              type="date"
              value={dateFilter}
              onChange={(event) => setDateFilter(event.target.value)}
              className="pl-11"
            />
          </div>

          <select
            value={resultFilter}
            onChange={(event) => setResultFilter(event.target.value)}
            className="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-white outline-none transition focus:border-cyan-400/40"
          >
            <option className="bg-slate-900">Todos</option>
            <option className="bg-slate-900">Permitido</option>
            <option className="bg-slate-900">Denegado</option>
          </select>
        </div>
      </Card>

      <Card className="p-5">
        <DataTable columns={columns} data={filteredLogs} />
      </Card>
    </div>
  )
}

export default AccessHistoryPage
