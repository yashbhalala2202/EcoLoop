import { Link } from 'react-router-dom'
import Button from '../components/Button'

function LandingPage() {
  return (
    <main className="page-content">
      <section className="hero">
        <p className="eyebrow">Cleaner neighborhoods, together</p>
        <h1>Make every cleanup count.</h1>
        <p className="hero-copy">
          EcoLoop connects communities with local waste collectors to make
          reporting, cleanup, and progress easier to follow.
        </p>
        <div className="hero-actions">
          <Button as={Link} to="/citizen">
            Explore citizen view
          </Button>
          <Button as={Link} to="/collector" variant="secondary">
            Explore collector view
          </Button>
        </div>
      </section>
    </main>
  )
}

export default LandingPage
