import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Nfc,
  Radio,
  ShieldAlert,
  ShieldCheck,
  TriangleAlert,
  Volume2,
  Wifi,
  WifiOff,
} from 'lucide-react'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import Input from '../components/ui/Input'
import { getLastScan, getRfidStatus, playFeedbackBeep, scanRfid } from '../services/rfidService'

function RfidControlPage() {
  const navigate = useNavigate()
  const [scanResult, setScanResult] = useState(null)
  const [deviceOnline, setDeviceOnline] = useState(false)
  const [soundEnabled, setSoundEnabled] = useState(true)
  const [manualCode, setManualCode] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const lastScanIdRef = useRef(null)

  const applyScan = useCallback(
    (scan) => {
      setScanResult(scan)
      if (soundEnabled) playFeedbackBeep(scan.success)
    },
    [soundEnabled],
  )

  // Consulta periodica del lector fisico: detecta lecturas nuevas por su scanId.
  useEffect(() => {
    let active = true

    async function poll() {
      // El estado del lector depende solo de /rfid/status (no requiere sesion).
      try {
        const status = await getRfidStatus()
        if (active) setDeviceOnline(Boolean(status?.deviceConnected))
      } catch {
        if (active) setDeviceOnline(false)
      }

      // La ultima lectura requiere sesion; si falla, no marcamos el lector como
      // desconectado (evita el falso "Lector desconectado").
      try {
        const scan = await getLastScan()
        if (!active) return
        if (scan?.scanId && scan.scanId !== lastScanIdRef.current) {
          lastScanIdRef.current = scan.scanId
          applyScan(scan)
        }
      } catch {
        // Sesion ausente/expirada o backend ocupado: se ignora en este ciclo.
      }
    }

    poll()
    const id = setInterval(poll, 1500)
    return () => {
      active = false
      clearInterval(id)
    }
  }, [applyScan])

  const handleManualScan = async () => {
    const code = manualCode.trim()
    if (!code) return

    setLoading(true)
    setError('')
    try {
      const result = await scanRfid(code)
      applyScan(result)
      setManualCode('')
    } catch (e) {
      setError(e.message || 'No se pudo procesar la lectura')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="grid gap-6 xl:grid-cols-[1fr_0.95fr]">
      <Card className="p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-sm uppercase tracking-[0.3em] text-cyan-300/70">
              Modulo principal
            </p>
            <h1 className="mt-2 text-3xl font-semibold text-white">Control RFID</h1>
            <p className="mt-2 max-w-xl text-slate-400">
              Las lecturas del lector fisico (ESP32 + RC522) se validan y se
              muestran aqui en tiempo real.
            </p>
          </div>
          <Badge tone={deviceOnline ? 'success' : 'danger'}>
            <span className="flex items-center gap-2">
              {deviceOnline ? <Wifi className="h-3.5 w-3.5" /> : <WifiOff className="h-3.5 w-3.5" />}
              {deviceOnline ? 'Lector fisico en linea' : 'Lector desconectado'}
            </span>
          </Badge>
        </div>

        <div className="mt-8 rounded-[2rem] border border-white/10 bg-white/5 p-5">
          <div className="flex items-start gap-4 rounded-2xl border border-cyan-400/15 bg-cyan-400/5 p-4">
            <Nfc className="mt-0.5 h-6 w-6 text-cyan-300" />
            <div className="text-sm text-slate-300">
              <p className="font-medium text-white">Modo lector fisico activo</p>
              <p className="mt-1 text-slate-400">
                Acerca la tarjeta o llavero al RC522. El resultado aparece
                automaticamente en el panel derecho.
              </p>
            </div>
          </div>

          <div className="mt-6 border-t border-white/10 pt-6">
            <p className="text-sm font-medium text-slate-300">
              Captura manual (respaldo sin hardware)
            </p>
            <div className="mt-3 grid gap-4 md:grid-cols-[1fr_auto]">
              <Input
                value={manualCode}
                onChange={(event) => setManualCode(event.target.value)}
                placeholder="UID o codigo de la tarjeta (ej. A1B2C3D4)"
                onKeyDown={(event) => {
                  if (event.key === 'Enter') handleManualScan()
                }}
              />
              <Button
                className="w-full justify-center md:w-auto"
                onClick={handleManualScan}
                disabled={loading}
              >
                <Radio className="h-4 w-4" />
                {loading ? 'Validando...' : 'Validar'}
              </Button>
            </div>
            {error && <p className="mt-3 text-sm text-rose-300">{error}</p>}
          </div>

          <button
            className="mt-4 inline-flex items-center gap-2 text-sm text-slate-400 transition hover:text-cyan-200"
            onClick={() => setSoundEnabled((value) => !value)}
          >
            <Volume2 className="h-4 w-4" />
            Sonido de confirmacion {soundEnabled ? 'activado' : 'desactivado'}
          </button>
        </div>
      </Card>

      <Card
        className={`p-6 transition duration-300 ${
          scanResult
            ? scanResult.success
              ? 'border-emerald-400/20 shadow-[0_0_35px_rgba(74,222,128,0.12)]'
              : 'border-rose-400/20 shadow-[0_0_35px_rgba(244,63,94,0.12)]'
            : ''
        }`}
      >
        <div className="mb-6 flex items-center justify-between">
          <div>
            <p className="text-sm text-slate-400">Respuesta del sistema</p>
            <h2 className="mt-1 text-2xl font-semibold text-white">
              Validacion de acceso
            </h2>
          </div>
          {scanResult ? (
            scanResult.success ? (
              <ShieldCheck className="h-10 w-10 text-emerald-300" />
            ) : (
              <ShieldAlert className="h-10 w-10 text-rose-300" />
            )
          ) : (
            <Radio className="h-10 w-10 text-cyan-300" />
          )}
        </div>

        {!scanResult && (
          <div className="rounded-[2rem] border border-dashed border-white/10 bg-slate-950/50 p-8 text-center text-slate-400">
            Esperando una lectura del lector fisico. Acerque una tarjeta RFID al
            dispositivo para validar el acceso.
          </div>
        )}

        {scanResult && (
          <div className="animate-slideUp space-y-5">
            <div
              className={`rounded-[2rem] p-[1px] ${
                scanResult.success
                  ? 'bg-gradient-to-r from-emerald-400/30 to-lime-300/20'
                  : 'bg-gradient-to-r from-rose-400/30 to-orange-400/20'
              }`}
            >
              <div className="rounded-[calc(1.5rem-1px)] bg-slate-950/90 p-5">
                <div className="flex items-center gap-4">
                  <div
                    className={`flex h-16 w-16 items-center justify-center rounded-3xl text-xl font-semibold ${
                      scanResult.success
                        ? 'bg-emerald-500/15 text-emerald-200'
                        : 'bg-rose-500/15 text-rose-200'
                    }`}
                  >
                    {scanResult.avatar || '??'}
                  </div>
                  <div>
                    <h3 className="text-xl font-semibold text-white">
                      {scanResult.name}
                    </h3>
                    <p className="text-slate-400">{scanResult.membership}</p>
                    {scanResult.uid && (
                      <p className="mt-1 font-mono text-xs text-slate-500">
                        UID: {scanResult.uid}
                      </p>
                    )}
                  </div>
                </div>

                <div className="mt-5 grid gap-3 sm:grid-cols-2">
                  <div className="rounded-2xl border border-white/10 bg-white/5 p-4">
                    <p className="text-sm text-slate-400">Estado</p>
                    <p
                      className={`mt-2 text-lg font-semibold ${
                        scanResult.success ? 'text-emerald-300' : 'text-rose-300'
                      }`}
                    >
                      {scanResult.status}
                    </p>
                  </div>

                  <div className="rounded-2xl border border-white/10 bg-white/5 p-4">
                    <p className="text-sm text-slate-400">Hora de ingreso</p>
                    <p className="mt-2 text-lg font-semibold text-white">
                      {scanResult.time}
                    </p>
                  </div>
                </div>

                <div className="mt-4 rounded-2xl border border-white/10 bg-white/5 p-4">
                  <p className="text-sm text-slate-400">Resultado del control</p>
                  <p className="mt-2 text-slate-200">{scanResult.reason}</p>
                  {scanResult.expiresAt && (
                    <p className="mt-2 text-sm text-slate-400">
                      Vencimiento: {scanResult.expiresAt}
                    </p>
                  )}
                </div>

                {!scanResult.success && scanResult.uid && (
                  <div className="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-amber-400/20 bg-amber-400/5 p-4">
                    <p className="flex items-center gap-2 text-sm text-amber-200">
                      <TriangleAlert className="h-4 w-4" />
                      Tarjeta sin asignar. Registrela en la seccion Tarjetas RFID.
                    </p>
                    <Button
                      variant="secondary"
                      onClick={() =>
                        navigate('/tarjetas', { state: { uid: scanResult.uid } })
                      }
                    >
                      <Nfc className="h-4 w-4" />
                      Asignar esta tarjeta
                    </Button>
                  </div>
                )}
              </div>
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}

export default RfidControlPage
