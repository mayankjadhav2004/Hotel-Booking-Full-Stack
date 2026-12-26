import { useEffect, useState } from 'react'
import Loader from '../components/Loader'
import { getAllBookings } from '../services/bookingService'
import { getApiError } from '../services/api'

export default function ManageBookings(){const [bookings,setBookings]=useState([]);const [loading,setLoading]=useState(true);const [error,setError]=useState('')
useEffect(()=>{getAllBookings().then(r=>setBookings(r.data)).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false))},[])
return <div><div className="admin-heading"><div><span>Reservations</span><h1>Bookings</h1></div></div>{error&&<div className="alert alert-danger">{error}</div>}{loading?<Loader/>:<div className="admin-table"><table className="table"><thead><tr><th>ID</th><th>Hotel</th><th>Room</th><th>Check-in</th><th>Check-out</th><th>Total</th><th>Status</th></tr></thead><tbody>{bookings.map(b=><tr key={b.id}><td>#{b.id}</td><td>{b.hotelName}</td><td>{b.roomNumber}</td><td>{new Date(b.checkInDateTime).toLocaleString()}</td><td>{new Date(b.checkOutDateTime).toLocaleString()}</td><td>₹{b.totalAmount}</td><td><span className="status">{b.bookingStatus}</span></td></tr>)}</tbody></table></div>}</div>
}
