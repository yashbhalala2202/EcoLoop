import { Navigate } from 'react-router-dom'
import Loader from '../components/Loader'
import useAuth from '../hooks/useAuth'

const dashboardByRole = {
  CITIZEN: '/citizen/dashboard',
  COLLECTOR: '/collector/dashboard',
  ADMIN: '/admin/dashboard',
}

function DashboardRedirect() {
  const { user, loading } = useAuth()

  if (loading) {
    return (
      <main className="page-content">
        <Loader label="Opening your dashboard" />
      </main>
    )
  }

  return <Navigate replace to={dashboardByRole[user?.role] ?? '/401'} />
}

export default DashboardRedirect
