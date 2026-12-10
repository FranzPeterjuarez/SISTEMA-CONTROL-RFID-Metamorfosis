import api from './api'

export const dashboardService = {
  stats: () => api.get('/dashboard/stats'),
  accessTrend: () => api.get('/dashboard/access-trend'),
  recentAccess: () => api.get('/dashboard/recent-access'),
}

export default dashboardService
