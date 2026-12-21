import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  getAdminAnalyticsOverview, getAdminContestAnalytics, getAdminProblemAnalytics,
  getAdminSubmissionAnalytics, getAdminUserAnalytics,
} from '../services/api'

function SummaryCard({ label, value, detail, tone = 'primary' }) {
  return <div className="col-6 col-xl-3"><div className={`card border-0 shadow-sm h-100 analytics-card analytics-${tone}`}><div className="card-body"><small className="text-secondary">{label}</small><p className="display-6 fw-bold mb-1 mt-2">{value}</p>{detail && <small className="text-secondary">{detail}</small>}</div></div></div>
}

function ActivityChart({ days }) {
  const width = 720, height = 210, pad = 24
  const max = Math.max(1, ...days.map(day => Math.max(day.submissionCount, day.rollingSevenDayCount)))
  const x = index => pad + (days.length <= 1 ? 0 : index * (width - 2 * pad) / (days.length - 1))
  const y = value => height - pad - value * (height - 2 * pad) / max
  const line = key => days.map((day, index) => `${x(index)},${y(day[key])}`).join(' ')
  if (!days.length || days.every(day => day.submissionCount === 0)) return <div className="analytics-empty">No submissions in this activity window.</div>
  return <div className="analytics-chart-wrap"><svg className="analytics-chart" viewBox={`0 0 ${width} ${height}`} role="img" aria-label="Daily submissions and rolling seven day total">
    <title>Daily submissions and rolling seven day total</title>
    {[0.25, 0.5, 0.75].map(level => <line key={level} x1={pad} x2={width - pad} y1={y(max * level)} y2={y(max * level)} className="analytics-gridline" />)}
    <polyline points={line('rollingSevenDayCount')} className="analytics-line analytics-line-secondary" />
    <polyline points={line('submissionCount')} className="analytics-line" />
    {days.map((day, index) => day.submissionCount ? <circle key={day.date} cx={x(index)} cy={y(day.submissionCount)} r="3" className="analytics-point"><title>{day.date}: {day.submissionCount} submissions</title></circle> : null)}
  </svg><div className="d-flex justify-content-between small text-secondary"><span>{days[0]?.date}</span><span>{days.at(-1)?.date}</span></div><div className="d-flex gap-3 small mt-2"><span><i className="analytics-legend analytics-legend-primary" /> Daily</span><span><i className="analytics-legend analytics-legend-secondary" /> Rolling 7 day</span></div></div>
}

function CountBars({ items, labelKey, countKey, color }) {
  const max = Math.max(1, ...items.map(item => item[countKey]))
  if (!items.length || items.every(item => item[countKey] === 0)) return <div className="analytics-empty">No statistics available yet.</div>
  return <div className="d-grid gap-3">{items.map(item => <div key={item[labelKey]}><div className="d-flex justify-content-between small mb-1"><span>{item[labelKey].replaceAll('_', ' ')}</span><strong>{item[countKey]}</strong></div><div className="progress" role="img" aria-label={`${item[labelKey]}: ${item[countKey]}`}><div className={`progress-bar ${color}`} style={{ width: `${Math.max(item[countKey] ? 3 : 0, item[countKey] * 100 / max)}%` }} /></div></div>)}</div>
}

function Panel({ title, subtitle, children, className = '' }) {
  return <section className={`card border-0 shadow-sm h-100 ${className}`}><div className="card-body p-4"><h2 className="h5 fw-bold mb-1">{title}</h2>{subtitle && <p className="small text-secondary mb-3">{subtitle}</p>}{children}</div></section>
}

export default function AdminAnalyticsPage() {
  const [data, setData] = useState(null)
  const [days, setDays] = useState(30)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true); setError('')
    Promise.all([getAdminAnalyticsOverview(), getAdminSubmissionAnalytics(days), getAdminProblemAnalytics(), getAdminUserAnalytics(), getAdminContestAnalytics()])
      .then(([overview, submissions, problems, users, contests]) => { if (active) setData({ overview, submissions, problems, users, contests }) })
      .catch(() => { if (active) setError('Analytics could not be loaded. Confirm that you are signed in as an administrator and try again.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [days])

  return <main className="container py-4 py-lg-5"><header className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4"><div><Link to="/dashboard" className="text-decoration-none">← Dashboard</Link><p className="text-primary fw-semibold mt-3 mb-1">ADMINISTRATOR</p><h1 className="display-6 fw-bold mb-1">Platform analytics</h1><p className="text-secondary mb-0">A current view of CodeArena activity and participation.</p></div><label className="small text-secondary">Activity window<select className="form-select mt-1" value={days} onChange={event => setDays(Number(event.target.value))}><option value="7">7 days</option><option value="30">30 days</option><option value="90">90 days</option><option value="365">365 days</option></select></label></header>
    {error && <div className="alert alert-danger" role="alert">{error}</div>}
    {loading ? <div className="card border-0 shadow-sm"><div className="card-body text-secondary">Loading platform analytics…</div></div> : data && <>
      <div className="row g-3 mb-4"><SummaryCard label="Users" value={data.overview.totalUsers} /><SummaryCard label="Problems" value={data.overview.totalProblems} tone="success" /><SummaryCard label="Contests" value={data.overview.totalContests} tone="warning" /><SummaryCard label="Submissions" value={data.overview.totalSubmissions} tone="info" /><SummaryCard label="Accepted" value={data.overview.acceptedSubmissions} detail={`${data.overview.acceptanceRate}% acceptance rate`} tone="success" /><SummaryCard label="Wrong answers" value={data.overview.wrongAnswers} tone="danger" /><SummaryCard label="Compilation errors" value={data.overview.compilationErrors} tone="warning" /><SummaryCard label="Contest registrations" value={data.contests.totalContestParticipants} tone="info" /></div>
      <div className="row g-4 mb-4"><div className="col-lg-8"><Panel title="Submission activity" subtitle={`Daily submissions with a rolling seven day total · ${data.submissions.startDate} to ${data.submissions.endDate}`}><ActivityChart days={data.submissions.dailyCounts} /></Panel></div><div className="col-lg-4"><Panel title="Problem difficulty" subtitle="Current problem library distribution"><CountBars items={data.problems.difficultyDistribution} labelKey="difficulty" countKey="problemCount" color="bg-primary" /></Panel></div></div>
      <div className="row g-4 mb-4"><div className="col-lg-5"><Panel title="Submission status" subtitle="All recorded attempts"><CountBars items={data.submissions.statusDistribution} labelKey="status" countKey="count" color="bg-info" /></Panel></div><div className="col-lg-7"><Panel title="Most attempted problems" subtitle="Sorted by total attempts"><div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>Problem</th><th>Difficulty</th><th className="text-end">Attempts</th><th className="text-end">Accepted</th></tr></thead><tbody>{data.problems.mostAttemptedProblems.map(problem => <tr key={problem.problemId}><td>{problem.title}</td><td>{problem.difficulty}</td><td className="text-end">{problem.submissionCount}</td><td className="text-end">{problem.acceptedSubmissionCount}</td></tr>)}</tbody></table>{!data.problems.mostAttemptedProblems.length && <div className="analytics-empty">No submissions yet.</div>}</div></Panel></div></div>
      <div className="row g-4"><div className="col-lg-6"><Panel title="Most active users" subtitle="Ranked by submissions; only usernames are shown"><div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>User</th><th className="text-end">Submissions</th><th className="text-end">Accepted</th></tr></thead><tbody>{data.users.mostActiveUsers.map(activeUser => <tr key={activeUser.userId}><td>{activeUser.username}</td><td className="text-end">{activeUser.submissionCount}</td><td className="text-end">{activeUser.acceptedSubmissionCount}</td></tr>)}</tbody></table>{!data.users.mostActiveUsers.length && <div className="analytics-empty">No user activity yet.</div>}</div></Panel></div><div className="col-lg-6"><Panel title="Contest participation" subtitle={`${data.contests.totalContestParticipants} total registrations`}><div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>Contest</th><th className="text-end">Participants</th><th className="text-end">Submissions</th><th className="text-end">Accepted</th></tr></thead><tbody>{data.contests.contests.map(contest => <tr key={contest.contestId}><td>{contest.title}</td><td className="text-end">{contest.participantCount}</td><td className="text-end">{contest.submissionCount}</td><td className="text-end">{contest.acceptedSubmissionCount}</td></tr>)}</tbody></table>{!data.contests.contests.length && <div className="analytics-empty">No contests yet.</div>}</div></Panel></div></div>
    </>}
  </main>
}
