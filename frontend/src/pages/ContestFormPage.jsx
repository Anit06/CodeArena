import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { createContest, getContest, updateContest } from '../services/api'

const blank = { title: '', description: '', startTime: '', endTime: '', registrationDeadline: '' }

function localDateTime(value) {
  if (!value) return ''
  const date = new Date(value)
  return new Date(date.getTime() - date.getTimezoneOffset() * 60_000).toISOString().slice(0, 16)
}

export default function ContestFormPage() {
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
    getContest(id).then(contest => { if (active) setForm({ title: contest.title, description: contest.description || '', startTime: localDateTime(contest.startTime), endTime: localDateTime(contest.endTime), registrationDeadline: localDateTime(contest.registrationDeadline) }) })
      .catch(() => { if (active) setError('Contest could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [editing, id])

  function change(field, value) { setForm(current => ({ ...current, [field]: value })) }

  async function submit(event) {
    event.preventDefault()
    setError('')
    const start = new Date(form.startTime)
    const end = new Date(form.endTime)
    const deadline = new Date(form.registrationDeadline)
    if (!(end > start)) { setError('End time must be after start time.'); return }
    if (!(deadline <= start)) { setError('Registration deadline must be on or before the start time.'); return }
    setSaving(true)
    const payload = { title: form.title.trim(), description: form.description.trim(), startTime: start.toISOString(), endTime: end.toISOString(), registrationDeadline: deadline.toISOString() }
    try {
      const contest = editing ? await updateContest(id, payload) : await createContest(payload)
      navigate(`/contests/${contest.id}`, { replace: true })
    } catch (requestError) {
      const errors = requestError.response?.data?.fieldErrors
      setError(errors ? Object.values(errors).join(' ') : requestError.response?.data?.message || 'Contest could not be saved.')
    } finally { setSaving(false) }
  }

  if (loading) return <main className="container py-5">Loading contest…</main>
  return <main className="container py-4 py-lg-5"><div className="row justify-content-center"><div className="col-lg-8"><Link to="/admin/contests" className="text-decoration-none">← Manage contests</Link><h1 className="h2 fw-bold mt-3">{editing ? 'Edit contest' : 'Create contest'}</h1>
    <form className="card border-0 shadow-sm mt-4" onSubmit={submit}><div className="card-body p-4">{error && <div className="alert alert-danger" role="alert">{error}</div>}
      <div className="mb-3"><label className="form-label" htmlFor="title">Contest name</label><input id="title" className="form-control" required maxLength="160" value={form.title} onChange={event => change('title', event.target.value)} /></div>
      <div className="mb-3"><label className="form-label" htmlFor="description">Description</label><textarea id="description" className="form-control" rows="5" required maxLength="20000" value={form.description} onChange={event => change('description', event.target.value)} /></div>
      <div className="row g-3"><DateField id="startTime" label="Start time" value={form.startTime} onChange={value => change('startTime', value)} /><DateField id="endTime" label="End time" value={form.endTime} onChange={value => change('endTime', value)} /><DateField id="registrationDeadline" label="Registration deadline" value={form.registrationDeadline} onChange={value => change('registrationDeadline', value)} /></div>
      <div className="d-flex gap-2 mt-4"><button className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : editing ? 'Save changes' : 'Create contest'}</button><Link className="btn btn-outline-secondary" to="/admin/contests">Cancel</Link></div>
    </div></form>
  </div></div></main>
}

function DateField({ id, label, value, onChange }) {
  return <div className="col-md-4"><label className="form-label" htmlFor={id}>{label}</label><input id={id} className="form-control" type="datetime-local" required value={value} onChange={event => onChange(event.target.value)} /></div>
}
