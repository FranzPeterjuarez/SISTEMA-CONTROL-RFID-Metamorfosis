const STORAGE_KEY = 'metamorfosis-control-auth'
const TOKEN_KEY = 'metamorfosis-control-auth-token'

export function getStoredSession() {
  return localStorage.getItem(STORAGE_KEY) === 'true'
}

export function persistSession(isAuthenticated, token) {
  localStorage.setItem(STORAGE_KEY, String(isAuthenticated))
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  }
}

export function clearSession() {
  localStorage.removeItem(STORAGE_KEY)
  localStorage.removeItem(TOKEN_KEY)
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}
