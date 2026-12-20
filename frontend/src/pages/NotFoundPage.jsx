import { Link } from 'react-router-dom'

function NotFoundPage() {
  return (
    <main className="page-content not-found">
      <p className="eyebrow">404</p>
      <h1>Page not found</h1>
      <p className="muted-copy">The page you requested does not exist.</p>
      <Link className="font-semibold text-eco-700 underline" to="/">
        Return to EcoLoop
      </Link>
    </main>
  )
}

export default NotFoundPage
