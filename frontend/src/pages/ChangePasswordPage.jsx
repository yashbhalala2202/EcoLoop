import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Button from '../components/Button'
import Input from '../components/Input'
import { changePassword } from '../api/password'
import useAuth from '../hooks/useAuth'

const passwordPattern = '(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])[\\x21-\\x7E]{12,72}'

function ChangePasswordPage() {
  const { clearSession } = useAuth()
  const navigate = useNavigate()
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    if (newPassword !== confirmPassword) {
      setError('The new passwords do not match.')
      return
    }
    setSubmitting(true)
    try {
      await changePassword(currentPassword, newPassword)
      clearSession()
      navigate('/login', {
        replace: true,
        state: { notice: 'Password updated. Please sign in again.' },
      })
    } catch (requestError) {
      setError(
        requestError.response?.data?.message
          || 'Your password could not be changed. Please try again.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="mx-auto w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
        <p className="eyebrow">Account security</p>
        <h1 className="mt-2 text-3xl font-bold tracking-tight">Change password</h1>
        <p className="muted-copy mt-3 text-sm">
          Confirm your current password before choosing a new one.
        </p>
        {error && (
          <p className="mt-5 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
            {error}
          </p>
        )}
        <form className="mt-6 grid gap-5" onSubmit={handleSubmit}>
          <Input
            autoComplete="current-password"
            label="Current password"
            maxLength={72}
            onChange={(event) => setCurrentPassword(event.target.value)}
            required
            type="password"
            value={currentPassword}
          />
          <Input
            autoComplete="new-password"
            label="New password"
            maxLength={72}
            minLength={12}
            onChange={(event) => setNewPassword(event.target.value)}
            pattern={passwordPattern}
            required
            type="password"
            value={newPassword}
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
            {submitting ? 'Updating password…' : 'Change password'}
          </Button>
        </form>
        <p className="mt-6 text-center text-sm text-slate-600">
          <Link className="font-semibold text-eco-700 underline" to="/dashboard">
            Return to your dashboard
          </Link>
        </p>
      </section>
    </main>
  )
}

export default ChangePasswordPage
