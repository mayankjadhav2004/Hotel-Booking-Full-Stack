import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { FaCalendarAlt, FaTimesCircle } from 'react-icons/fa'
import Loader from '../components/Loader'
import { getMyBookings, cancelBooking } from '../services/bookingService'
import { getApiError } from '../services/api'

const formatDateTime = value => value ? new Date(value).toLocaleString([], {dateStyle:'medium',timeStyle:'short'}) : '—'
export default function MyBookings(){const [bookings,setBookings]=useState([]);const [loading,setLoading]=useState(true);const [error,setError]=useState('');const [message,setMessage]=useState('');const [filter,setFilter]=useState('all');const location=useLocation()
const load=()=>{setLoading(true);getMyBookings().then(r=>setBookings(r.data)).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false))}
useEffect(()=>{load();if(location.state?.paymentSuccess)setMessage('Payment record created successfully.')},[])
const cancel=async id=>{if(!window.confirm('Cancel this booking?'))return;try{await cancelBooking(id);setMessage('Booking cancelled successfully.');load()}catch(e){setError(getApiError(e))}}
const now=new Date();const visible=bookings.filter(b=>filter==='all'||(filter==='upcoming'?new Date(b.checkOutDateTime)>now:b.bookingStatus==='CANCELLED'||new Date(b.checkOutDateTime)<=now))
return <div className="page-container container"><div className="page-heading"><div><span>Your stays</span><h1>My bookings</h1></div></div>{message&&<div className="alert alert-success">{message}</div>}{error&&<div className="alert alert-danger">{error}</div>}<div className="booking-tabs"><button className={filter==='all'?'active':''} onClick={()=>setFilter('all')}>All</button><button className={filter==='upcoming'?'active':''} onClick={()=>setFilter('upcoming')}>Upcoming</button><button className={filter==='past'?'active':''} onClick={()=>setFilter('past')}>Past / cancelled</button></div>{loading?<Loader/>:visible.length?<div className="booking-list">{visible.map(b=><article className="booking-item" key={b.id}><div className="booking-id">#{b.id}</div><div className="booking-main"><h4>{b.hotelName}</h4><p>Room {b.roomNumber}</p><div className="booking-dates"><span><small>Check-in</small><strong>{formatDateTime(b.checkInDateTime)}</strong></span><span><small>Check-out</small><strong>{formatDateTime(b.checkOutDateTime)}</strong></span></div></div><div className="booking-actions"><span className={`status status-${b.bookingStatus.toLowerCase()}`}>{b.bookingStatus}</span><strong>₹{Number(b.totalAmount).toLocaleString('en-IN')}</strong>{b.bookingStatus!=='CANCELLED'&&<button className="btn btn-outline-danger btn-sm" onClick={()=>cancel(b.id)}><FaTimesCircle/> Cancel</button>}</div></article>)}</div>:<div className="empty-state"><FaCalendarAlt/><h4>No bookings found</h4><p>Explore hotels and make your first reservation.</p></div>}</div>
}
