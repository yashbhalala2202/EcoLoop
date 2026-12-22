import { apiClient } from './client'

export async function createWasteReport(report) {
  const response = await apiClient.post('/reports', report)
  return response.data
}

export async function reverseGeocode(latitude, longitude) {
  const response = await apiClient.get('/locations/reverse-geocode', {
    params: { latitude, longitude },
  })
  return response.data
}
