function Input({ className = '', ...props }) {
  return (
    <input
      className={`w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-white outline-none transition placeholder:text-slate-500 focus:border-cyan-400/40 focus:bg-white/8 ${className}`}
      {...props}
    />
  )
}

export default Input
