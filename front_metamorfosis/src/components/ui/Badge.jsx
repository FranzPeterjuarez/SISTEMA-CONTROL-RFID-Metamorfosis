const tones = {
  success: 'bg-emerald-500/15 text-emerald-300 ring-1 ring-emerald-400/20',
  danger: 'bg-rose-500/15 text-rose-300 ring-1 ring-rose-400/20',
  warning: 'bg-amber-500/15 text-amber-300 ring-1 ring-amber-400/20',
  info: 'bg-cyan-500/15 text-cyan-300 ring-1 ring-cyan-400/20',
  neutral: 'bg-white/8 text-slate-200 ring-1 ring-white/10',
}

function Badge({ children, tone = 'neutral' }) {
  return <span className={`inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold ${tones[tone]}`}>{children}</span>
}

export default Badge
