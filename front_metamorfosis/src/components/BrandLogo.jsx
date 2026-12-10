import logo from '../assets/logo-mark.svg'

function BrandLogo({ compact = false }) {
  return (
    <div className="flex items-center gap-3">
      <div className="flex h-11 w-11 items-center justify-center rounded-2xl border border-cyan-400/20 bg-white/5 shadow-neon">
        <img src={logo} alt="Metamorfosis Control" className="h-9 w-9" />
      </div>
      {!compact && (
        <div>
          <p className="text-xs uppercase tracking-[0.35em] text-cyan-300/80">Acceso inteligente</p>
          <h1 className="text-sm font-semibold text-white sm:text-base">Metamorfosis Control</h1>
        </div>
      )}
    </div>
  )
}

export default BrandLogo
