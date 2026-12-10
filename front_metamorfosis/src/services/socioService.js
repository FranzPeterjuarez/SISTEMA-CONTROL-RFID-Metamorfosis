import api from './api'

export const socioService = {
  listar: (search, estado) => {
    const params = new URLSearchParams()
    if (search) params.append('search', search)
    if (estado && estado !== 'Todos') params.append('estado', estado)
    const query = params.toString()
    return api.get(`/socios${query ? `?${query}` : ''}`)
  },
  obtener: (id) => api.get(`/socios/${id}`),
  crear: (data) => api.post('/socios', data),
  actualizar: (id, data) => api.put(`/socios/${id}`, data),
  eliminar: (id) => api.delete(`/socios/${id}`),
  frecuentes: () => api.get('/socios/frecuentes'),
  inactivos: () => api.get('/socios/inactivos'),
}

export default socioService
