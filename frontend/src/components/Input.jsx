import { useId } from 'react'

function Input({ className = '', error, id, label, ...props }) {
  const generatedId = useId()
  const inputId = id ?? generatedId
  const errorId = `${inputId}-error`

  return (
    <div className="grid gap-1.5">
      {label && (
        <label className="text-sm font-semibold text-slate-700" htmlFor={inputId}>
          {label}
        </label>
      )}
      <input
        aria-describedby={error ? errorId : undefined}
        aria-invalid={Boolean(error)}
        className={`min-h-11 rounded-xl border border-slate-300 bg-white px-3.5 text-slate-900 outline-none transition placeholder:text-slate-400 focus:border-eco-600 focus:ring-2 focus:ring-eco-100 ${error ? 'border-red-500 focus:border-red-500 focus:ring-red-100' : ''} ${className}`}
        id={inputId}
        {...props}
      />
      {error && (
        <p className="text-sm text-red-700" id={errorId}>
          {error}
        </p>
      )}
    </div>
  )
}

export default Input
