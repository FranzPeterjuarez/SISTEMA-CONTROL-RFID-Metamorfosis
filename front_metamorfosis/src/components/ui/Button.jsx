function Button({ children, className = '', variant = 'primary', ...props }) {
  const variants = {
    primary: 'bg-gradient-to-r from-accent-blue to-accent-cyan text-white shadow-neon hover:opacity-95',
    secondary: 'border border-white/10 bg-white/5 text-white hover:bg-white/10',
    success: 'bg-emerald-500/20 text-emerald-200 ring-1 ring-emerald-400/20 hover:bg-emerald-500/30',
    danger: 'bg-rose-500/20 text-rose-200 ring-1 ring-rose-400/20 hover:bg-rose-500/30',
  }

  return (
    <button
      className={`inline-flex items-center justify-center gap-2 rounded-2xl px-4 py-3 text-sm font-medium transition duration-200 ${variants[variant]} ${className}`}
      {...props}
    >
      {children}
    </button>
  )
}

export default Button
