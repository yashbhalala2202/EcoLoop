import { Component } from 'react'

class GlobalErrorBoundary extends Component {
  state = { hasError: false }

  static getDerivedStateFromError() {
    return { hasError: true }
  }

  componentDidCatch(error, info) {
    console.error('Unhandled application rendering error.', error, info)
  }

  render() {
    if (this.state.hasError) {
      return (
        <main className="page-content error-boundary">
          <p className="eyebrow">Something went wrong</p>
          <h1>EcoLoop could not display this page.</h1>
          <p className="muted-copy">
            The error has been recorded. Reload the page to try again.
          </p>
          <button
            className="error-boundary-retry"
            onClick={() => window.location.reload()}
            type="button"
          >
            Reload page
          </button>
        </main>
      )
    }

    return this.props.children
  }
}

export default GlobalErrorBoundary
