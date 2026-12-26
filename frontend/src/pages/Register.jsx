import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getApiError } from '../services/api'

export default function Register() {
  const [form, setForm] = useState({ name: '', email: '', password: '', phoneNumber: '' })
  const [error, setError] = useState(''); const [success, setSuccess] = useState('')
  const { register, loading } = useAuth(); const navigate = useNavigate()
  const update = e => setForm({ ...form, [e.target.name]: e.target.value })
  const submit = async e => {
    e.preventDefault(); setError(''); setSuccess('')
    if (form.password.length < 8) return setError('Password must be at least 8 characters.')
    try { await register(form); setSuccess('Account created successfully.'); setTimeout(() => navigate('/login'), 700) }
    catch (err) { setError(getApiError(err)) }
  }
  return <div className="auth-page"><div className="auth-card"><div className="auth-heading"><h2>Create account</h2><p>Start booking unforgettable stays</p></div>{error && <div className="alert alert-danger">{error}</div>}{success && <div className="alert alert-success">{success}</div>}<form onSubmit={submit}><div className="mb-3"><label className="form-label">Full name</label><input className="form-control" name="name" value={form.name} onChange={update} required /></div><div className="mb-3"><label className="form-label">Email address</label><input className="form-control" type="email" name="email" value={form.email} onChange={update} required /></div><div className="mb-3"><label className="form-label">Phone number</label><input className="form-control" name="phoneNumber" value={form.phoneNumber} onChange={update} /></div><div className="mb-4"><label className="form-label">Password</label><input className="form-control" type="password" name="password" value={form.password} onChange={update} minLength="8" maxLength="72" required /></div><button className="btn btn-primary w-100" disabled={loading}>{loading ? 'Creating...' : 'Create account'}</button></form><p className="auth-switch">Already have an account? <Link to="/login">Log in</Link></p></div></div>
}
