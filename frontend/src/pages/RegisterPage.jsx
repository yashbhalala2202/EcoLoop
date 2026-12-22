import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Button from '../components/Button'
import Input from '../components/Input'
import useAuth from '../hooks/useAuth'

function RegisterPage() {
  const { register, user, loading, error: sessionError, setError } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    role: 'CITIZEN',
  })
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (user && !loading) {
      navigate(user.role === 'COLLECTOR' ? '/collector/dashboard' : '/citizen/dashboard', {
        replace: true,
      })
    }
  }, [loading, navigate, user])

  function updateField(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSubmitting(true)
    setFormError('')
    setError('')
    try {
      const user = await register(form)
      navigate(
        user.role === 'COLLECTOR' ? '/collector/dashboard' : '/citizen/dashboard',
        { replace: true },
      )
    } catch (requestError) {
      setFormError(
        requestError.response?.data?.message || 'Account creation failed. Please try again.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="mx-auto w-full max-w-lg rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
        <p className="eyebrow">Join your community</p>
        <h1 className="mt-2 text-3xl font-bold tracking-tight">Create an account</h1>
        <p className="muted-copy mt-3 text-sm">
          Register as a citizen or a collector. Collector profiles can be completed after sign-up.
        </p>
        {(formError || sessionError) && (
          <p className="mt-5 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
            {formError || sessionError}
          </p>
        )}
        <form className="mt-6 grid gap-5" onSubmit={handleSubmit}>
          <Input
            autoComplete="name"
            label="Full name"
            maxLength={120}
            name="fullName"
            onChange={updateField}
            required
            value={form.fullName}
          />
          <Input
            autoComplete="email"
            label="Email"
            maxLength={254}
            name="email"
            onChange={updateField}
            required
            type="email"
            value={form.email}
          />
          <Input
            autoComplete="tel"
            label="Phone number (include country code if needed)"
            maxLength={16}
            name="phone"
            onChange={updateField}
            pattern="^\+?[1-9]\d{7,14}$"
            placeholder="+919876543210"
            required
            type="tel"
            value={form.phone}
          />
          <Input
            autoComplete="new-password"
            label="Password"
            maxLength={72}
            minLength={12}
            name="password"
            onChange={updateField}
            pattern="(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9\s])[\x21-\x7E]{12,72}"
            required
            type="password"
            value={form.password}
          />
          <div className="grid gap-1.5">
            <label className="text-sm font-semibold text-slate-700" htmlFor="role">
              Account type
            </label>
            <select
              className="min-h-11 rounded-xl border border-slate-300 bg-white px-3.5 text-slate-900 focus:border-eco-600 focus:outline-none focus:ring-2 focus:ring-eco-100"
              id="role"
              name="role"
              onChange={updateField}
              value={form.role}
            >
              <option value="CITIZEN">Citizen</option>
              <option value="COLLECTOR">Waste collector</option>
            </select>
          </div>
          <p className="-mt-2 text-xs leading-relaxed text-slate-600">
            Use 12–72 printable characters, including an uppercase letter, lowercase letter, number,
            and symbol.
          </p>
          <Button className="w-full" disabled={submitting} type="submit">
            {submitting ? 'Creating account…' : 'Create account'}
          </Button>
        </form>
        <p className="mt-6 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link className="font-semibold text-eco-700 underline" to="/login">
            Sign in
          </Link>
        </p>
      </section>
    </main>
  )
}

export default RegisterPage
