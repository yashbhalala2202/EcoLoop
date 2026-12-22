import { apiClient } from './client'

export async function createWasteReport(report) {
  const response = await apiClient.post('/reports', report)
  return response.data
}

export async function getMyReports({ status, page = 0, size = 20, signal } = {}) {
  const response = await apiClient.get('/reports/my', {
    params: { status: status || undefined, page, size },
    signal,
  })
  return response.data
}

export async function getWasteReport(reportId, { signal } = {}) {
  const response = await apiClient.get(`/reports/${reportId}`, { signal })
  return response.data
}

export async function cancelWasteReport(reportId, reason) {
  const response = await apiClient.put(`/reports/${reportId}/cancel`, { reason })
  return response.data
}

export async function reverseGeocode(latitude, longitude) {
  const response = await apiClient.get('/geo/reverse', {
    params: { lat: latitude, lng: longitude },
  })
  return response.data
}

export async function searchLocations(query) {
  const response = await apiClient.get('/geo/search', {
    params: { q: query },
  })
  return response.data
}
