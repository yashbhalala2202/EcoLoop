import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import Toast from '../components/Toast'
import { ToastContext } from './toastContextValue'

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const timers = useRef(new Map())
  const nextId = useRef(0)

  const dismiss = useCallback((id) => {
    const timer = timers.current.get(id)
    if (timer) {
      window.clearTimeout(timer)
      timers.current.delete(id)
    }
    setToasts((current) => current.filter((toast) => toast.id !== id))
  }, [])

  const notify = useCallback(
    (message, type = 'info') => {
      const id = ++nextId.current
      setToasts((current) => [...current.slice(-2), { id, message, type }])
      timers.current.set(id, window.setTimeout(() => dismiss(id), 5000))
      return id
    },
    [dismiss],
  )

  useEffect(
    () => () => {
      timers.current.forEach((timer) => window.clearTimeout(timer))
      timers.current.clear()
    },
    [],
  )

  const value = useMemo(() => ({ notify, dismiss }), [notify, dismiss])

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div aria-label="Notifications" className="toast-region">
        {toasts.map((toast) => (
          <Toast
            key={toast.id}
            onDismiss={() => dismiss(toast.id)}
            type={toast.type}
          >
            {toast.message}
          </Toast>
        ))}
      </div>
    </ToastContext.Provider>
  )
}
