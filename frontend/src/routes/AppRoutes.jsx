import { Navigate, Route, Routes } from 'react-router-dom'
import AdminLayout from '../layouts/AdminLayout'
import CitizenLayout from '../layouts/CitizenLayout'
import CollectorLayout from '../layouts/CollectorLayout'
import PublicLayout from '../layouts/PublicLayout'
import ChangePasswordPage from '../pages/ChangePasswordPage'
import CreateReportPage from '../pages/CreateReportPage'
import DashboardPage from '../pages/DashboardPage'
import ForbiddenPage from '../pages/ForbiddenPage'
import ForgotPasswordPage from '../pages/ForgotPasswordPage'
import LandingPage from '../pages/LandingPage'
import LoginPage from '../pages/LoginPage'
import MyReportsPage from '../pages/MyReportsPage'
import NotFoundPage from '../pages/NotFoundPage'
import ProfilePage from '../pages/ProfilePage'
import RegisterPage from '../pages/RegisterPage'
import ReportDetailPage from '../pages/ReportDetailPage'
import ResetPasswordPage from '../pages/ResetPasswordPage'
import UnauthorizedPage from '../pages/UnauthorizedPage'
import DashboardRedirect from './DashboardRedirect'
import ProtectedRoute from './ProtectedRoute'
import RoleRoute from './RoleRoute'

function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route path="/401" element={<UnauthorizedPage />} />
        <Route path="/403" element={<ForbiddenPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
      <Route element={<ProtectedRoute />}>
        <Route element={<RoleRoute allowedRoles={['CITIZEN']} />}>
          <Route path="/citizen" element={<CitizenLayout />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage role="Citizen" />} />
            <Route path="reports" element={<MyReportsPage />} />
            <Route path="reports/:reportId" element={<ReportDetailPage />} />
            <Route path="reports/new" element={<CreateReportPage />} />
            <Route path="ecopoints" element={<DashboardPage role="Citizen" section="EcoPoints" />} />
            <Route path="profile" element={<ProfilePage />} />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Route>
        <Route element={<RoleRoute allowedRoles={['COLLECTOR']} />}>
          <Route path="/collector" element={<CollectorLayout />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage role="Collector" />} />
            <Route path="tasks" element={<DashboardPage role="Collector" section="Nearby tasks" />} />
            <Route path="earnings" element={<DashboardPage role="Collector" section="My earnings" />} />
            <Route path="profile" element={<ProfilePage />} />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Route>
        <Route element={<RoleRoute allowedRoles={['ADMIN']} />}>
          <Route path="/admin" element={<AdminLayout />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage role="Admin" />} />
            <Route path="reports" element={<DashboardPage role="Admin" section="Reports" />} />
            <Route path="users" element={<DashboardPage role="Admin" section="Users" />} />
            <Route path="analytics" element={<DashboardPage role="Admin" section="Analytics" />} />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Route>
        <Route path="/change-password" element={<ChangePasswordPage />} />
      </Route>
      <Route path="/dashboard" element={<DashboardRedirect />} />
    </Routes>
  )
}

export default AppRoutes
