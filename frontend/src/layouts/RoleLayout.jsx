import { Link, NavLink, Outlet } from 'react-router-dom'
import useAuth from '../hooks/useAuth'

function RoleLayout({ links, role }) {
  const { user } = useAuth()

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
        )}
      </header>
      <main className="role-main">
        <p className="eyebrow">{role} workspace</p>
        <Outlet />
      </main>
    </div>
  )
}

export default RoleLayout
