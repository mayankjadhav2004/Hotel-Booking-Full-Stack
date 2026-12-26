import { useEffect, useState } from 'react'
import Loader from '../components/Loader'
import { getProfile, updateProfile } from '../services/userService'
import { getApiError } from '../services/api'

export default function Profile(){const [form,setForm]=useState({name:'',email:'',phoneNumber:''});const [loading,setLoading]=useState(true);const [saving,setSaving]=useState(false);const [message,setMessage]=useState('');const [error,setError]=useState('')
useEffect(()=>{getProfile().then(r=>setForm({name:r.data.name,email:r.data.email,phoneNumber:r.data.phoneNumber||''})).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false))},[])
const update=e=>setForm({...form,[e.target.name]:e.target.value})
const submit=async(e)=>{e.preventDefault();setSaving(true);setError('');setMessage('');try{await updateProfile(form);setMessage('Profile updated successfully.')}catch(e){setError(getApiError(e))}finally{setSaving(false)}}
if(loading)return <Loader/>
return <div className="page-container container"><div className="profile-card"><div className="profile-header"><div className="profile-avatar">{form.name?.charAt(0)||'U'}</div><div><span>Personal information</span><h1>My profile</h1></div></div>{error&&<div className="alert alert-danger">{error}</div>}{message&&<div className="alert alert-success">{message}</div>}<form onSubmit={submit}><div className="mb-3"><label className="form-label">Full name</label><input className="form-control" name="name" value={form.name} onChange={update} required/></div><div className="mb-3"><label className="form-label">Email</label><input className="form-control" type="email" name="email" value={form.email} onChange={update} required/></div><div className="mb-4"><label className="form-label">Phone number</label><input className="form-control" name="phoneNumber" value={form.phoneNumber} onChange={update}/></div><button className="btn btn-primary" disabled={saving}>{saving?'Saving...':'Save changes'}</button></form></div></div>
}
