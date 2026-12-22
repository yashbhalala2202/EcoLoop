import { useState } from 'react'
import { Link } from 'react-router-dom'
import Button from '../components/Button'
import Input from '../components/Input'
import { requestPasswordReset } from '../api/password'

function ForgotPasswordPage() {
  const [email, setEmail] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [submitted, setSubmitted] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    try {
      await requestPasswordReset(email)
      setSubmitted(true)
    } catch (requestError) {
      setError(
        requestError.response?.data?.message
          || 'We could not process your request. Please try again later.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="mx-auto w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
        <p className="eyebrow">Account recovery</p>
        <h1 className="mt-2 text-3xl font-bold tracking-tight">Forgot your password?</h1>
        {submitted ? (
          <div className="mt-5 grid gap-4">
            <p className="muted-copy" role="status">
              If an account exists for that email, password reset instructions will be provided.
              In local development, check the backend log for the reset link.
            </p>
            <Link className="font-semibold text-eco-700 underline" to="/login">
              Return to sign in
            </Link>
          </div>
        ) : (
          <>
            <p className="muted-copy mt-3 text-sm">
              Enter the email address associated with your EcoLoop account.
            </p>
            {error && (
              <p className="mt-5 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
                {error}
              </p>
            )}
            <form className="mt-6 grid gap-5" onSubmit={handleSubmit}>
              <Input
                autoComplete="email"
                label="Email"
                maxLength={254}
                onChange={(event) => setEmail(event.target.value)}
                required
                type="email"
                value={email}
              />
              <Button className="w-full" disabled={submitting} type="submit">
                {submitting ? 'Submitting…' : 'Send reset instructions'}
              </Button>
            </form>
            <p className="mt-6 text-center text-sm text-slate-600">
              Remembered it?{' '}
              <Link className="font-semibold text-eco-700 underline" to="/login">
                Sign in
              </Link>
            </p>
          </>
        )}
      </section>
    </main>
  )
}

export default ForgotPasswordPage
