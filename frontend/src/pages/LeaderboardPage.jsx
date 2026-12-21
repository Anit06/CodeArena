import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getContestLeaderboard, getGlobalLeaderboard, listContests } from '../services/api'

const rankStyle = rank => rank === 1 ? 'text-bg-warning' : rank === 2 ? 'text-bg-secondary' : rank === 3 ? 'text-bg-danger' : 'text-bg-light border text-dark'

function RankingRows({ entries, currentUserId }) {
  if (!entries.length) return <div className="text-center py-5"><h2 className="h5">No ranked users found</h2><p className="text-secondary mb-0">Accepted submissions will appear here.</p></div>
  return <div className="table-responsive"><table className="table align-middle leaderboard-table mb-0"><thead><tr><th scope="col">Rank</th><th scope="col">Participant</th><th scope="col" className="text-end">Problems solved</th><th scope="col" className="text-end">Accepted submissions</th></tr></thead>
    <tbody>{entries.map(entry => <tr key={entry.userId} className={entry.userId === currentUserId ? 'table-primary' : ''}>
      <td><span className={`badge ${rankStyle(entry.rank)} leaderboard-rank`}>#{entry.rank}</span></td><th scope="row" className="fw-semibold">{entry.username}{entry.userId === currentUserId && <span className="badge rounded-pill text-bg-primary ms-2">You</span>}</th>
      <td className="text-end">{entry.solvedProblemCount}</td><td className="text-end">{entry.acceptedSubmissionCount}</td>
    </tr>)}</tbody></table></div>
}

export default function LeaderboardPage() {
  const { user } = useAuth()
  const [tab, setTab] = useState('global')
  const [contests, setContests] = useState([])
  const [contestId, setContestId] = useState('')
  const [searchInput, setSearchInput] = useState('')
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    listContests().then(items => { setContests(items); if (items.length) setContestId(String(items[0].id)) })
      .catch(() => setError('Contest filters could not be loaded.'))
  }, [])

  useEffect(() => {
    let active = true
    setLoading(true); setError('')
    const request = tab === 'global'
      ? getGlobalLeaderboard({ page, size: 10, search })
      : contestId ? getContestLeaderboard(contestId, { page, size: 10, search }) : Promise.resolve({ content: [], totalElements: 0, totalPages: 0 })
    request.then(result => { if (active) setData(result) })
      .catch(() => { if (active) setError('Leaderboard could not be loaded. Please try again.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [tab, contestId, search, page])

  function chooseTab(nextTab) { setTab(nextTab); setPage(0); setSearch(''); setSearchInput('') }
  function applySearch(event) { event.preventDefault(); setPage(0); setSearch(searchInput.trim()) }
  const leaderboard = data?.content || []
  const totalPages = data?.totalPages || 0

  return <main className="container py-4 py-lg-5">
    <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4"><div><Link to="/dashboard" className="text-decoration-none">← Dashboard</Link><p className="text-primary fw-semibold mt-3 mb-1">CODEARENA RANKINGS</p><h1 className="display-6 fw-bold mb-1">Leaderboard</h1><p className="text-secondary mb-0">Every accepted solution moves the arena forward.</p></div>{user && <span className="badge rounded-pill text-bg-light border px-3 py-2">Signed in as {user.username}</span>}</div>
    <section className="card border-0 shadow-sm overflow-hidden"><div className="card-body p-0">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 p-3 p-lg-4 border-bottom">
        <div className="btn-group" role="tablist" aria-label="Leaderboard type"><button className={`btn ${tab === 'global' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => chooseTab('global')}>Global</button><button className={`btn ${tab === 'contest' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => chooseTab('contest')}>Contest</button></div>
        {tab === 'contest' && <label className="visually-hidden" htmlFor="leaderboard-contest">Select contest</label>}
        {tab === 'contest' && <select id="leaderboard-contest" className="form-select leaderboard-contest-select" value={contestId} onChange={event => { setContestId(event.target.value); setPage(0) }}><option value="">Select a contest</option>{contests.map(contest => <option value={contest.id} key={contest.id}>{contest.title}</option>)}</select>}
        <form className="d-flex gap-2 leaderboard-search" onSubmit={applySearch}><label className="visually-hidden" htmlFor="leaderboard-search">Search by username</label><input id="leaderboard-search" className="form-control" value={searchInput} maxLength="80" onChange={event => setSearchInput(event.target.value)} placeholder="Search username" /><button className="btn btn-outline-secondary">Search</button></form>
      </div>
      {error && <div className="alert alert-danger rounded-0 mb-0">{error}</div>}
      {loading ? <div className="text-center text-secondary py-5">Loading rankings…</div> : <RankingRows entries={leaderboard} currentUserId={user?.id} />}
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 p-3 border-top"><small className="text-secondary">{data?.totalElements || 0} ranked participants</small><div className="d-flex align-items-center gap-2"><button className="btn btn-sm btn-outline-secondary" disabled={page <= 0 || loading} onClick={() => setPage(value => value - 1)}>Previous</button><span className="small text-secondary">Page {page + 1} of {Math.max(totalPages, 1)}</span><button className="btn btn-sm btn-outline-secondary" disabled={page + 1 >= totalPages || loading} onClick={() => setPage(value => value + 1)}>Next</button></div></div>
    </div></section>
    <p className="small text-secondary mt-3 mb-0">Rankings count accepted submissions. Users are ordered by problems solved, accepted submissions, then username.</p>
  </main>
}
