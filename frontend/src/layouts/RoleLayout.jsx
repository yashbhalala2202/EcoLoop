import { Link, NavLink, Outlet } from 'react-router-dom'
import useAuth from '../hooks/useAuth'

function RoleLayout({ links, role }) {
  const { user } = useAuth()

  function closeMenu() {
    setMenuOpen(false)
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
