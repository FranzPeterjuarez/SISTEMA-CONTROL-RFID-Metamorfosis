import api from './api'

/** Estado del lector fisico (ESP32 + RC522). */
export async function getRfidStatus() {
  return api.get('/rfid/status')
}

/** Ultima lectura procesada por el backend (lector fisico o captura manual). */
export async function getLastScan() {
  return api.get('/rfid/last-scan')
}

/** Captura manual: envia un UID o codigo para validar el acceso. */
export async function scanRfid(rfidCode) {
  return api.post('/rfid/scan', { rfidCode })
}

/** Emite un tono de confirmacion en el navegador (exito o denegado). */
export function playFeedbackBeep(success) {
  if (typeof window === 'undefined') return

  const AudioCtx = window.AudioContext || window.webkitAudioContext
  if (!AudioCtx) return

  const audioContext = new AudioCtx()
  const oscillator = audioContext.createOscillator()
  const gain = audioContext.createGain()

  oscillator.type = success ? 'sine' : 'square'
  oscillator.frequency.value = success ? 880 : 220
  gain.gain.value = 0.025

  oscillator.connect(gain)
  gain.connect(audioContext.destination)
  oscillator.start()
  oscillator.stop(audioContext.currentTime + 0.15)
}
