import RoleLayout from './RoleLayout'

const links = [
  { label: 'Dashboard', to: '/citizen/dashboard' },
  { label: 'My reports', to: '/citizen/reports' },
  { label: 'EcoPoints', to: '/citizen/ecopoints' },
  { label: 'Profile', to: '/citizen/profile' },
]

function CitizenLayout() {
  return <RoleLayout links={links} role="Citizen" />
}

export default CitizenLayout
