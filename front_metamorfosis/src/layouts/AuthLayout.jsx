function AuthLayout({ children }) {
  return (
    <main className="relative min-h-screen overflow-hidden bg-surface-950">
      <div className="absolute inset-0 bg-grid opacity-50" />
      <div className="absolute left-[-10%] top-[-10%] h-80 w-80 rounded-full bg-accent-blue/20 blur-3xl" />
      <div className="absolute bottom-[-10%] right-[-10%] h-80 w-80 rounded-full bg-accent-green/10 blur-3xl" />
      <div className="relative flex min-h-screen items-center justify-center px-6 py-10">
        {children}
      </div>
    </main>
  )
}

export default AuthLayout
