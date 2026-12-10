import Card from '../ui/Card'

function AccessBarChart({ data }) {
  const maxValue = Math.max(...data.map((item) => item.value))

  return (
    <Card className="p-5">
      <div className="mb-6">
        <h3 className="text-lg font-semibold text-white">Grafico de accesos</h3>
        <p className="text-sm text-slate-400">Comportamiento semanal de validaciones RFID</p>
      </div>
      <div className="flex h-72 items-end gap-3">
        {data.map((item) => (
          <div key={item.day} className="flex flex-1 flex-col items-center gap-3">
            <div className="text-xs text-slate-400">{item.value}</div>
            <div className="flex h-full w-full items-end rounded-3xl bg-white/5 p-2">
              <div
                className="w-full rounded-2xl bg-gradient-to-t from-accent-blue via-cyan-400 to-accent-green shadow-neon transition duration-300 hover:opacity-90"
                style={{ height: `${(item.value / maxValue) * 100}%` }}
              />
            </div>
            <div className="text-sm text-slate-300">{item.day}</div>
          </div>
        ))}
      </div>
    </Card>
  )
}

export default AccessBarChart
