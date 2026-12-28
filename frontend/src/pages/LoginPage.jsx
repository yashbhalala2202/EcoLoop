import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import Button from '../components/Button'
import Input from '../components/Input'
import useAuth from '../hooks/useAuth'

const dashboardByRole = {
  CITIZEN: '/citizen/dashboard',
  COLLECTOR: '/collector/dashboard',
  ADMIN: '/admin/dashboard',
}

function dashboardPath(role) {
  return dashboardByRole[role] ?? '/401'
}

function LoginPage() {
  const { login, user, loading, error: sessionError, setError } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (user && !loading) navigate(dashboardPath(user.role), { replace: true })
  }, [loading, navigate, user])

  async function handleSubmit(event) {
    event.preventDefault()
    setSubmitting(true)
    setFormError('')
    setError('')
    try {
      const user = await login({ email, password })
      navigate(location.state?.from?.pathname || dashboardPath(user.role), { replace: true })
    } catch (requestError) {
      setFormError(
        requestError.response?.data?.message || 'Sign in failed. Check your details and try again.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="mx-auto w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
        <p className="eyebrow">Welcome back</p>
        <h1 className="mt-2 text-3xl font-bold tracking-tight">Sign in to EcoLoop</h1>
        <p className="muted-copy mt-3 text-sm">Use your EcoLoop account.</p>
        {location.state?.notice && (
          <p className="mt-5 rounded-xl bg-eco-50 p-3 text-sm text-eco-700" role="status">
            {location.state.notice}
          </p>
        )}
        {(formError || sessionError) && (
          <p className="mt-5 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
            {formError || sessionError}
          </p>
        )}
        <form className="mt-6 grid gap-5" onSubmit={handleSubmit}>
          <Input
            autoComplete="email"
            label="Email"
            onChange={(event) => setEmail(event.target.value)}
            required
            type="email"
            value={email}
          />
          <Input
            autoComplete="current-password"
            label="Password"
            onChange={(event) => setPassword(event.target.value)}
            required
            type="password"
            value={password}
          />
          <Button className="w-full" disabled={submitting} type="submit">
            {submitting ? 'Signing in…' : 'Sign in'}
          </Button>
        </form>
        <p className="mt-6 text-center text-sm text-slate-600">
          New to EcoLoop?{' '}
          <Link
            className="font-semibold text-eco-700 underline"
            state={location.state}
            to="/register"
          >
            Create an account
          </Link>
        </p>
        <p className="mt-3 text-center text-sm">
          <Link className="font-semibold text-eco-700 underline" to="/forgot-password">
            Forgot your password?
          </Link>
        </p>
      </section>
    </main>
  )
}

export default LoginPage
