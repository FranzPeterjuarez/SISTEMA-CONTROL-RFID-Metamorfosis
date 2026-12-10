import api from './api'

export const membresiaService = {
  listar: () => api.get('/membresias'),
  obtener: (id) => api.get(`/membresias/${id}`),
  crear: (data) => api.post('/membresias', data),
  actualizar: (id, data) => api.put(`/membresias/${id}`, data),
  eliminar: (id) => api.delete(`/membresias/${id}`),
}

export default membresiaService
