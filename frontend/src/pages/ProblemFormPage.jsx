import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { createProblem, getProblem, updateProblem } from '../services/api'

const blank = { title: '', description: '', difficulty: 'EASY', category: '', constraints: '', sampleInput: '', sampleOutput: '', expectedExplanation: '', tags: '' }

export default function ProblemFormPage() {
  const { id } = useParams()
  const editing = Boolean(id)
  const navigate = useNavigate()
  const [form, setForm] = useState(blank)
  const [loading, setLoading] = useState(editing)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!editing) return
    let active = true
    getProblem(id).then(problem => { if (active) setForm({ ...problem, tags: problem.tags.join(', ') }) })
      .catch(() => { if (active) setError('Problem could not be loaded for editing.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [editing, id])

  function update(field, value) { setForm(current => ({ ...current, [field]: value })) }

  async function submit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)
    const payload = { ...form, tags: [...new Set(form.tags.split(',').map(tag => tag.trim().toLowerCase()).filter(Boolean))] }
    try {
      const saved = editing ? await updateProblem(id, payload) : await createProblem(payload)
      navigate(`/problems/${saved.id}`, { replace: true })
    } catch (requestError) {
      const errors = requestError.response?.data?.fieldErrors
      setError(errors ? Object.values(errors).join(' ') : requestError.response?.data?.message || 'Problem could not be saved. Check your connection and permissions.')
    } finally { setSaving(false) }
  }

  const input = (field, label, { required = true, type = 'text', maxLength = 100, placeholder = '' } = {}) => <div className="mb-3"><label className="form-label" htmlFor={field}>{label}</label><input id={field} className="form-control" type={type} required={required} maxLength={maxLength} placeholder={placeholder} value={form[field]} onChange={event => update(field, event.target.value)} /></div>
  const area = (field, label, maxLength = 10_000) => <div className="mb-3"><label className="form-label" htmlFor={field}>{label}</label><textarea id={field} className="form-control" rows="4" required maxLength={maxLength} value={form[field]} onChange={event => update(field, event.target.value)} /></div>

  if (loading) return <main className="container py-5">Loading problem…</main>
  return <main className="container py-4 py-lg-5"><div className="row justify-content-center"><div className="col-lg-9"><Link to="/admin/problems" className="text-decoration-none">← Manage problems</Link><h1 className="h2 fw-bold mt-3">{editing ? 'Edit problem' : 'Create problem'}</h1>
    <form className="card border-0 shadow-sm mt-4" onSubmit={submit}><div className="card-body p-4">
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {input('title', 'Title', { maxLength: 160 })}
      <div className="row"><div className="col-md-6 mb-3"><label className="form-label" htmlFor="difficulty">Difficulty</label><select id="difficulty" className="form-select" value={form.difficulty} onChange={event => update('difficulty', event.target.value)}><option>EASY</option><option>MEDIUM</option><option>HARD</option></select></div><div className="col-md-6">{input('category', 'Category', { maxLength: 100 })}</div></div>
      {area('description', 'Description', 20_000)}{area('constraints', 'Constraints')}{area('sampleInput', 'Sample input')}{area('sampleOutput', 'Sample output')}{area('expectedExplanation', 'Expected explanation')}
      {input('tags', 'Tags (comma separated)', { maxLength: 800, placeholder: 'arrays, strings, hashing' })}
      <div className="d-flex gap-2"><button className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : editing ? 'Save changes' : 'Create problem'}</button><Link className="btn btn-outline-secondary" to="/admin/problems">Cancel</Link></div>
    </div></form>
  </div></div></main>
}
