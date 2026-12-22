import { useCallback, useEffect, useMemo, useState } from 'react'
import { apiClient, refreshSession, setAccessToken } from '../api/client'
import { AuthContext } from './contextValue'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const applySession = useCallback((session) => {
    setAccessToken(session.accessToken)
    setUser(session.user)
    setError('')
  }, [])

  useEffect(() => {
    let active = true
    const handleExpiredSession = () => {
      setAccessToken(null)
      setUser(null)
      setError('Your session expired. Please sign in again.')
    }

    window.addEventListener('ecoloop:auth-expired', handleExpiredSession)

    refreshSession()
      .then((session) => {
        if (active) applySession(session)
      })
      .catch((requestError) => {
        if (active) setAccessToken(null)
        if (active && requestError.response?.status !== 401) {
          setError('Could not restore your session. Check your connection and try again.')
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
      window.removeEventListener('ecoloop:auth-expired', handleExpiredSession)
    }
  }, [applySession])

  const login = useCallback(async (credentials) => {
    const { data } = await apiClient.post('/auth/login', credentials)
    applySession(data)
    return data.user
  }, [applySession])

  const register = useCallback(async (details) => {
    const { data } = await apiClient.post('/auth/register', details)
    applySession(data)
    return data.user
  }, [applySession])

  const logout = useCallback(async () => {
    try {
      await apiClient.post('/auth/logout')
    } finally {
      setAccessToken(null)
      setUser(null)
    }
  }, [])

  const clearSession = useCallback(() => {
    setAccessToken(null)
    setUser(null)
    setError('')
  }, [])

  const value = useMemo(
    () => ({
      user,
      setUser,
      loading,
      error,
      setError,
      login,
      register,
      logout,
      clearSession,
    }),
    [user, loading, error, login, register, logout, clearSession],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
