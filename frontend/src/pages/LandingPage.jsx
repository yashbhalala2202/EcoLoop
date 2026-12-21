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
          <Button as={Link} to="/register">
            Join EcoLoop
          </Button>
          <Button as={Link} to="/login" variant="secondary">
            Sign in
          </Button>
        </div>
      </section>
      <section aria-labelledby="how-it-works" className="landing-features">
        <div className="landing-section-heading">
          <p className="eyebrow">Built for local action</p>
          <h2 id="how-it-works">A clearer path from report to cleanup.</h2>
        </div>
        <div className="landing-feature-grid">
          <article className="landing-feature-card">
            <span aria-hidden="true" className="landing-feature-number">01</span>
            <h3>Report waste</h3>
            <p>Share a location and details so your community can respond.</p>
          </article>
          <article className="landing-feature-card">
            <span aria-hidden="true" className="landing-feature-number">02</span>
            <h3>Coordinate a cleanup</h3>
            <p>Connect reports with local collectors and track the next steps.</p>
          </article>
          <article className="landing-feature-card">
            <span aria-hidden="true" className="landing-feature-number">03</span>
            <h3>See the impact</h3>
            <p>Follow progress and celebrate cleaner neighborhoods together.</p>
          </article>
        </div>
      </section>
    </main>
  )
}

export default LandingPage
