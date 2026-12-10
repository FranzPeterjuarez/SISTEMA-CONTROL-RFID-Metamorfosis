function LoadingSpinner({ label = 'Cargando...' }) {
  return (
    <div className="flex items-center gap-3 text-sm text-slate-300">
      <span className="h-5 w-5 animate-spin rounded-full border-2 border-cyan-400/20 border-t-cyan-300" />
      <span>{label}</span>
    </div>
  )
}

export default LoadingSpinner
