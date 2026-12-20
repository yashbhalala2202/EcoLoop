const variants = {
  primary: 'bg-eco-600 text-white hover:bg-eco-700 focus-visible:outline-eco-600',
  secondary:
    'border border-eco-600 bg-white text-eco-700 hover:bg-eco-50 focus-visible:outline-eco-600',
  plain:
    'text-slate-700 hover:bg-slate-100 focus-visible:outline-slate-500',
}

function Button({
  as: Component = 'button',
  children,
  className = '',
  type = 'button',
  variant = 'primary',
  ...props
}) {
  return (
    <Component
      className={`inline-flex min-h-11 items-center justify-center rounded-xl px-5 py-2.5 text-sm font-semibold transition focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 disabled:cursor-not-allowed disabled:opacity-50 ${variants[variant] ?? variants.primary} ${className}`}
      {...(Component === 'button' ? { type } : {})}
      {...props}
    >
      {children}
    </Component>
  )
}

export default Button
