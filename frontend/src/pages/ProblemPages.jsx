import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { deleteProblem, getProblem, listProblems } from '../services/api'
import SubmissionWorkspace from './SubmissionWorkspace'

function DifficultyBadge({ difficulty }) {
  const styles = { EASY: 'text-bg-success', MEDIUM: 'text-bg-warning', HARD: 'text-bg-danger' }
  return <span className={`badge ${styles[difficulty] || 'text-bg-secondary'}`}>{difficulty}</span>
}

function PageNav({ data, onPage }) {
  if (!data || data.totalPages < 2) return null
  return <div className="d-flex align-items-center justify-content-between mt-4">
    <button className="btn btn-outline-secondary btn-sm" disabled={data.page === 0} onClick={() => onPage(data.page - 1)}>Previous</button>
    <span className="small text-secondary">Page {data.page + 1} of {data.totalPages} · {data.totalElements} problems</span>
    <button className="btn btn-outline-secondary btn-sm" disabled={data.page + 1 >= data.totalPages} onClick={() => onPage(data.page + 1)}>Next</button>
  </div>
}

export function ProblemListPage() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [difficulty, setDifficulty] = useState('')
  const [search, setSearch] = useState('')
  const [query, setQuery] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    listProblems({ page, size: 10, difficulty, search: query })
      .then(result => { if (active) { setData(result); setError('') } })
      .catch(() => { if (active) setError('Problems could not be loaded. Please try again.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [page, difficulty, query])

  function submitSearch(event) { event.preventDefault(); setPage(0); setQuery(search.trim()) }

  return <main className="container py-4 py-lg-5">
    <header className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-5">
      <Link className="text-decoration-none fw-bold text-primary fs-5" to="/">&lt; CodeArena /&gt;</Link>
      <div className="d-flex align-items-center gap-2">{user?.role === 'ADMIN' && <Link className="btn btn-primary btn-sm" to="/admin/problems">Manage problems</Link>}{user ? <Link className="btn btn-outline-secondary btn-sm" to="/dashboard">Dashboard</Link> : <Link className="btn btn-outline-primary btn-sm" to="/login">Sign in</Link>}</div>
    </header>
    <section className="mb-4"><p className="text-primary fw-semibold mb-1">PRACTICE</p><h1 className="display-6 fw-bold">Coding problems</h1><p className="text-secondary">Choose a challenge and work through it at your own pace.</p></section>
    <form className="row g-2 mb-4" onSubmit={submitSearch}>
      <div className="col-md"><label className="visually-hidden" htmlFor="problem-search">Search by title</label><input id="problem-search" className="form-control" type="search" placeholder="Search problems by title" maxLength="160" value={search} onChange={event => setSearch(event.target.value)} /></div>
      <div className="col-sm-5 col-md-3"><label className="visually-hidden" htmlFor="difficulty-filter">Difficulty</label><select id="difficulty-filter" className="form-select" value={difficulty} onChange={event => { setDifficulty(event.target.value); setPage(0) }}><option value="">All difficulties</option><option>EASY</option><option>MEDIUM</option><option>HARD</option></select></div>
      <div className="col-sm-auto"><button className="btn btn-primary w-100">Search</button></div>
    </form>
    {error && <div className="alert alert-danger" role="alert">{error}</div>}
    {loading ? <p className="text-secondary">Loading problems…</p> : data?.content.length ? <>
      <div className="list-group shadow-sm">
        {data.content.map(problem => <Link key={problem.id} to={`/problems/${problem.id}`} className="list-group-item list-group-item-action p-3 p-md-4">
          <div className="d-flex flex-wrap justify-content-between gap-2"><div><h2 className="h5 mb-1">{problem.title}</h2><p className="small text-secondary mb-2">{problem.category}</p></div><DifficultyBadge difficulty={problem.difficulty} /></div>
          <div className="d-flex flex-wrap gap-2">{problem.tags.map(tag => <span key={tag} className="badge rounded-pill text-bg-light border text-secondary">{tag}</span>)}</div>
        </Link>)}
      </div><PageNav data={data} onPage={setPage} />
    </> : !error && <div className="card border-0 bg-light"><div className="card-body py-5 text-center"><h2 className="h5">No matching problems</h2><p className="text-secondary mb-0">Try another title or difficulty.</p></div></div>}
  </main>
}

export function ProblemDetailsPage() {
  const { id } = useParams()
  const [searchParams] = useSearchParams()
  const contestId = searchParams.get('contestId')
  const { user } = useAuth()
  const [problem, setProblem] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    getProblem(id).then(value => { if (active) setProblem(value) })
      .catch(() => { if (active) setError('This problem could not be found or loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id])

  if (loading) return <main className="container py-5 text-secondary">Loading problem…</main>
  if (error || !problem) return <main className="container py-5"><div className="alert alert-warning">{error || 'Problem not found.'}</div><Link to="/problems">Back to problems</Link></main>
  return <main className="container py-4 py-lg-5"><header className="d-flex justify-content-between align-items-center mb-4"><Link to={contestId ? `/contests/${contestId}` : '/problems'} className="text-decoration-none">← {contestId ? 'Back to contest' : 'All problems'}</Link>{user?.role === 'ADMIN' && <Link className="btn btn-outline-primary btn-sm" to={`/admin/problems/${problem.id}/edit`}>Edit problem</Link>}</header>
    <article className="card border-0 shadow-sm"><div className="card-body p-4 p-lg-5">
      <p className="text-primary fw-semibold mb-2">{problem.category}</p><h1 className="display-6 fw-bold">{problem.title}</h1><div className="d-flex gap-2 align-items-center mb-4"><DifficultyBadge difficulty={problem.difficulty} /><div className="d-flex flex-wrap gap-2">{problem.tags.map(tag => <span key={tag} className="badge rounded-pill text-bg-light border text-secondary">{tag}</span>)}</div></div>
      <section className="mb-4"><h2 className="h5">Description</h2><p className="problem-copy">{problem.description}</p></section>
      <section className="mb-4"><h2 className="h5">Constraints</h2><p className="problem-copy">{problem.constraints}</p></section>
      <section className="mb-4"><h2 className="h5">Sample input</h2><pre className="problem-code"><code>{problem.sampleInput}</code></pre></section>
      <section className="mb-4"><h2 className="h5">Sample output</h2><pre className="problem-code"><code>{problem.sampleOutput}</code></pre></section>
      <section><h2 className="h5">Explanation</h2><p className="problem-copy mb-0">{problem.expectedExplanation}</p></section>
    </div></article>
    <SubmissionWorkspace problem={problem} contestId={contestId} />
  </main>
}

export function AdminProblemListPage() {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const navigate = useNavigate()

  function refresh() {
    setLoading(true)
    listProblems({ page, size: 10 }).then(setData).catch(() => setError('Could not load problems.'))
      .finally(() => setLoading(false))
  }
  useEffect(() => { refresh() }, [page])

  async function remove(problem) {
    if (!window.confirm(`Delete “${problem.title}”? This cannot be undone.`)) return
    try { await deleteProblem(problem.id); setNotice('Problem deleted.'); if (data?.content.length === 1 && page > 0) setPage(page - 1); else refresh() }
    catch { setError('Problem could not be deleted.') }
  }

  return <main className="container py-4 py-lg-5"><header className="d-flex justify-content-between align-items-center mb-4"><div><Link to="/problems" className="text-decoration-none">← Problem library</Link><h1 className="h2 fw-bold mt-3 mb-0">Manage problems</h1></div><Link className="btn btn-primary" to="/admin/problems/new">Create problem</Link></header>
    {notice && <div className="alert alert-success">{notice}</div>}{error && <div className="alert alert-danger">{error}</div>}
    {loading ? <p className="text-secondary">Loading problems…</p> : <><div className="table-responsive bg-white rounded shadow-sm"><table className="table align-middle mb-0"><thead><tr><th>Problem</th><th>Difficulty</th><th>Category</th><th className="text-end">Actions</th></tr></thead><tbody>{(data?.content || []).map(problem => <tr key={problem.id}><td><Link to={`/problems/${problem.id}`}>{problem.title}</Link></td><td><DifficultyBadge difficulty={problem.difficulty} /></td><td>{problem.category}</td><td className="text-end text-nowrap"><Link className="btn btn-sm btn-outline-primary me-2" to={`/admin/problems/${problem.id}/edit`}>Edit</Link><button className="btn btn-sm btn-outline-danger" onClick={() => remove(problem)}>Delete</button></td></tr>)}</tbody></table></div>{data?.content.length === 0 && <p className="text-secondary mt-3">No problems yet.</p>}<PageNav data={data} onPage={setPage} /></>}
  </main>
}
