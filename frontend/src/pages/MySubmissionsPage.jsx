import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getMySubmissions } from '../services/api'

function StatusBadge({ status }) {
  return <span className={`badge ${status === 'ACCEPTED' ? 'text-bg-success' : status === 'PENDING' ? 'text-bg-secondary' : 'text-bg-danger'}`}>{status.replaceAll('_', ' ')}</span>
}

export default function MySubmissionsPage() {
  const [submissions, setSubmissions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getMySubmissions().then(setSubmissions).catch(() => setError('Submission history could not be loaded.'))
      .finally(() => setLoading(false))
  }, [])

  return <main className="container py-4 py-lg-5"><Link to="/dashboard" className="text-decoration-none">← Dashboard</Link><h1 className="display-6 fw-bold mt-3">My submissions</h1><p className="text-secondary">Your recent Java submission results.</p>
    {error && <div className="alert alert-danger">{error}</div>}{loading ? <p className="text-secondary">Loading submissions…</p> : submissions.length ? <div className="table-responsive bg-white rounded shadow-sm mt-4"><table className="table align-middle mb-0"><thead><tr><th>Problem</th><th>Status</th><th>Language</th><th>Submitted</th><th>Execution</th></tr></thead><tbody>{submissions.map(item => <tr key={item.id}><td><Link to={`/problems/${item.problemId}`}>{item.problemTitle}</Link></td><td><StatusBadge status={item.status} /></td><td>{item.language}</td><td>{new Date(item.submittedAt).toLocaleString()}</td><td>{item.executionTimeMs ?? '—'} ms</td></tr>)}</tbody></table></div> : !error && <div className="card border-0 bg-light mt-4"><div className="card-body text-center py-5"><h2 className="h5">No submissions yet</h2><Link to="/problems">Browse problems</Link></div></div>}
  </main>
}
