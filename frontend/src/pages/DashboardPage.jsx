import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useEffect, useState } from 'react'
import { getMyDashboardStats } from '../services/api'

export default function DashboardPage() {
  const { user, logout } = useAuth()
  const [performance, setPerformance] = useState(null)
  const [performanceError, setPerformanceError] = useState('')
  useEffect(() => { getMyDashboardStats().then(setPerformance).catch(() => setPerformanceError('Your ranking summary is temporarily unavailable.')) }, [])
  return <main className="container py-5"><div className="d-flex justify-content-between align-items-center">
    <Link className="text-decoration-none fw-bold text-primary" to="/">&lt; CodeArena /&gt;</Link>
    <button className="btn btn-outline-secondary btn-sm" onClick={logout}>Sign out</button>
  </div>
  <section className="py-5"><p className="text-primary fw-semibold">YOUR DASHBOARD</p><h1 className="display-5 fw-bold">Welcome, {user?.username}.</h1>
    <p className="lead text-secondary">Your account is authenticated. Browse the problem library to get started.</p>
    <Link to="/problems" className="btn btn-primary mt-2">Browse problems</Link>
    <Link to="/leaderboard" className="btn btn-outline-primary mt-2 ms-2">View leaderboard</Link>
    <Link to="/submissions" className="btn btn-outline-primary mt-2 ms-2">My submissions</Link>
    <Link to="/contests" className="btn btn-outline-primary mt-2 ms-2">Browse contests</Link>
    <Link to="/my-contests" className="btn btn-outline-primary mt-2 ms-2">My contests</Link>
    {user?.role === 'ADMIN' && <Link to="/admin/contests" className="btn btn-outline-dark mt-2 ms-2">Manage contests</Link>}
    {user?.role === 'ADMIN' && <Link to="/admin/analytics" className="btn btn-outline-dark mt-2 ms-2">Admin analytics</Link>}
    <span className="badge text-bg-light border">{user?.role}</span>
  </section>
  <section aria-labelledby="performance-heading"><div className="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-3"><div><p className="text-primary fw-semibold mb-1">YOUR PROGRESS</p><h2 id="performance-heading" className="h3 fw-bold mb-0">Performance snapshot</h2></div><Link to="/leaderboard" className="text-decoration-none">Open rankings →</Link></div>
    {performanceError ? <div className="alert alert-warning">{performanceError}</div> : !performance ? <div className="card border-0 shadow-sm"><div className="card-body text-secondary">Loading your performance…</div></div> : <div className="row g-3">
      {[['Global rank', performance.globalRank ? `#${performance.globalRank}` : 'Unranked'], ['Problems solved', performance.problemsSolved], ['Accepted submissions', performance.acceptedSubmissions], ['Total submissions', performance.totalSubmissions], ['Acceptance rate', `${performance.acceptanceRate}%`], ['Contests joined', performance.contestParticipationCount]].map(([label, value]) => <div className="col-6 col-lg-4 col-xl-2" key={label}><div className="card border-0 shadow-sm h-100"><div className="card-body"><small className="text-secondary">{label}</small><p className="h3 fw-bold mb-0 mt-2">{value}</p></div></div></div>)}
      <div className="col-12"><div className="card border-0 shadow-sm"><div className="card-body"><h3 className="h5 fw-bold">Recent submission activity</h3>{performance.recentActivity.length ? <div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>Problem</th><th>Status</th><th>Submitted</th></tr></thead><tbody>{performance.recentActivity.map(item => <tr key={item.id}><td>{item.problemTitle}</td><td><span className={`badge ${item.status === 'ACCEPTED' ? 'text-bg-success' : item.status === 'PENDING' ? 'text-bg-secondary' : 'text-bg-danger'}`}>{item.status.replaceAll('_', ' ')}</span></td><td>{new Date(item.submittedAt).toLocaleString()}</td></tr>)}</tbody></table></div> : <p className="text-secondary mb-0">No submissions yet. Your recent activity will appear here.</p>}</div></div></div>
    </div>}
  </section></main>
}
