import api from './api'

export const tarjetaService = {
  listar: () => api.get('/tarjetas-rfid'),
  obtener: (id) => api.get(`/tarjetas-rfid/${id}`),
  crear: (data) => api.post('/tarjetas-rfid', data),
  actualizar: (id, data) => api.put(`/tarjetas-rfid/${id}`, data),
  eliminar: (id) => api.delete(`/tarjetas-rfid/${id}`),
}

export default tarjetaService
