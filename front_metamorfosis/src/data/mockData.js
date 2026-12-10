export const dashboardStats = [
  { label: 'Socios activos', value: 1248, delta: '+5.2%', tone: 'blue' },
  { label: 'Ingresos del dia', value: 186, delta: '+18 hoy', tone: 'green' },
  { label: 'Membresias vencidas', value: 39, delta: '12 criticas', tone: 'rose' },
  { label: 'RFID operativo', value: '99.4%', delta: 'Sincronizado', tone: 'cyan' },
]

export const accessTrend = [
  { day: 'Lun', value: 96 },
  { day: 'Mar', value: 122 },
  { day: 'Mie', value: 118 },
  { day: 'Jue', value: 139 },
  { day: 'Vie', value: 164 },
  { day: 'Sab', value: 148 },
  { day: 'Dom', value: 84 },
]

export const members = [
  { id: 1, name: 'Camila Torres', rfid: 'RF-483920', status: 'Activo', membership: 'Premium Black', expiresAt: '2026-06-18', access: 'Permitido', avatar: 'CT', visits: 17, lastAccessAt: '2026-05-12 06:42' },
  { id: 2, name: 'Mateo Rios', rfid: 'RF-294183', status: 'Activo', membership: 'Full Access', expiresAt: '2026-05-30', access: 'Permitido', avatar: 'MR', visits: 11, lastAccessAt: '2026-05-12 07:05' },
  { id: 3, name: 'Valentina Cruz', rfid: 'RF-775102', status: 'Vencido', membership: 'Smart Monthly', expiresAt: '2026-05-05', access: 'Denegado', avatar: 'VC', visits: 4, lastAccessAt: '2026-05-11 20:14' },
  { id: 4, name: 'Santiago Vega', rfid: 'RF-550621', status: 'Activo', membership: 'Corporate', expiresAt: '2026-07-11', access: 'Permitido', avatar: 'SV', visits: 23, lastAccessAt: '2026-05-12 08:10' },
  { id: 5, name: 'Lucia Herrera', rfid: 'RF-110348', status: 'Suspendido', membership: 'Premium Black', expiresAt: '2026-06-01', access: 'Denegado', avatar: 'LH', visits: 0, lastAccessAt: '2026-05-08 18:23' },
  { id: 6, name: 'Diego Navarro', rfid: 'RF-908431', status: 'Activo', membership: 'Night Pass', expiresAt: '2026-05-26', access: 'Permitido', avatar: 'DN', visits: 9, lastAccessAt: '2026-05-12 05:58' },
]

export const accessLogs = [
  { id: 1, name: 'Camila Torres', date: '2026-05-12', time: '06:42:11', result: 'Permitido', rfid: 'RF-483920' },
  { id: 2, name: 'Valentina Cruz', date: '2026-05-12', time: '06:51:03', result: 'Denegado', rfid: 'RF-775102' },
  { id: 3, name: 'Mateo Rios', date: '2026-05-12', time: '07:05:48', result: 'Permitido', rfid: 'RF-294183' },
  { id: 4, name: 'Santiago Vega', date: '2026-05-12', time: '08:10:15', result: 'Permitido', rfid: 'RF-550621' },
  { id: 5, name: 'Lucia Herrera', date: '2026-05-11', time: '18:23:59', result: 'Denegado', rfid: 'RF-110348' },
  { id: 6, name: 'Diego Navarro', date: '2026-05-11', time: '20:02:11', result: 'Permitido', rfid: 'RF-908431' },
  { id: 7, name: 'Camila Torres', date: '2026-05-10', time: '06:37:20', result: 'Permitido', rfid: 'RF-483920' },
  { id: 8, name: 'Lucia Herrera', date: '2026-05-09', time: '19:11:45', result: 'Denegado', rfid: 'RF-110348' },
]

export const membershipPlans = [
  { id: 1, name: 'Smart Monthly', price: '$29', duration: '30 dias', status: 'Activo', renewals: 124, description: 'Acceso standard con control diario por RFID.' },
  { id: 2, name: 'Full Access', price: '$49', duration: '30 dias', status: 'Activo', renewals: 87, description: 'Acceso total con ventana extendida y prioridad de ingreso.' },
  { id: 3, name: 'Premium Black', price: '$79', duration: '30 dias', status: 'Activo', renewals: 62, description: 'Plan premium con alertas VIP y validacion express.' },
  { id: 4, name: 'Night Pass', price: '$24', duration: 'Nocturno', status: 'Revision', renewals: 31, description: 'Ideal para acceso fuera de horas pico con lectura RFID segura.' },
]

export const systemPreferences = {
  readerMode: 'Auto Scan',
  soundEnabled: true,
  autoRefresh: true,
  tabletView: true,
}

export const adminProfile = {
  name: 'Admin Metamorfosis',
  role: 'Administrador general',
  email: 'admin@metamorfosis.local',
  shift: '06:00 - 22:00',
}
