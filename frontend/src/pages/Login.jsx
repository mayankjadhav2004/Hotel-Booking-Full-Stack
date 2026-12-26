import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getApiError } from '../services/api'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const { login, loading } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const update = e => setForm({ ...form, [e.target.name]: e.target.value })
  const submit = async e => {
    e.preventDefault(); setError('')
    if (!form.email || !form.password) return setError('Email and password are required.')
    try { const data = await login(form); navigate(location.state?.from || (data.user.role === 'ADMIN' ? '/admin' : '/')) }
    catch (err) { setError(getApiError(err)) }
  }
  return <div className="auth-page"><div className="auth-card"><div className="auth-heading"><h2>Welcome back</h2><p>Sign in to continue your journey</p></div>{error && <div className="alert alert-danger">{error}</div>}<form onSubmit={submit}><div className="mb-3"><label className="form-label">Email address</label><input className="form-control" type="email" name="email" value={form.email} onChange={update} required /></div><div className="mb-4"><label className="form-label">Password</label><input className="form-control" type="password" name="password" value={form.password} onChange={update} required /></div><button className="btn btn-primary w-100" disabled={loading}>{loading ? 'Signing in...' : 'Log in'}</button></form><p className="auth-switch">New here? <Link to="/register">Create an account</Link></p></div></div>
}
