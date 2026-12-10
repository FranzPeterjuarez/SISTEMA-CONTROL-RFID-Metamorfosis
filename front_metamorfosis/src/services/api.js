const API_BASE = '/api'

async function request(endpoint, options = {}) {
  const token = localStorage.getItem('metamorfosis-control-auth-token')

  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  }

  const config = {
    ...options,
    headers,
  }

  if (config.body && typeof config.body === 'object') {
    config.body = JSON.stringify(config.body)
  }

  const response = await fetch(`${API_BASE}${endpoint}`, config)

  if (!response.ok) {
    const error = await response.json().catch(() => ({ mensaje: 'Error de conexion' }))
    throw new Error(error.mensaje || `Error ${response.status}`)
  }

  const text = await response.text()
  return text ? JSON.parse(text) : null
}

export const api = {
  get: (endpoint) => request(endpoint),
  post: (endpoint, data) => request(endpoint, { method: 'POST', body: data }),
  put: (endpoint, data) => request(endpoint, { method: 'PUT', body: data }),
  delete: (endpoint) => request(endpoint, { method: 'DELETE' }),
}

export default api
