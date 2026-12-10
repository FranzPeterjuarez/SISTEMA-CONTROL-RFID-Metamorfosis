import api from './api'

export const asistenciaService = {
  listar: (search, fecha, resultado) => {
    const params = new URLSearchParams()
    if (search) params.append('search', search)
    if (fecha) params.append('fecha', fecha)
    if (resultado && resultado !== 'Todos') params.append('resultado', resultado)
    const query = params.toString()
    return api.get(`/asistencias${query ? `?${query}` : ''}`)
  },
  obtener: (id) => api.get(`/asistencias/${id}`),
}

export default asistenciaService
