import Badge from '../ui/Badge'
import Card from '../ui/Card'

function RecentAccessList({ entries }) {
  return (
    <Card className="p-5">
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h3 className="text-lg font-semibold text-white">Accesos recientes</h3>
          <p className="text-sm text-slate-400">Actividad mas reciente del lector RFID</p>
        </div>
        <Badge tone="info">En vivo</Badge>
      </div>
      <div className="space-y-3">
        {entries.map((entry) => (
          <div key={`${entry.id}-${entry.time}`} className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-4 py-3">
            <div>
              <p className="font-medium text-white">{entry.name}</p>
              <p className="text-sm text-slate-400">{entry.rfid}</p>
            </div>
            <div className="text-right">
              <p className="text-sm text-slate-300">{entry.date} · {entry.time}</p>
              <Badge tone={entry.result === 'Permitido' ? 'success' : 'danger'}>{entry.result}</Badge>
            </div>
          </div>
        ))}
      </div>
    </Card>
  )
}

export default RecentAccessList
