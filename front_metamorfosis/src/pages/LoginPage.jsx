import { useState } from 'react'
import { Eye, EyeOff, LockKeyhole, Mail, ShieldCheck } from 'lucide-react'
import BrandLogo from '../components/BrandLogo'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import Input from '../components/ui/Input'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import api from '../services/api'

function LoginPage({ onLogin }) {
  const [email, setEmail] = useState('admin@metamorfosis.local')
  const [password, setPassword] = useState('metamorfosis-2026')
  const [showPassword, setShowPassword] = useState(false)
  const [remember, setRemember] = useState(true)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      const response = await api.post('/auth/login', { email, password })
      if (remember) {
        localStorage.setItem('metamorfosis-control-remember', 'true')
      }
      onLogin(response.token)
    } catch (err) {
      await new Promise((resolve) => setTimeout(resolve, 1100))
      setLoading(false)
      setError(err.response?.data?.mensaje || 'Error al iniciar sesion')
    }
  }

  return (
    <div className="grid w-full max-w-6xl gap-8 lg:grid-cols-[1.1fr_0.9fr]">
      <div className="hidden rounded-[2rem] border border-white/10 bg-gradient-to-br from-slate-950/70 via-surface-900/80 to-slate-900/60 p-10 lg:block">
        <BrandLogo />

        <div className="mt-16 space-y-6">
          <div className="inline-flex animate-pulseGlow rounded-full border border-cyan-400/20 bg-cyan-400/10 px-4 py-2 text-sm text-cyan-200">
            Plataforma premium de control RFID
          </div>
          <h2 className="max-w-xl text-5xl font-semibold leading-tight text-white">
            Gestiona accesos al gimnasio con precision, estilo y validacion
            instantanea.
          </h2>
          <p className="max-w-xl text-lg text-slate-300">
            Monitorea socios, membresias y eventos de ingreso desde una
            interfaz oscura, moderna y pensada para operacion diaria.
          </p>
        </div>

        <div className="mt-16 grid grid-cols-3 gap-4">
          {[
            ['RFID', 'Lectura rapida'],
            ['Logs', 'Trazabilidad total'],
            ['Admin', 'Panel central'],
          ].map(([title, text]) => (
            <div
              key={title}
              className="rounded-3xl border border-white/10 bg-white/5 p-4"
            >
              <p className="text-sm font-semibold text-white">{title}</p>
              <p className="mt-2 text-sm text-slate-400">{text}</p>
            </div>
          ))}
        </div>
      </div>

      <Card className="mx-auto w-full max-w-xl p-6 sm:p-8">
        <div className="mb-8 flex items-center justify-between">
          <BrandLogo compact />
          <div className="rounded-2xl border border-emerald-400/20 bg-emerald-400/10 p-3 text-emerald-300">
            <ShieldCheck className="h-5 w-5" />
          </div>
        </div>

        <div className="mb-8">
          <h2 className="text-3xl font-semibold text-white">Iniciar sesion</h2>
          <p className="mt-2 text-slate-400">
            Accede al centro administrativo de Metamorfosis Control.
          </p>
        </div>

        <form className="space-y-5" onSubmit={handleSubmit}>
          <label className="block space-y-2">
            <span className="text-sm text-slate-300">Correo</span>
            <div className="relative">
              <Mail className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
              <Input
                type="email"
                placeholder="admin@metamorfosis.local"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="pl-11"
              />
            </div>
          </label>

          <label className="block space-y-2">
            <span className="text-sm text-slate-300">Contrasena</span>
            <div className="relative">
              <LockKeyhole className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
              <Input
                type={showPassword ? 'text' : 'password'}
                placeholder="********"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="pl-11 pr-12"
              />
              <button
                type="button"
                className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400"
                onClick={() => setShowPassword((value) => !value)}
              >
                {showPassword ? (
                  <EyeOff className="h-4 w-4" />
                ) : (
                  <Eye className="h-4 w-4" />
                )}
              </button>
            </div>
          </label>

          {error && (
            <p className="text-sm text-rose-400">{error}</p>
          )}

          <div className="flex items-center justify-between text-sm">
            <label className="flex items-center gap-3 text-slate-400">
              <input
                type="checkbox"
                checked={remember}
                onChange={() => setRemember((value) => !value)}
                className="h-4 w-4 rounded border-white/10 bg-white/5"
              />
              Recordarme
            </label>
            <span className="text-cyan-300">Modo demo local</span>
          </div>

          <Button
            type="submit"
            className="w-full justify-center py-3.5"
            disabled={loading}
          >
            {loading ? (
              <LoadingSpinner label="Validando acceso" />
            ) : (
              'Iniciar sesion'
            )}
          </Button>
        </form>
      </Card>
    </div>
  )
}

export default LoginPage
