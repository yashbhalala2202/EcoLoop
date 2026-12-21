import { Link, useLocation } from 'react-router-dom'
import Button from '../components/Button'

function UnauthorizedPage() {
  const location = useLocation()
  const state = location.state?.from ? { from: location.state.from } : undefined

  return (
    <main className="page-content not-found">
      <p className="eyebrow">401 · Sign in required</p>
      <h1>You need to sign in</h1>
      <p className="muted-copy">
        Sign in to your EcoLoop account to continue to the page you requested.
      </p>
      <Button as={Link} className="mt-4" state={state} to="/login">
        Sign in
      </Button>
    </main>
  )
}

export default UnauthorizedPage
