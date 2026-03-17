import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import Layout          from './components/layout/Layout'
import LoginPage       from './pages/LoginPage'
import DashboardPage   from './pages/DashboardPage'
import StudentsPage    from './pages/StudentsPage'
import AdmissionsPage  from './pages/AdmissionsPage'
import TeachersPage    from './pages/TeachersPage'
import StaffPage       from './pages/StaffPage'
import AttendancePage  from './pages/AttendancePage'
import FeesPage        from './pages/FeesPage'
import AccountsPage    from './pages/AccountsPage'
import SalaryPage      from './pages/SalaryPage'
import TransportPage   from './pages/TransportPage'
import NotificationsPage from './pages/NotificationsPage'
import LeavesPage      from './pages/LeavesPage'
import AiAssistantPage from './pages/AiAssistantPage'
import ReportsPage     from './pages/ReportsPage'
import ProfilePage     from './pages/ProfilePage'

function Spinner() {
  return (
    <div className="h-screen flex flex-col items-center justify-center bg-slate-50 gap-4">
      <div className="w-10 h-10 border-2 border-primary-600 border-t-transparent rounded-full animate-spin" />
      <p className="text-sm text-slate-400 font-sans">Loading SchoolERP...</p>
    </div>
  )
}

function ProtectedRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <Spinner />
  if (!user)   return <Navigate to="/login" replace />
  return children
}

function PublicRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <Spinner />
  if (user)    return <Navigate to="/" replace />
  return children
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<PublicRoute><LoginPage /></PublicRoute>} />

      <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route index              element={<DashboardPage />} />
        <Route path="admissions"  element={<AdmissionsPage />} />
        <Route path="students"    element={<StudentsPage />} />
        <Route path="teachers"    element={<TeachersPage />} />
        <Route path="staff"       element={<StaffPage />} />
        <Route path="attendance"  element={<AttendancePage />} />
        <Route path="fees"        element={<FeesPage />} />
        <Route path="accounts"    element={<AccountsPage />} />
        <Route path="salary"      element={<SalaryPage />} />
        <Route path="transport"   element={<TransportPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
        <Route path="leaves"      element={<LeavesPage />} />
        <Route path="ai"          element={<AiAssistantPage />} />
        <Route path="reports"     element={<ReportsPage />} />
        <Route path="profile"     element={<ProfilePage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AppRoutes />
    </AuthProvider>
  )
}
