import { Link } from 'react-router-dom'
import Button from '../components/Button'
import useAuth from '../hooks/useAuth'

function ForbiddenPage() {
  const { user } = useAuth()
  const dashboardByRole = {
    CITIZEN: '/citizen/dashboard',
    COLLECTOR: '/collector/dashboard',
    ADMIN: '/admin/dashboard',
  }

  return (
    <main className="page-content not-found">
      <p className="eyebrow">403 · Access denied</p>
      <h1>You don’t have permission to view this page</h1>
      <p className="muted-copy">
        This area is restricted to a different EcoLoop role.
      </p>
      <Button
        as={Link}
        className="mt-4"
        to={dashboardByRole[user?.role] ?? '/'}
      >
        Return to your dashboard
      </Button>
    </main>
  )
}

export default ForbiddenPage
