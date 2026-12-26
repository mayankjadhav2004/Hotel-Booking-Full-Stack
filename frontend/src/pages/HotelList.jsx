import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import HotelCard from '../components/HotelCard'
import Loader from '../components/Loader'
import { getHotels } from '../services/hotelService'
import { getApiError } from '../services/api'

export default function HotelList() {
  const [params, setParams] = useSearchParams(); const [hotels,setHotels]=useState([]); const [loading,setLoading]=useState(true); const [error,setError]=useState(''); const [location,setLocation]=useState(params.get('location') || '')
  const load=async(searchLocation)=>{setLoading(true);setError('');try{const r=await getHotels(searchLocation);setHotels(r.data)}catch(e){setError(getApiError(e));setHotels([])}finally{setLoading(false)}}
  useEffect(()=>{load(params.get('location')||'')},[])
  const submit=e=>{e.preventDefault(); if(location)setParams({location}); else setParams({}); load(location)}
  return <div className="page-container container"><div className="page-heading"><div><span>Browse stays</span><h1>Explore hotels</h1></div><form className="filter-form" onSubmit={submit}><input className="form-control" value={location} onChange={e=>setLocation(e.target.value)} placeholder="Search location"/><button className="btn btn-primary">Search</button></form></div>{loading?<Loader/>:error?<div className="alert alert-warning">{error}</div>:hotels.length?<div className="row g-4">{hotels.map(h=><div className="col-md-6 col-lg-4" key={h.id}><HotelCard hotel={h}/></div>)}</div>:<div className="empty-state"><h4>No hotels found</h4><p>Try another location or clear your search.</p></div>}</div>
}
