const styles = {
  error: 'border-red-200 bg-red-50 text-red-800',
  info: 'border-blue-200 bg-blue-50 text-blue-800',
  success: 'border-eco-100 bg-eco-50 text-eco-700',
}

function Toast({ children, className = '', type = 'info' }) {
  return (
    <div
      aria-live={type === 'error' ? 'assertive' : 'polite'}
      className={`rounded-xl border px-4 py-3 text-sm ${styles[type] ?? styles.info} ${className}`}
      role={type === 'error' ? 'alert' : 'status'}
    >
      {children}
    </div>
  )
}

export default Toast
