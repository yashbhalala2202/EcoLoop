import { useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import Button from '../components/Button'
import Input from '../components/Input'
import { resetPassword } from '../api/password'
import useAuth from '../hooks/useAuth'

const passwordPattern = '(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])[\\x21-\\x7E]{12,72}'

function ResetPasswordPage() {
  const { clearSession } = useAuth()
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token') ?? ''
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [submitted, setSubmitted] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    if (password !== confirmPassword) {
      setError('The passwords do not match.')
      return
    }
    setSubmitting(true)
    try {
      await resetPassword(token, password)
      clearSession()
      setSubmitted(true)
    } catch (requestError) {
      setError(
        requestError.response?.data?.message
          || 'The reset link could not be used. Request a new link and try again.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="mx-auto w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
        <p className="eyebrow">Account recovery</p>
        <h1 className="mt-2 text-3xl font-bold tracking-tight">Set a new password</h1>
        {submitted ? (
          <p className="muted-copy mt-5" role="status">
            Your password has been updated.{' '}
            <Link className="font-semibold text-eco-700 underline" to="/login">
              Sign in
            </Link>
            .
          </p>
        ) : !token ? (
          <p className="mt-5 text-sm text-red-800" role="alert">
            This reset link is incomplete.{' '}
            <Link className="font-semibold underline" to="/forgot-password">
              Request a new one
            </Link>
            .
          </p>
        ) : (
          <>
            <p className="muted-copy mt-3 text-sm">
              Choose a strong password that you have not used for this account.
            </p>
            {error && (
              <p className="mt-5 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
                {error}
              </p>
            )}
            <form className="mt-6 grid gap-5" onSubmit={handleSubmit}>
              <Input
                autoComplete="new-password"
                label="New password"
                maxLength={72}
                minLength={12}
                onChange={(event) => setPassword(event.target.value)}
                pattern={passwordPattern}
                required
                type="password"
                value={password}
              />
              <Input
                autoComplete="new-password"
                label="Confirm new password"
                maxLength={72}
                minLength={12}
                onChange={(event) => setConfirmPassword(event.target.value)}
                required
                type="password"
                value={confirmPassword}
              />
              <p className="-mt-2 text-xs leading-relaxed text-slate-600">
                Use 12–72 printable characters, including an uppercase letter, lowercase letter,
                number, and symbol.
              </p>
              <Button className="w-full" disabled={submitting} type="submit">
                {submitting ? 'Updating password…' : 'Update password'}
              </Button>
            </form>
          </>
        )}
      </section>
    </main>
  )
}

export default ResetPasswordPage
