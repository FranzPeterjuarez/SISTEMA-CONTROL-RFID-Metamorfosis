import { Cpu, Radio, Shield, UserCog } from 'lucide-react'
import Card from '../components/ui/Card'
import ToggleSwitch from '../components/ui/ToggleSwitch'
import { adminProfile as mockProfile, systemPreferences as mockPrefs } from '../data/mockData'
import { useEffect, useState } from 'react'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import api from '../services/api'

function SettingsPage() {
  const [preferences, setPreferences] = useState(mockPrefs)
  const [profile, setProfile] = useState(mockProfile)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function loadSettings() {
      try {
        const [config, me] = await Promise.all([
          api.get('/configuracion'),
          api.get('/auth/me'),
        ])
        if (config) {
          setPreferences({
            readerMode: config.readerMode || 'Auto Scan',
            soundEnabled: config.soundEnabled !== false,
            autoRefresh: config.autoRefresh !== false,
            tabletView: config.tabletView !== false,
          })
        }
        if (me) {
          setProfile({
            name: me.nombre || mockProfile.name,
            role: me.rol || mockProfile.role,
            email: me.email || mockProfile.email,
            shift: me.turno || mockProfile.shift,
          })
        }
      } catch (e) {
        console.log('API no disponible, usando datos mock')
      } finally {
        setLoading(false)
      }
    }
    loadSettings()
  }, [])

  const togglePreference = async (key, value) => {
    setPreferences((current) => ({
      ...current,
      [key]: value,
    }))

    try {
      await api.put('/configuracion', { [key]: String(value) })
    } catch (e) {
      console.log('No se pudo guardar la preferencia')
    }
  }

  if (loading) {
    return <LoadingSpinner label="Cargando configuracion..." />
  }

  return (
    <div className="space-y-6">
      <Card className="p-6">
        <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
          Ajustes del sistema
        </p>
        <h1 className="mt-2 text-3xl font-semibold text-white">
          Configuracion
        </h1>
        <p className="mt-2 max-w-2xl text-slate-400">
          Controla el comportamiento del lector RFID, las preferencias visuales
          y el perfil administrativo.
        </p>
      </Card>

      <section className="grid gap-6 xl:grid-cols-[1fr_1fr]">
        <Card className="p-5">
          <div className="flex items-center gap-3">
            <div className="rounded-2xl bg-cyan-500/10 p-3 text-cyan-300">
              <Radio className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-semibold text-white">
                Lector RFID
              </h2>
              <p className="text-sm text-slate-400">
                Estado de conexion y modo operativo.
              </p>
            </div>
          </div>

          <div className="mt-5 space-y-4">
            {[
              ['Modo de lectura', preferences.readerMode],
              ['Conexion', 'Estable'],
              ['Firmware', 'v2.3.8'],
            ].map(([label, value]) => (
              <div
                key={label}
                className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-4 py-3"
              >
                <span className="text-sm text-slate-400">{label}</span>
                <span className="text-sm font-medium text-white">{value}</span>
              </div>
            ))}
          </div>
        </Card>

        <Card className="p-5">
          <div className="flex items-center gap-3">
            <div className="rounded-2xl bg-emerald-500/10 p-3 text-emerald-300">
              <Cpu className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-semibold text-white">
                Preferencias
              </h2>
              <p className="text-sm text-slate-400">
                Ajustes locales del frontend y alertas visuales.
              </p>
            </div>
          </div>

          <div className="mt-5 space-y-4">
            {[
              ['soundEnabled', 'Sonido de validacion'],
              ['autoRefresh', 'Actualizacion automatica'],
              ['tabletView', 'Modo tablet optimizado'],
            ].map(([key, label]) => (
              <div
                key={key}
                className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-4 py-3"
              >
                <div>
                  <p className="font-medium text-white">{label}</p>
                  <p className="text-sm text-slate-400">
                    Configuracion local de interfaz
                  </p>
                </div>
                <ToggleSwitch
                  enabled={preferences[key]}
                  onChange={(value) => togglePreference(key, value)}
                />
              </div>
            ))}
          </div>
        </Card>
      </section>

      <section className="grid gap-6 xl:grid-cols-[0.9fr_1.1fr]">
        <Card className="p-5">
          <div className="flex items-center gap-3">
            <div className="rounded-2xl bg-violet-500/10 p-3 text-violet-300">
              <UserCog className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-semibold text-white">
                Perfil administrador
              </h2>
              <p className="text-sm text-slate-400">
                Identidad operativa del usuario activo.
              </p>
            </div>
          </div>

          <div className="mt-5 rounded-3xl border border-white/10 bg-white/5 p-5">
            <h3 className="text-xl font-semibold text-white">
              {profile.name}
            </h3>
            <p className="mt-2 text-slate-400">{profile.role}</p>
            <div className="mt-5 space-y-3 text-sm text-slate-300">
              <p>Correo: {profile.email}</p>
              <p>Turno: {profile.shift}</p>
            </div>
          </div>
        </Card>

        <Card className="p-5">
          <div className="flex items-center gap-3">
            <div className="rounded-2xl bg-amber-500/10 p-3 text-amber-300">
              <Shield className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-semibold text-white">
                Seguridad visual
              </h2>
              <p className="text-sm text-slate-400">
                Indicadores clave del sistema frontal.
              </p>
            </div>
          </div>

          <div className="mt-5 grid gap-4 md:grid-cols-3">
            {[
              ['Conexion cifrada', 'TLS local'],
              ['Sesion demo', 'Activa'],
              ['Ultima sincronizacion', 'Hace 45 seg'],
            ].map(([title, text]) => (
              <div
                key={title}
                className="rounded-3xl border border-white/10 bg-white/5 p-4"
              >
                <p className="text-sm text-slate-400">{title}</p>
                <h3 className="mt-2 text-lg font-semibold text-white">{text}</h3>
              </div>
            ))}
          </div>
        </Card>
      </section>
    </div>
  )
}

export default SettingsPage
