import { apiClient } from './client'

export async function getMyProfile() {
  const response = await apiClient.get('/users/me')
  return response.data
}

export async function updateMyProfile(profile) {
  const response = await apiClient.put('/users/me', profile)
  return response.data
}
