import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { FaMapMarkerAlt, FaStar } from 'react-icons/fa'
import Loader from '../components/Loader'
import RoomCard from '../components/RoomCard'
import { getHotel } from '../services/hotelService'
import { getHotelRooms } from '../services/roomService'
import { getHotelReviews } from '../services/reviewService'
import { getApiError } from '../services/api'

export default function HotelDetails(){const {id}=useParams(); const navigate=useNavigate(); const [hotel,setHotel]=useState(null); const [rooms,setRooms]=useState([]); const [reviews,setReviews]=useState([]); const [loading,setLoading]=useState(true); const [error,setError]=useState('')
useEffect(()=>{Promise.all([getHotel(id),getHotelRooms(id),getHotelReviews(id)]).then(([h,r,v])=>{setHotel(h.data);setRooms(r.data);setReviews(v.data)}).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false))},[id])
if(loading)return <Loader text="Loading hotel details..."/>; if(error)return <div className="container py-5"><div className="alert alert-warning">{error}</div></div>; if(!hotel)return null
const image=`https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1600&q=85`
return <><section className="hotel-hero" style={{backgroundImage:`linear-gradient(90deg,rgba(10,20,35,.72),rgba(10,20,35,.12)),url(${image})`}}><div className="container"><span className="hotel-rating"><FaStar/> {hotel.rating ?? 'New'}</span><h1>{hotel.name}</h1><p><FaMapMarkerAlt/> {hotel.address}, {hotel.location}</p></div></section><div className="container hotel-detail-content"><div className="row g-4"><div className="col-lg-8"><div className="detail-box"><span className="eyebrow">About this hotel</span><h3>{hotel.location}</h3><p>{hotel.description||'A welcoming stay with comfortable rooms and convenient facilities.'}</p></div><div className="detail-box"><h3>Available rooms</h3>{rooms.length?<div className="row g-3">{rooms.map(room=><div className="col-md-6" key={room.id}><RoomCard room={room} onSelect={selected=>navigate(`/booking/${selected.id}`,{state:{room:selected,hotel}})} /></div>)}</div>:<div className="empty-state">No rooms are available.</div>}</div></div><aside className="col-lg-4"><div className="detail-box sticky-summary"><h4>Guest reviews</h4>{reviews.length?reviews.map(r=><div className="review" key={r.id}><div><strong>{r.userName}</strong><span><FaStar/> {r.rating}</span></div><p>{r.comment||'No written comment.'}</p></div>):<p className="text-secondary">No reviews yet.</p>}</div></aside></div></div></>
}
