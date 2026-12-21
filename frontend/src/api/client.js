import axios from 'axios'

let accessToken = null

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

const refreshUrl = `${apiClient.defaults.baseURL}/auth/refresh`
let refreshRequest = null

export function setAccessToken(token) {
  accessToken = token
}

function expireClientSession() {
  setAccessToken(null)
  window.dispatchEvent(new Event('ecoloop:auth-expired'))
}

export function refreshSession() {
  refreshRequest ??= axios
    .post(refreshUrl, {}, { withCredentials: true })
    .then(({ data }) => {
      setAccessToken(data.accessToken)
      return data
    })
    .finally(() => {
      refreshRequest = null
    })
  return refreshRequest
}

apiClient.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const request = error.config
    const isAuthRequest = request?.url?.includes('/auth/')

    if (error.response?.status !== 401 || !request || request._retry || isAuthRequest) {
      return Promise.reject(error)
    }

    request._retry = true
    try {
      const session = await refreshSession()
      request.headers.Authorization = `Bearer ${session.accessToken}`
      return apiClient(request)
    } catch (refreshError) {
      expireClientSession()
      return Promise.reject(refreshError)
    }
  },
)
