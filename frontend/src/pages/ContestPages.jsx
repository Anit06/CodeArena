import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { addProblemToContest, deleteContest, getContest, getContestParticipants, getMyContests, listContests, registerForContest, removeProblemFromContest } from '../services/api'

function StatusBadge({ status }) {
  const style = { UPCOMING: 'text-bg-primary', ACTIVE: 'text-bg-success', COMPLETED: 'text-bg-secondary' }
  return <span className={`badge ${style[status] || 'text-bg-secondary'}`}>{status}</span>
}

function dates(contest) {
  return `${new Date(contest.startTime).toLocaleString()} – ${new Date(contest.endTime).toLocaleString()}`
}

function ContestCard({ contest, admin = false }) {
  return <article className="card border-0 shadow-sm h-100"><div className="card-body p-4 d-flex flex-column">
    <div className="d-flex justify-content-between align-items-start gap-2"><h2 className="h5"><Link className="text-decoration-none" to={`/contests/${contest.id}`}>{contest.title}</Link></h2><StatusBadge status={contest.status} /></div>
    <p className="small text-secondary">{dates(contest)}</p><p className="contest-copy text-secondary flex-grow-1">{contest.description}</p>
    <div className="d-flex justify-content-between align-items-center"><small className="text-secondary">{contest.problems.length} problems · {contest.participantCount} participants</small>{contest.registered && <span className="badge text-bg-success">Registered</span>}</div>
    {admin && <div className="d-flex gap-2 mt-3"><Link className="btn btn-sm btn-outline-primary" to={`/admin/contests/${contest.id}/edit`}>Edit</Link><Link className="btn btn-sm btn-outline-secondary" to={`/contests/${contest.id}`}>Manage problems</Link></div>}
  </div></article>
}

export function ContestListingPage() {
  const { user } = useAuth()
  const [contests, setContests] = useState([])
  const [status, setStatus] = useState('')
  const [search, setSearch] = useState('')
  const [query, setQuery] = useState('')
  const [sort, setSort] = useState('START_TIME')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    listContests({ status, search: query, sort }).then(data => { if (active) { setContests(data); setError('') } })
      .catch(() => { if (active) setError('Contests could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [status, query, sort])

  return <main className="container py-4 py-lg-5"><header className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-5"><Link to="/" className="text-decoration-none fw-bold text-primary fs-5">&lt; CodeArena /&gt;</Link><div className="d-flex gap-2">{user?.role === 'ADMIN' && <Link className="btn btn-primary btn-sm" to="/admin/contests">Manage contests</Link>}{user && <Link className="btn btn-outline-primary btn-sm" to="/my-contests">My contests</Link>}{!user && <Link className="btn btn-outline-primary btn-sm" to="/login">Sign in</Link>}</div></header>
    <section className="mb-4"><p className="text-primary fw-semibold mb-1">CODEARENA EVENTS</p><h1 className="display-6 fw-bold">Coding contests</h1><p className="text-secondary">Find an upcoming challenge and compete with the community.</p></section>
    <form className="row g-2 mb-4" onSubmit={event => { event.preventDefault(); setQuery(search.trim()) }}><div className="col-md"><label className="visually-hidden" htmlFor="contest-search">Search contests</label><input id="contest-search" className="form-control" type="search" value={search} maxLength="160" placeholder="Search by contest name" onChange={event => setSearch(event.target.value)} /></div><div className="col-sm-5 col-md-3"><label className="visually-hidden" htmlFor="contest-status">Contest status</label><select id="contest-status" className="form-select" value={status} onChange={event => setStatus(event.target.value)}><option value="">All contests</option><option>UPCOMING</option><option>ACTIVE</option><option>COMPLETED</option></select></div><div className="col-sm-5 col-md-3"><label className="visually-hidden" htmlFor="contest-sort">Sort contests</label><select id="contest-sort" className="form-select" value={sort} onChange={event => setSort(event.target.value)}><option value="START_TIME">Start time</option><option value="TITLE">Title</option></select></div><div className="col-sm-auto"><button className="btn btn-primary w-100">Search</button></div></form>
    {error && <div className="alert alert-danger">{error}</div>}{loading ? <p className="text-secondary">Loading contests…</p> : contests.length ? <div className="row g-3">{contests.map(contest => <div className="col-lg-6" key={contest.id}><ContestCard contest={contest} /></div>)}</div> : !error && <div className="card border-0 bg-light"><div className="card-body text-center py-5"><h2 className="h5">No contests found</h2><p className="text-secondary mb-0">Try another name or status.</p></div></div>}
  </main>
}

export function ContestDetailsPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const [contest, setContest] = useState(null)
  const [participants, setParticipants] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [registering, setRegistering] = useState(false)
  const [notice, setNotice] = useState('')
  const [problemId, setProblemId] = useState('')

  async function refresh() {
    const [details, roster] = await Promise.all([getContest(id), getContestParticipants(id)])
    setContest(details)
    setParticipants(roster)
  }

  useEffect(() => {
    let active = true
    Promise.all([getContest(id), getContestParticipants(id)])
      .then(([details, roster]) => { if (active) { setContest(details); setParticipants(roster) } })
      .catch(() => { if (active) setError('Contest could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id])

  async function register() {
    setRegistering(true); setError(''); setNotice('')
    try { await registerForContest(id); await refresh(); setNotice('You are registered for this contest.') }
    catch (requestError) { setError(requestError.response?.data?.message || 'Registration failed.') }
    finally { setRegistering(false) }
  }

  if (loading) return <main className="container py-5">Loading contest…</main>
  if (error && !contest) return <main className="container py-5"><div className="alert alert-danger">{error}</div><Link to="/contests">Back to contests</Link></main>
  if (!contest) return null
  const registrationClosed = contest.status !== 'UPCOMING' || Date.now() >= new Date(contest.registrationDeadline).getTime()

  async function addProblem(event) {
    event.preventDefault(); setError(''); setNotice('')
    try { await addProblemToContest(id, problemId); setProblemId(''); await refresh(); setNotice('Problem added to contest.') }
    catch (requestError) { setError(requestError.response?.data?.message || 'Could not add problem.') }
  }
  async function removeProblem(problem) {
    try { await removeProblemFromContest(id, problem.id); await refresh() }
    catch (requestError) { setError(requestError.response?.data?.message || 'Could not remove problem.') }
  }

  return <main className="container py-4 py-lg-5"><header className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4"><Link to="/contests" className="text-decoration-none">← All contests</Link>{user?.role === 'ADMIN' && <Link to={`/admin/contests/${id}/edit`} className="btn btn-outline-primary btn-sm">Edit contest</Link>}</header>
    {error && <div className="alert alert-danger">{error}</div>}{notice && <div className="alert alert-success">{notice}</div>}
    <article className="card border-0 shadow-sm"><div className="card-body p-4 p-lg-5"><div className="d-flex flex-wrap justify-content-between align-items-start gap-2"><div><p className="text-primary fw-semibold mb-1">CONTEST</p><h1 className="display-6 fw-bold">{contest.title}</h1></div><StatusBadge status={contest.status} /></div><p className="contest-copy lead text-secondary">{contest.description}</p><div className="row g-3 my-3"><Info label="Starts" value={new Date(contest.startTime).toLocaleString()} /><Info label="Ends" value={new Date(contest.endTime).toLocaleString()} /><Info label="Registration deadline" value={new Date(contest.registrationDeadline).toLocaleString()} /><Info label="Participants" value={contest.participantCount} /></div>
      {contest.registered ? <span className="badge text-bg-success fs-6">Registered</span> : user ? <button className="btn btn-primary" disabled={registering || registrationClosed} onClick={register}>{registering ? 'Registering…' : registrationClosed ? 'Registration closed' : 'Register for contest'}</button> : <Link className="btn btn-primary" to="/login">Sign in to register</Link>}
    </div></article>
    <div className="row g-4 mt-1"><section className="col-lg-7"><h2 className="h4 fw-bold mb-3">Problems</h2>{contest.problems.length ? <div className="list-group">{contest.problems.map(problem => <div key={problem.id} className="list-group-item d-flex justify-content-between align-items-center"><div><Link to={contest.registered ? `/problems/${problem.id}?contestId=${contest.id}` : `/problems/${problem.id}`} className="fw-semibold">{problem.title}</Link><small className="text-secondary d-block">{problem.difficulty} · {problem.category}</small></div>{user?.role === 'ADMIN' && <button className="btn btn-sm btn-outline-danger" onClick={() => removeProblem(problem)}>Remove</button>}</div>)}</div> : <p className="text-secondary">No problems have been added yet.</p>}{user?.role === 'ADMIN' && <form className="input-group mt-3" onSubmit={addProblem}><input className="form-control" type="number" min="1" required value={problemId} onChange={event => setProblemId(event.target.value)} placeholder="Problem ID" aria-label="Problem ID" /><button className="btn btn-outline-primary">Add problem</button></form>}</section>
      <section className="col-lg-5"><h2 className="h4 fw-bold mb-3">Participants</h2>{participants.length ? <div className="list-group">{participants.map(participant => <div key={participant.id} className="list-group-item d-flex justify-content-between"><span>{participant.username}</span><small className="text-secondary">Joined {new Date(participant.joinedAt).toLocaleDateString()}</small></div>)}</div> : <p className="text-secondary">No participants yet.</p>}</section></div>
  </main>
}

function Info({ label, value }) { return <div className="col-sm-6"><div className="p-3 rounded bg-light h-100"><small className="text-secondary d-block">{label}</small><span className="fw-semibold">{value}</span></div></div> }

export function MyContestsPage() {
  const [contests, setContests] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => { getMyContests().then(setContests).catch(() => setError('Your contests could not be loaded.')).finally(() => setLoading(false)) }, [])
  return <main className="container py-4 py-lg-5"><Link to="/dashboard" className="text-decoration-none">← Dashboard</Link><h1 className="display-6 fw-bold mt-3">My contests</h1><p className="text-secondary">Contests you have registered for.</p>{error && <div className="alert alert-danger">{error}</div>}{loading ? <p>Loading contests…</p> : contests.length ? <div className="row g-3 mt-2">{contests.map(contest => <div className="col-lg-6" key={contest.id}><ContestCard contest={contest} /></div>)}</div> : !error && <p className="text-secondary">You are not registered for any contests yet.</p>}</main>
}

export function AdminContestListPage() {
  const [contests, setContests] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()
  async function refresh() { try { setContests(await listContests()) } catch { setError('Contests could not be loaded.') } finally { setLoading(false) } }
  useEffect(() => { refresh() }, [])
  async function remove(contest) {
    if (!window.confirm(`Delete “${contest.title}”?`)) return
    try { await deleteContest(contest.id); await refresh() } catch (requestError) { setError(requestError.response?.data?.message || 'Contest could not be deleted.') }
  }
  return <main className="container py-4 py-lg-5"><div className="d-flex justify-content-between align-items-center mb-4"><div><Link to="/contests">← Contest browser</Link><h1 className="h2 fw-bold mt-3">Manage contests</h1></div><Link to="/admin/contests/new" className="btn btn-primary">Create contest</Link></div>{error && <div className="alert alert-danger">{error}</div>}{loading ? <p>Loading contests…</p> : contests.length ? <div className="row g-3">{contests.map(contest => <div className="col-lg-6" key={contest.id}><ContestCard contest={contest} admin /><button className="btn btn-sm btn-outline-danger mt-2" onClick={() => remove(contest)}>Delete contest</button></div>)}</div> : !error && <p className="text-secondary">No contests yet.</p>}</main>
}
