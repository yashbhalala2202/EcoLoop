const styles = {
  error: 'border-red-200 bg-red-50 text-red-800',
  info: 'border-blue-200 bg-blue-50 text-blue-800',
  success: 'border-eco-100 bg-eco-50 text-eco-700',
  warning: 'border-amber-200 bg-amber-50 text-amber-900',
}

function Toast({ children, className = '', onDismiss, type = 'info' }) {
  return (
    <div
      aria-live={type === 'error' ? 'assertive' : 'polite'}
      className={`flex items-start justify-between gap-4 rounded-xl border px-4 py-3 text-sm shadow-lg ${styles[type] ?? styles.info} ${className}`}
      role={type === 'error' ? 'alert' : 'status'}
    >
      <span>{children}</span>
      {onDismiss && (
        <button
          aria-label="Dismiss notification"
          className="shrink-0 rounded px-1 font-bold hover:bg-black/5 focus-visible:outline focus-visible:outline-2"
          onClick={onDismiss}
          type="button"
        >
          ×
        </button>
      )}
    </div>
  )
}

export default Toast
