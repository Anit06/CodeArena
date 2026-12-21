import { useEffect, useState } from 'react'
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import { getHealth } from './services/api'
import { LoginPage, RegisterPage } from './pages/AuthPages'
import DashboardPage from './pages/DashboardPage'
import ProblemFormPage from './pages/ProblemFormPage'
import { AdminProblemListPage, ProblemDetailsPage, ProblemListPage } from './pages/ProblemPages'
import MySubmissionsPage from './pages/MySubmissionsPage'
import ContestFormPage from './pages/ContestFormPage'
import { AdminContestListPage, ContestDetailsPage, ContestListingPage, MyContestsPage } from './pages/ContestPages'
import LeaderboardPage from './pages/LeaderboardPage'
import AdminAnalyticsPage from './pages/AdminAnalyticsPage'

function StatusPage() {
  const [health, setHealth] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getHealth().then(setHealth).catch(() => setError('API is unreachable. Start the backend and try again.'))
  }, [])

  return <main className="container py-5"><div className="row justify-content-center"><div className="col-lg-8">
    <div className="d-flex justify-content-between align-items-center"><p className="text-primary fw-semibold mb-2">CODEARENA · DEVELOPER CONSOLE</p><div className="d-flex gap-2"><Link className="btn btn-outline-primary btn-sm" to="/login">Sign in</Link><Link className="btn btn-primary btn-sm" to="/register">Create account</Link></div></div>
    <h1 className="display-5 fw-bold mb-3">Project status</h1>
    <p className="lead text-secondary">Your contest platform foundation is ready for development.</p>
    <Link className="btn btn-primary mt-3" to="/problems">Browse coding problems</Link>
    <div className="card shadow-sm mt-4"><div className="card-body p-4">
      <h2 className="h5">Service health</h2>
      {error ? <div className="alert alert-warning mb-0">{error}</div> : health ? <div className="d-flex flex-wrap gap-3 mt-3">
        <StatusBadge label="API" value={health.status} /><StatusBadge label="MySQL" value={health.database} />
        <small className="text-secondary align-self-center">Checked {new Date(health.timestamp).toLocaleTimeString()}</small>
      </div> : <p className="text-secondary mb-0">Checking backend…</p>}
    </div></div>
    <nav className="mt-4"><Link to="/" className="link-primary">Overview</Link></nav>
  </div></div></main>
}

function ProtectedDashboard() {
  const { user } = useAuth()
  const location = useLocation()
  return user ? <DashboardPage /> : <Navigate to="/login" replace state={{ from: location.pathname }} />
}

function RequireAuth({ children }) {
  const { user } = useAuth()
  const location = useLocation()
  return user ? children : <Navigate to="/login" replace state={{ from: location.pathname }} />
}

function AdminOnly({ children }) {
  const { user } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  return user.role === 'ADMIN' ? children : <Navigate to="/problems" replace />
}

function StatusBadge({ label, value }) {
  return <span className={`badge fs-6 ${value === 'UP' ? 'text-bg-success' : 'text-bg-danger'}`}>{label}: {value}</span>
}

export default function App() {
  return <AuthProvider><Routes>
    <Route path="/" element={<StatusPage />} />
    <Route path="/health" element={<StatusPage />} />
    <Route path="/login" element={<LoginPage />} />
    <Route path="/register" element={<RegisterPage />} />
    <Route path="/dashboard" element={<ProtectedDashboard />} />
    <Route path="/admin/analytics" element={<AdminOnly><AdminAnalyticsPage /></AdminOnly>} />
    <Route path="/leaderboard" element={<LeaderboardPage />} />
    <Route path="/submissions" element={<RequireAuth><MySubmissionsPage /></RequireAuth>} />
    <Route path="/contests" element={<ContestListingPage />} />
    <Route path="/contests/:id" element={<ContestDetailsPage />} />
    <Route path="/my-contests" element={<RequireAuth><MyContestsPage /></RequireAuth>} />
    <Route path="/admin/contests" element={<AdminOnly><AdminContestListPage /></AdminOnly>} />
    <Route path="/admin/contests/new" element={<AdminOnly><ContestFormPage /></AdminOnly>} />
    <Route path="/admin/contests/:id/edit" element={<AdminOnly><ContestFormPage /></AdminOnly>} />
    <Route path="/problems" element={<ProblemListPage />} />
    <Route path="/problems/:id" element={<ProblemDetailsPage />} />
    <Route path="/admin/problems" element={<AdminOnly><AdminProblemListPage /></AdminOnly>} />
    <Route path="/admin/problems/new" element={<AdminOnly><ProblemFormPage /></AdminOnly>} />
    <Route path="/admin/problems/:id/edit" element={<AdminOnly><ProblemFormPage /></AdminOnly>} />
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes></AuthProvider>
}
