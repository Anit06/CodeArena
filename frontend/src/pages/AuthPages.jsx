import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { loginAccount, registerAccount } from '../services/api'

function messageFrom(error) {
  return error.response?.data?.message || 'The request failed. Check your connection and try again.'
}

function AuthShell({ title, subtitle, children, footer }) {
  return <main className="container py-5"><div className="row justify-content-center"><div className="col-sm-10 col-md-7 col-lg-5">
    <Link className="text-decoration-none fw-bold text-primary" to="/">&lt; CodeArena /&gt;</Link>
    <div className="card border-0 shadow-sm mt-4"><div className="card-body p-4 p-md-5">
      <h1 className="h3 fw-bold">{title}</h1><p className="text-secondary mb-4">{subtitle}</p>
      {children}
      <p className="text-secondary small mt-4 mb-0">{footer}</p>
    </div></div>
  </div></div></main>
}

export function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { acceptAuthentication } = useAuth()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      acceptAuthentication(await loginAccount(form))
      navigate(location.state?.from || '/dashboard', { replace: true })
    } catch (requestError) { setError(messageFrom(requestError)) }
    finally { setLoading(false) }
  }

  return <AuthShell title="Welcome back" subtitle="Sign in to continue to CodeArena." footer={<>New to CodeArena? <Link to="/register">Create an account</Link></>}>
    <form onSubmit={submit}>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <label className="form-label" htmlFor="email">Email</label>
      <input id="email" className="form-control mb-3" type="email" autoComplete="email" required maxLength="254" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} />
      <label className="form-label" htmlFor="password">Password</label>
      <input id="password" className="form-control mb-4" type="password" autoComplete="current-password" required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} />
      <button className="btn btn-primary w-100" disabled={loading}>{loading ? 'Signing in…' : 'Sign in'}</button>
    </form>
  </AuthShell>
}

export function RegisterPage() {
  const navigate = useNavigate()
  const { acceptAuthentication } = useAuth()
  const [form, setForm] = useState({ username: '', email: '', password: '', confirmPassword: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setError('')
    if (form.password !== form.confirmPassword) { setError('Passwords do not match.'); return }
    setLoading(true)
    try {
      const { confirmPassword, ...payload } = form
      acceptAuthentication(await registerAccount(payload))
      navigate('/dashboard', { replace: true })
    } catch (requestError) { setError(messageFrom(requestError)) }
    finally { setLoading(false) }
  }

  return <AuthShell title="Create your account" subtitle="Join CodeArena and get ready to compete." footer={<>Already have an account? <Link to="/login">Sign in</Link></>}>
    <form onSubmit={submit}>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <label className="form-label" htmlFor="username">Username</label>
      <input id="username" className="form-control mb-3" autoComplete="username" required minLength="3" maxLength="80" value={form.username} onChange={e => setForm({ ...form, username: e.target.value })} />
      <label className="form-label" htmlFor="email">Email</label>
      <input id="email" className="form-control mb-3" type="email" autoComplete="email" required maxLength="254" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} />
      <label className="form-label" htmlFor="password">Password</label>
      <input id="password" className="form-control mb-3" type="password" autoComplete="new-password" required minLength="8" maxLength="72" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} />
      <label className="form-label" htmlFor="confirmPassword">Confirm password</label>
      <input id="confirmPassword" className="form-control mb-4" type="password" autoComplete="new-password" required minLength="8" maxLength="72" value={form.confirmPassword} onChange={e => setForm({ ...form, confirmPassword: e.target.value })} />
      <button className="btn btn-primary w-100" disabled={loading}>{loading ? 'Creating account…' : 'Create account'}</button>
    </form>
  </AuthShell>
}
