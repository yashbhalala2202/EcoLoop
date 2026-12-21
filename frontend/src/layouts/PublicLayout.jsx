import { Link, Outlet } from 'react-router-dom'
import Button from '../components/Button'

function PublicLayout() {
  return (
    <div className="app-shell">
      <header className="public-header">
        <Link aria-label="EcoLoop home" className="brand" to="/">
          EcoLoop
        </Link>
        <nav aria-label="Role previews" className="public-actions">
          <Link className="text-sm font-semibold text-slate-600" to="/citizen">
            Citizen
          </Link>
          <Link className="text-sm font-semibold text-slate-600" to="/collector">
            Collector
          </Link>
          <Link className="text-sm font-semibold text-slate-600" to="/admin">
            Admin
          </Link>
          <Button as={Link} className="min-h-10 px-4" to="/login" variant="secondary">
            Sign in
          </Button>
          <Button as={Link} className="min-h-10 px-4" to="/register">
            Create account
          </Button>
        </nav>
      </header>
      <Outlet />
    </div>
  )
}

export default PublicLayout
