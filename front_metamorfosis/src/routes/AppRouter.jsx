import { Navigate, Route, Routes } from 'react-router-dom'
import { useMemo, useState } from 'react'
import AuthLayout from '../layouts/AuthLayout'
import DashboardLayout from '../layouts/DashboardLayout'
import LoginPage from '../pages/LoginPage'
import DashboardPage from '../pages/DashboardPage'
import RfidControlPage from '../pages/RfidControlPage'
import CardsPage from '../pages/CardsPage'
import MembersPage from '../pages/MembersPage'
import AccessHistoryPage from '../pages/AccessHistoryPage'
import MembershipsPage from '../pages/MembershipsPage'
import SettingsPage from '../pages/SettingsPage'
import NotFoundPage from '../pages/NotFoundPage'
import { clearSession, getStoredSession, persistSession } from '../hooks/useMockAuth'

function ProtectedRoute({ isAuthenticated, children }) {
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return children
}

function AppRouter() {
  const [isAuthenticated, setIsAuthenticated] = useState(() => getStoredSession())

  const authActions = useMemo(
    () => ({
      login: (token) => {
        persistSession(true, token)
        setIsAuthenticated(true)
      },
      logout: () => {
        clearSession()
        setIsAuthenticated(false)
      },
    }),
    [],
  )

  return (
    <Routes>
      <Route
        path="/login"
        element={
          isAuthenticated ? (
            <Navigate to="/dashboard" replace />
          ) : (
            <AuthLayout>
              <LoginPage onLogin={authActions.login} />
            </AuthLayout>
          )
        }
      />
      <Route
        path="/"
        element={
          <ProtectedRoute isAuthenticated={isAuthenticated}>
            <DashboardLayout onLogout={authActions.logout} />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="rfid" element={<RfidControlPage />} />
        <Route path="tarjetas" element={<CardsPage />} />
        <Route path="socios" element={<MembersPage />} />
        <Route path="historial" element={<AccessHistoryPage />} />
        <Route path="membresias" element={<MembershipsPage />} />
        <Route path="configuracion" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}

export default AppRouter
