import RoleLayout from './RoleLayout'

const links = [
  { label: 'Dashboard', to: '/collector/dashboard' },
  { label: 'Nearby tasks', to: '/collector/tasks' },
  { label: 'My earnings', to: '/collector/earnings' },
  { label: 'Profile', to: '/collector/profile' },
]

function CollectorLayout() {
  return <RoleLayout links={links} role="Collector" />
}

export default CollectorLayout
