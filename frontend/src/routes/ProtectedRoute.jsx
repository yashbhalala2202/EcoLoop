import { Navigate, Outlet, useLocation } from 'react-router-dom'
import Loader from '../components/Loader'
import useAuth from '../hooks/useAuth'

function ProtectedRoute() {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <main className="page-content">
        <Loader label="Checking your session" />
      </main>
    )
  }

  if (!user) {
    return <Navigate replace state={{ from: location }} to="/401" />
  }

  return <Outlet />
}

export default ProtectedRoute
