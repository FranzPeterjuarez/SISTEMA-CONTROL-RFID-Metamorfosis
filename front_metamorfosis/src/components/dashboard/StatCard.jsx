import Card from '../ui/Card'

const toneMap = {
  blue: 'from-blue-500/20 to-cyan-500/10 text-cyan-200',
  green: 'from-emerald-500/20 to-lime-500/10 text-emerald-200',
  rose: 'from-rose-500/20 to-orange-500/10 text-rose-200',
  cyan: 'from-cyan-500/20 to-blue-500/10 text-cyan-200',
}

function StatCard({ item, icon: Icon }) {
  return (
    <Card className="animate-slideUp overflow-hidden p-5">
      <div className={`rounded-2xl bg-gradient-to-br p-[1px] ${toneMap[item.tone] || toneMap.blue}`}>
        <div className="rounded-[15px] bg-slate-950/80 p-4">
          <div className="mb-4 flex items-start justify-between gap-4">
            <div>
              <p className="text-sm text-slate-400">{item.label}</p>
              <h3 className="mt-2 text-3xl font-semibold text-white">{item.value}</h3>
            </div>
            <div className="rounded-2xl bg-white/5 p-3 text-cyan-200">
              <Icon className="h-5 w-5" />
            </div>
          </div>
          <p className="text-sm text-slate-300">{item.delta}</p>
        </div>
      </div>
    </Card>
  )
}

export default StatCard
