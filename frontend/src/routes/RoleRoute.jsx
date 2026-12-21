import { Navigate, Outlet } from 'react-router-dom'
import useAuth from '../hooks/useAuth'

function RoleRoute({ allowedRoles }) {
  const { user } = useAuth()

  if (!allowedRoles.includes(user?.role)) {
    return <Navigate replace to="/403" />
  }

  return <Outlet />
}

export default RoleRoute
