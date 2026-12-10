import { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { Nfc, RefreshCw, ScanLine, Trash2, UserRoundPlus, Wand2 } from 'lucide-react'
import DataTable from '../components/tables/DataTable'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import Input from '../components/ui/Input'
import LoadingSpinner from '../components/ui/LoadingSpinner'
import { getLastScan } from '../services/rfidService'
import socioService from '../services/socioService'
import tarjetaService from '../services/tarjetaService'

function generarCodigo() {
  return `RF-${Math.floor(100000 + Math.random() * 900000)}`
}

function CardsPage() {
  const location = useLocation()
  const [tarjetas, setTarjetas] = useState([])
  const [socios, setSocios] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)
  const [form, setForm] = useState({
    socioId: '',
    uid: location.state?.uid || '',
    codigo: '',
  })

  const cargar = useCallback(async () => {
    setLoading(true)
    try {
      const [tarjetasData, sociosData] = await Promise.all([
        tarjetaService.listar(),
        socioService.listar(),
      ])
      setTarjetas(tarjetasData || [])
      setSocios(sociosData || [])
    } catch (e) {
      setFeedback({ type: 'error', text: e.message || 'No se pudo cargar la informacion' })
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    cargar()
  }, [cargar])

  const tarjetaPorSocio = useMemo(() => {
    const map = new Map()
    tarjetas.forEach((tarjeta) => {
      if (tarjeta.socioId) map.set(tarjeta.socioId, tarjeta)
    })
    return map
  }, [tarjetas])

  const socioSeleccionado = form.socioId ? Number(form.socioId) : null
  const tarjetaExistente = socioSeleccionado ? tarjetaPorSocio.get(socioSeleccionado) : null

  const handleUsarUltimaLectura = async () => {
    try {
      const scan = await getLastScan()
      if (scan?.uid) {
        setForm((prev) => ({ ...prev, uid: scan.uid }))
        setFeedback({ type: 'info', text: `UID cargado desde la ultima lectura: ${scan.uid}` })
      } else {
        setFeedback({ type: 'error', text: 'Todavia no hay lecturas registradas.' })
      }
    } catch (e) {
      setFeedback({ type: 'error', text: e.message || 'No se pudo obtener la ultima lectura' })
    }
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (!form.socioId || !form.uid.trim()) {
      setFeedback({ type: 'error', text: 'Seleccione un socio e ingrese el UID de la tarjeta.' })
      return
    }

    setSaving(true)
    setFeedback(null)
    try {
      const payload = {
        uid: form.uid.trim().toUpperCase(),
        codigo: form.codigo.trim() || tarjetaExistente?.codigo || generarCodigo(),
        socioId: Number(form.socioId),
      }

      if (tarjetaExistente) {
        await tarjetaService.actualizar(tarjetaExistente.id, payload)
        setFeedback({ type: 'success', text: 'Tarjeta reasignada correctamente.' })
      } else {
        await tarjetaService.crear(payload)
        setFeedback({ type: 'success', text: 'Tarjeta asignada correctamente.' })
      }

      setForm({ socioId: '', uid: '', codigo: '' })
      await cargar()
    } catch (e) {
      setFeedback({ type: 'error', text: e.message || 'No se pudo asignar la tarjeta' })
    } finally {
      setSaving(false)
    }
  }

  const handleEliminar = async (id) => {
    setFeedback(null)
    try {
      await tarjetaService.eliminar(id)
      setFeedback({ type: 'success', text: 'Tarjeta eliminada.' })
      await cargar()
    } catch (e) {
      setFeedback({ type: 'error', text: e.message || 'No se pudo eliminar la tarjeta' })
    }
  }

  const columns = [
    {
      key: 'uid',
      label: 'UID',
      render: (row) => <span className="font-mono text-sm text-white">{row.uid}</span>,
    },
    { key: 'codigo', label: 'Codigo' },
    {
      key: 'socio',
      label: 'Socio asignado',
      render: (row) =>
        row.socioNombre ? (
          <span className="text-white">{row.socioNombre}</span>
        ) : (
          <span className="text-slate-500">Sin asignar</span>
        ),
    },
    {
      key: 'activa',
      label: 'Estado',
      render: (row) => (
        <Badge tone={row.activa ? 'success' : 'danger'}>
          {row.activa ? 'Activa' : 'Inactiva'}
        </Badge>
      ),
    },
    {
      key: 'acciones',
      label: 'Acciones',
      render: (row) => (
        <button
          onClick={() => handleEliminar(row.id)}
          className="rounded-xl border border-white/10 bg-white/5 p-2 text-slate-300 transition hover:text-rose-300"
          title="Eliminar tarjeta"
        >
          <Trash2 className="h-4 w-4" />
        </button>
      ),
    },
  ]

  if (loading) {
    return <LoadingSpinner label="Cargando tarjetas RFID..." />
  }

  return (
    <div className="space-y-6">
      <Card className="p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
              Configuracion del lector
            </p>
            <h1 className="mt-2 text-3xl font-semibold text-white">
              Asignacion de tarjetas RFID
            </h1>
            <p className="mt-2 max-w-2xl text-slate-400">
              Vincule manualmente una tarjeta o llavero RFID a un socio. Puede
              escribir el UID a mano o tomarlo de la ultima lectura del lector.
              Si el socio ya tiene una tarjeta, esta se reemplazara.
            </p>
          </div>
          <Badge tone="info">
            <span className="flex items-center gap-2">
              <Nfc className="h-3.5 w-3.5" />
              {tarjetas.length} tarjetas registradas
            </span>
          </Badge>
        </div>
      </Card>

      <div className="grid gap-6 xl:grid-cols-[0.9fr_1.1fr]">
        <Card className="p-6">
          <div className="flex items-center gap-3">
            <UserRoundPlus className="h-5 w-5 text-cyan-300" />
            <h2 className="text-lg font-semibold text-white">Asignar tarjeta</h2>
          </div>

          <form className="mt-5 space-y-4" onSubmit={handleSubmit}>
            <div>
              <label className="mb-2 block text-sm text-slate-300">Socio</label>
              <select
                value={form.socioId}
                onChange={(event) => setForm((prev) => ({ ...prev, socioId: event.target.value }))}
                className="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-white outline-none transition focus:border-cyan-400/40"
              >
                <option className="bg-slate-900" value="">
                  Seleccione un socio
                </option>
                {socios.map((socio) => (
                  <option className="bg-slate-900" key={socio.id} value={socio.id}>
                    {socio.nombre}
                    {socio.documentoIdentidad ? ` - ${socio.documentoIdentidad}` : ''}
                    {tarjetaPorSocio.has(socio.id) ? ' (con tarjeta)' : ''}
                  </option>
                ))}
              </select>
              {tarjetaExistente && (
                <p className="mt-2 text-xs text-amber-300">
                  Este socio ya tiene la tarjeta {tarjetaExistente.codigo} (UID{' '}
                  {tarjetaExistente.uid}). Se reemplazara su UID.
                </p>
              )}
            </div>

            <div>
              <label className="mb-2 block text-sm text-slate-300">UID de la tarjeta</label>
              <div className="flex gap-2">
                <Input
                  value={form.uid}
                  onChange={(event) => setForm((prev) => ({ ...prev, uid: event.target.value }))}
                  placeholder="Ej. A1B2C3D4"
                />
                <Button
                  type="button"
                  variant="secondary"
                  className="shrink-0"
                  onClick={handleUsarUltimaLectura}
                  title="Tomar el UID de la ultima lectura"
                >
                  <ScanLine className="h-4 w-4" />
                </Button>
              </div>
            </div>

            <div>
              <label className="mb-2 block text-sm text-slate-300">
                Codigo interno (opcional)
              </label>
              <div className="flex gap-2">
                <Input
                  value={form.codigo}
                  onChange={(event) => setForm((prev) => ({ ...prev, codigo: event.target.value }))}
                  placeholder="Se genera automaticamente si se deja vacio"
                />
                <Button
                  type="button"
                  variant="secondary"
                  className="shrink-0"
                  onClick={() => setForm((prev) => ({ ...prev, codigo: generarCodigo() }))}
                  title="Generar codigo"
                >
                  <Wand2 className="h-4 w-4" />
                </Button>
              </div>
            </div>

            {feedback && (
              <p
                className={`text-sm ${
                  feedback.type === 'success'
                    ? 'text-emerald-300'
                    : feedback.type === 'info'
                      ? 'text-cyan-300'
                      : 'text-rose-300'
                }`}
              >
                {feedback.text}
              </p>
            )}

            <Button type="submit" className="w-full justify-center" disabled={saving}>
              <Nfc className="h-4 w-4" />
              {saving ? 'Guardando...' : tarjetaExistente ? 'Reasignar tarjeta' : 'Asignar tarjeta'}
            </Button>
          </form>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-semibold text-white">Tarjetas registradas</h2>
            <Button variant="secondary" onClick={cargar}>
              <RefreshCw className="h-4 w-4" />
              Actualizar
            </Button>
          </div>

          <div className="mt-5">
            {tarjetas.length === 0 ? (
              <div className="rounded-3xl border border-dashed border-white/10 bg-slate-950/50 p-8 text-center text-slate-400">
                Aun no hay tarjetas registradas. Asigne la primera con el
                formulario de la izquierda.
              </div>
            ) : (
              <DataTable columns={columns} data={tarjetas} />
            )}
          </div>
        </Card>
      </div>
    </div>
  )
}

export default CardsPage
