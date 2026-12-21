import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import useAuth from '../hooks/useAuth'
import Button from '../components/Button'

function RoleLayout({ links, role }) {
  const { user, logout } = useAuth()
  const [loggingOut, setLoggingOut] = useState(false)
  const [logoutError, setLogoutError] = useState('')
  const navigate = useNavigate()

  async function handleLogout() {
    setLoggingOut(true)
    setLogoutError('')
    try {
      await logout()
      navigate('/', { replace: true })
    } catch {
      setLogoutError('Your local session was cleared, but the server could not confirm sign-out.')
    } finally {
      setLoggingOut(false)
    }
  }

  return (
    <div className="role-layout">
      <header className="role-header">
        <Link className="brand" to="/">
          EcoLoop
        </Link>
        <nav aria-label={`${role} navigation`}>
          {links.map((link) => (
            <NavLink key={link.to} to={link.to}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        {user && (
          <div className="flex items-center gap-2 text-sm font-medium text-slate-700">
            {user.avatarUrl ? (
              <img
                alt=""
                className="size-9 rounded-full border border-slate-200 object-cover"
                src={user.avatarUrl}
              />
            ) : (
              <span
                aria-hidden="true"
                className="grid size-9 place-items-center rounded-full bg-eco-100 font-bold text-eco-700"
              >
                {user.fullName?.charAt(0).toUpperCase()}
              </span>
            )}
            <span>{user.fullName}</span>
            <Button
              className="min-h-9 px-3"
              disabled={loggingOut}
              onClick={handleLogout}
              variant="plain"
            >
              {loggingOut ? 'Signing out…' : 'Sign out'}
            </Button>
          </div>
        )}
      </header>
      <main className="role-main">
        <p className="eyebrow">{role} workspace</p>
        {logoutError && (
          <p className="my-4 rounded-xl bg-red-50 p-3 text-sm text-red-800" role="alert">
            {logoutError}
          </p>
        )}
        <Outlet />
      </main>
    </div>
  )
}

export default RoleLayout
