import { apiClient } from './client'

export async function requestPasswordReset(email) {
  const response = await apiClient.post('/auth/forgot-password', { email })
  return response.data
}

export async function resetPassword(token, newPassword) {
  await apiClient.post('/auth/reset-password', { token, newPassword })
}

export async function changePassword(currentPassword, newPassword) {
  await apiClient.put('/users/me/password', { currentPassword, newPassword })
}
