import { useState } from 'react'
import { Link, Outlet } from 'react-router-dom'
import Button from '../components/Button'

function PublicLayout() {
  const [menuOpen, setMenuOpen] = useState(false)

  return (
    <div className="app-shell">
      <header className="public-header">
        <Link aria-label="EcoLoop home" className="brand" to="/">
          EcoLoop
        </Link>
        <button
          aria-controls="public-navigation"
          aria-expanded={menuOpen}
          aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'}
          className="public-menu-toggle"
          onClick={() => setMenuOpen((open) => !open)}
          type="button"
        >
          <span aria-hidden="true">{menuOpen ? '×' : '☰'}</span>
        </button>
        <nav
          aria-label="Main navigation"
          className={`public-actions${menuOpen ? ' is-open' : ''}`}
          id="public-navigation"
        >
          <Link onClick={() => setMenuOpen(false)} to="/">
            Home
          </Link>
          <Button
            as={Link}
            className="min-h-10 px-4"
            onClick={() => setMenuOpen(false)}
            to="/login"
            variant="secondary"
          >
            Sign in
          </Button>
          <Button
            as={Link}
            className="min-h-10 px-4"
            onClick={() => setMenuOpen(false)}
            to="/register"
          >
            Create account
          </Button>
        </nav>
      </header>
      <Outlet />
    </div>
  )
}

export default PublicLayout
