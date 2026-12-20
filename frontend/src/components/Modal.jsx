import { useId } from 'react'
import Button from './Button'

function Modal({ children, onClose, open, title }) {
  const titleId = useId()

  if (!open) return null

  return (
    <div
      className="fixed inset-0 z-50 grid place-items-center bg-slate-950/50 p-4"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose?.()
      }}
    >
      <section
        aria-labelledby={titleId}
        aria-modal="true"
        className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl"
        role="dialog"
      >
        <div className="mb-4 flex items-start justify-between gap-4">
          <h2 className="text-xl font-bold text-slate-900" id={titleId}>
            {title}
          </h2>
          <Button
            aria-label="Close dialog"
            className="min-h-9 px-3"
            onClick={onClose}
            variant="plain"
          >
            Close
          </Button>
        </div>
        {children}
      </section>
    </div>
  )
}

export default Modal
