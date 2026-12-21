import { Navigate, Route, Routes } from 'react-router-dom'
import AdminLayout from '../layouts/AdminLayout'
import CitizenLayout from '../layouts/CitizenLayout'
import CollectorLayout from '../layouts/CollectorLayout'
import PublicLayout from '../layouts/PublicLayout'
import ChangePasswordPage from '../pages/ChangePasswordPage'
import DashboardPage from '../pages/DashboardPage'
import ForbiddenPage from '../pages/ForbiddenPage'
import ForgotPasswordPage from '../pages/ForgotPasswordPage'
import LandingPage from '../pages/LandingPage'
import LoginPage from '../pages/LoginPage'
import NotFoundPage from '../pages/NotFoundPage'
import ProfilePage from '../pages/ProfilePage'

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
      <Route path="/citizen" element={<CitizenLayout />}>
        <Route index element={<DashboardPage role="Citizen" />} />
        <Route path="dashboard" element={<DashboardPage role="Citizen" />} />
        <Route path="reports" element={<DashboardPage role="Citizen" section="My reports" />} />
        <Route path="ecopoints" element={<DashboardPage role="Citizen" section="EcoPoints" />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
      <Route path="/collector" element={<CollectorLayout />}>
        <Route index element={<DashboardPage role="Collector" />} />
        <Route path="dashboard" element={<DashboardPage role="Collector" />} />
        <Route path="tasks" element={<DashboardPage role="Collector" section="Nearby tasks" />} />
        <Route path="earnings" element={<DashboardPage role="Collector" section="My earnings" />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage role="Admin" />} />
        <Route path="dashboard" element={<DashboardPage role="Admin" />} />
        <Route path="reports" element={<DashboardPage role="Admin" section="Reports" />} />
        <Route path="users" element={<DashboardPage role="Admin" section="Users" />} />
        <Route path="analytics" element={<DashboardPage role="Admin" section="Analytics" />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
      <Route path="/dashboard" element={<DashboardRedirect />} />
    </Routes>
  )
}

export default AppRoutes
