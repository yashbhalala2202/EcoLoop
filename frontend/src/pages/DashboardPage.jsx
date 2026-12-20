import Card from '../components/Card'

function DashboardPage({ role, section }) {
  const title = section ?? `${role} dashboard`

  return (
    <>
      <h1>{title}</h1>
      <p className="muted-copy">
        Your EcoLoop {role.toLowerCase()} workspace is ready. Feature content
        will appear here as the project develops.
      </p>
      <Card className="dashboard-card" title="Getting started">
        <p className="muted-copy">
          This is a placeholder for the {role.toLowerCase()} experience.
        </p>
      </Card>
    </>
  )
}

export default DashboardPage
