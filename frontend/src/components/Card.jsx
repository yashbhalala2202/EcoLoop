function Card({ children, className = '', title }) {
  return (
    <section
      className={`rounded-2xl border border-slate-200 bg-white p-5 shadow-sm ${className}`}
    >
      {title && (
        <h2 className="mb-2 text-lg font-bold text-slate-900">{title}</h2>
      )}
      {children}
    </section>
  )
}

export default Card
