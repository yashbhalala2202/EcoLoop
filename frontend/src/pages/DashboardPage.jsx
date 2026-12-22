import Card from '../components/Card'
import Button from '../components/Button'
import { Link } from 'react-router-dom'

const dashboardContent = {
  Citizen: {
    description: 'Track your reports and the impact you make in your community.',
    metrics: ['Reports submitted', 'EcoPoints balance', 'Cleanups verified'],
    activityTitle: 'Your recent reports',
    emptyMessage: 'Your report activity will appear here when you submit a report.',
  },
  Collector: {
    description: 'Keep an eye on nearby work, active tasks, and your earnings.',
    metrics: ['Nearby tasks', 'Tasks completed', 'Earnings this month'],
    activityTitle: 'Your task activity',
    emptyMessage: 'Your task activity will appear here when tasks are available.',
  },
  Admin: {
    description: 'Monitor community reports and keep EcoLoop operations moving.',
    metrics: ['Open reports', 'Active users', 'Collectors to review'],
    activityTitle: 'Recent platform activity',
    emptyMessage: 'Platform activity will appear here as the admin tools are added.',
  },
}

function DashboardPage({ role, section }) {
  const title = section ?? `${role} dashboard`
  const content = dashboardContent[role] ?? dashboardContent.Citizen

  return (
    <>
      <div className="dashboard-heading">
        <div>
          <h1>{title}</h1>
          <p className="muted-copy">{content.description}</p>
        </div>
        <div className="flex flex-wrap items-center gap-3">
          {role === 'Citizen' && (
            <Button as={Link} to="/citizen/reports/new">
              Report waste
            </Button>
          )}
          <span className="dashboard-status">Dashboard preview</span>
        </div>
      </div>

      <section
        aria-label={`${role} dashboard summary`}
        className="dashboard-summary-grid"
      >
        {content.metrics.map((metric) => (
          <Card className="dashboard-summary-card" key={metric}>
            <p className="dashboard-summary-label">{metric}</p>
            <p className="dashboard-summary-value" aria-label={`${metric}: not available yet`}>
              —
            </p>
            <span className="dashboard-summary-note">Available as features roll out</span>
          </Card>
        ))}
      </section>

      <Card className="dashboard-activity-card" title={content.activityTitle}>
        <p className="dashboard-empty-state">{content.emptyMessage}</p>
      </Card>
    </>
  )
}

export default DashboardPage
