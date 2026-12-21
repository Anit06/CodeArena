import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getProblemSubmissions, getSubmission, submitSolution } from '../services/api'

const starterCode = `class Solution {
    // Implement your solution here.
}`

function StatusBadge({ status }) {
  const style = status === 'ACCEPTED' ? 'text-bg-success' : status === 'PENDING' ? 'text-bg-secondary' : 'text-bg-danger'
  return <span className={`badge ${style}`}>{status.replaceAll('_', ' ')}</span>
}

export default function SubmissionWorkspace({ problem, contestId }) {
  const { user } = useAuth()
  const [sourceCode, setSourceCode] = useState(starterCode)
  const [language, setLanguage] = useState('JAVA')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)
  const [history, setHistory] = useState([])
  const [historyError, setHistoryError] = useState('')

  async function refreshHistory() {
    try { setHistory(await getProblemSubmissions(problem.id)); setHistoryError('') }
    catch { setHistoryError('Sign in to view your submissions for this problem.') }
  }

  useEffect(() => {
    if (user) refreshHistory()
    else setHistory([])
  }, [problem.id, user])

  async function evaluate(event) {
    event?.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      const submission = await submitSolution({ problemId: problem.id, sourceCode, language, contestId: contestId ? Number(contestId) : undefined })
      setResult(submission.result)
      await refreshHistory()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Submission could not be evaluated.')
    } finally { setSubmitting(false) }
  }

  async function openSubmission(id) {
    setError('')
    try { setResult((await getSubmission(id)).result) }
    catch { setError('Submission details could not be loaded.') }
  }

  return <section className="mt-5" aria-labelledby="submit-heading">
    <h2 id="submit-heading" className="h3 fw-bold mb-2">Submit a solution</h2>
    <p className="text-secondary">Java only. The current evaluator checks configured reference solutions and fixed cases; it never compiles or executes your source code.</p>
    {!user ? <div className="alert alert-info">Please <Link to="/login">sign in</Link> to submit solutions and view your history.</div> : <>
      <form onSubmit={evaluate} className="card border-0 shadow-sm"><div className="card-header bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
        <label className="form-label mb-0" htmlFor="submission-language">Language</label><select id="submission-language" className="form-select form-select-sm w-auto" value={language} onChange={event => setLanguage(event.target.value)}><option value="JAVA">Java 21</option></select>
      </div><div className="card-body p-0"><label className="visually-hidden" htmlFor="source-code">Java source code</label><textarea id="source-code" className="form-control submission-editor" spellCheck="false" autoCapitalize="off" autoComplete="off" autoCorrect="off" maxLength={50_000} value={sourceCode} onChange={event => setSourceCode(event.target.value)} /></div>
        <div className="card-footer bg-white d-flex flex-wrap justify-content-between align-items-center gap-2"><small className="text-secondary">Both actions are recorded as submissions in this MVP.</small><div className="d-flex gap-2"><button type="button" className="btn btn-outline-primary" onClick={() => evaluate()} disabled={submitting}>{submitting ? 'Evaluating…' : 'Run evaluation'}</button><button type="submit" className="btn btn-primary" disabled={submitting}>{submitting ? 'Submitting…' : 'Submit solution'}</button></div></div>
      </form>
      {error && <div className="alert alert-danger mt-3" role="alert">{error}</div>}
      {result && <div className="card mt-3"><div className="card-body"><div className="d-flex flex-wrap align-items-center gap-3"><StatusBadge status={result.status} /><span className="text-secondary">Score: {result.score}</span><span className="text-secondary">Reference check: {result.executionTimeMs} ms</span></div><p className="small text-secondary mt-3 mb-2">{result.message}</p>{result.testCases?.length > 0 && <div className="table-responsive"><table className="table table-sm align-middle mb-0"><thead><tr><th>Case</th><th>Expected</th><th>Actual</th><th>Result</th></tr></thead><tbody>{result.testCases.map(testCase => <tr key={testCase.name}><td>{testCase.name}</td><td><code>{testCase.expectedOutput}</code></td><td><code>{testCase.actualOutput}</code></td><td>{testCase.passed ? 'Passed' : 'Failed'}</td></tr>)}</tbody></table></div>}</div></div>}
      <div className="mt-4"><div className="d-flex justify-content-between align-items-center"><h3 className="h5 mb-0">Your submissions for this problem</h3><Link to="/submissions" className="small">View all</Link></div>{historyError && <p className="small text-secondary mt-2">{historyError}</p>}{history.length > 0 && <div className="list-group mt-2">{history.slice(0, 5).map(item => <button key={item.id} className="list-group-item list-group-item-action d-flex justify-content-between align-items-center" onClick={() => openSubmission(item.id)}><span><StatusBadge status={item.status} /> <small className="text-secondary ms-2">{new Date(item.submittedAt).toLocaleString()}</small></span><small>{item.executionTimeMs ?? '—'} ms</small></button>)}</div>}{user && history.length === 0 && !historyError && <p className="text-secondary small mt-2">No submissions yet.</p>}</div>
    </>}
  </section>
}
