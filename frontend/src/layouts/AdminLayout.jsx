import RoleLayout from './RoleLayout'

const links = [
  { label: 'Dashboard', to: '/admin/dashboard' },
  { label: 'Reports', to: '/admin/reports' },
  { label: 'Users', to: '/admin/users' },
  { label: 'Analytics', to: '/admin/analytics' },
]

function AdminLayout() {
  return <RoleLayout links={links} role="Admin" />
}

export default AdminLayout
