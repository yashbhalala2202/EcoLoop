import { Link, NavLink, Outlet } from 'react-router-dom'

function RoleLayout({ links, role }) {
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
      </header>
      <main className="role-main">
        <p className="eyebrow">{role} workspace</p>
        <Outlet />
      </main>
    </div>
  )
}

export default RoleLayout
