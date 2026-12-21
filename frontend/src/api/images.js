import { apiClient } from './client'

export async function uploadImage(file, { onUploadProgress, signal } = {}) {
  const formData = new FormData()
  formData.append('file', file)

  const response = await apiClient.post('/uploads/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress,
    signal,
  })
  return response.data
}

export async function deleteImage(publicId) {
  await apiClient.delete('/uploads/image', { params: { publicId } })
}
