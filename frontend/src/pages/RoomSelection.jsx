import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import Loader from '../components/Loader'
import RoomCard from '../components/RoomCard'
import { getHotelRooms } from '../services/roomService'
import { getHotel } from '../services/hotelService'
import { getApiError } from '../services/api'

export default function RoomSelection(){const {hotelId}=useParams(); const navigate=useNavigate(); const [rooms,setRooms]=useState([]);const [hotel,setHotel]=useState(null);const [loading,setLoading]=useState(true);const [error,setError]=useState('')
useEffect(()=>{Promise.all([getHotel(hotelId),getHotelRooms(hotelId)]).then(([h,r])=>{setHotel(h.data);setRooms(r.data.filter(x=>x.available))}).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false))},[hotelId])
if(loading)return <Loader/>
return <div className="page-container container"><div className="page-heading"><div><span>Choose your room</span><h1>{hotel?.name}</h1></div></div>{error?<div className="alert alert-warning">{error}</div>:rooms.length?<div className="row g-4">{rooms.map(room=><div className="col-md-6 col-lg-4" key={room.id}><RoomCard room={room} onSelect={selected=>navigate(`/booking/${selected.id}`,{state:{room:selected,hotel}})} /></div>)}</div>:<div className="empty-state">No bookable rooms available.</div>}</div>
}
