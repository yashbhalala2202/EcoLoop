function Loader({ label = 'Loading', className = '' }) {
  return (
    <div
      aria-label={label}
      className={`inline-flex items-center gap-3 text-sm text-slate-600 ${className}`}
      role="status"
    >
      <span
        aria-hidden="true"
        className="size-5 animate-spin rounded-full border-2 border-eco-100 border-t-eco-600"
      />
      <span>{label}…</span>
    </div>
  )
}

export default Loader
