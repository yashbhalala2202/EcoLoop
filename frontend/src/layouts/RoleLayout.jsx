import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import useAuth from '../hooks/useAuth'
import useToast from '../hooks/useToast'

function RoleLayout({ links, role }) {
  const { user, logout } = useAuth()
  const { notify } = useToast()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const profileLink = links.find((link) => link.to.endsWith('/profile'))

  function closeMenu() {
    setMenuOpen(false)
  }

  async function handleLogout() {
    try {
      await logout()
      notify('You have been signed out.', 'success')
    } catch {
      notify('You were signed out locally, but the server could not be reached.', 'warning')
    } finally {
      navigate('/login', { replace: true })
    }
  }

  const avatar = user?.avatarUrl ? (
    <img alt="" src={user.avatarUrl} />
  ) : (
    <span aria-hidden="true">
      {(user?.fullName ?? user?.email ?? role).charAt(0).toUpperCase()}
    </span>
  )

  return (
    <div className="role-layout">
      <header className="role-header">
        <div className="role-header-brand">
          <button
            aria-controls="role-sidebar"
            aria-expanded={menuOpen}
            aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'}
            className="role-menu-toggle"
            onClick={() => setMenuOpen((open) => !open)}
            type="button"
          >
            <span aria-hidden="true">{menuOpen ? '×' : '☰'}</span>
          </button>
          <Link className="brand" onClick={closeMenu} to="/">
            EcoLoop
          </Link>
        </div>

        <div className="role-account">
          {profileLink ? (
            <Link
              aria-label="Open profile"
              className="role-avatar"
              onClick={closeMenu}
              to={profileLink.to}
            >
              {avatar}
            </Link>
          ) : (
            <span aria-hidden="true" className="role-avatar">
              {avatar}
            </span>
          )}
          <div className="role-account-details">
            <span className="role-account-name">
              {user?.fullName ?? user?.email ?? role}
            </span>
            <span className="role-account-role">{role} account</span>
          </div>
          <button
            className="role-signout"
            onClick={handleLogout}
            type="button"
          >
            Sign out
          </button>
        </div>
      </header>

      <div className="role-layout-body">
        {menuOpen && (
          <button
            aria-label="Close navigation menu"
            className="role-nav-backdrop"
            onClick={closeMenu}
            type="button"
          />
        )}
        <aside
          className={`role-sidebar${menuOpen ? ' is-open' : ''}`}
          id="role-sidebar"
        >
          <p className="role-sidebar-heading">{role} workspace</p>
          <nav aria-label={`${role} navigation`} className="role-sidebar-nav">
            {links.map((link) => (
              <NavLink
                className={({ isActive }) =>
                  `role-nav-link${isActive ? ' is-active' : ''}`
                }
                key={link.to}
                onClick={closeMenu}
                to={link.to}
              >
                {link.label}
              </NavLink>
            ))}
          </nav>
        </aside>

        <main className="role-main">
          <p className="eyebrow">{role} workspace</p>
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default RoleLayout
