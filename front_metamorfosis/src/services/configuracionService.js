import api from './api'

export const configuracionService = {
  obtenerTodas: () => api.get('/configuracion'),
  actualizar: (clave, valor) => api.put(`/configuracion/${clave}`, { valor }),
  actualizarMultiples: (data) => api.put('/configuracion', data),
}

export default configuracionService
