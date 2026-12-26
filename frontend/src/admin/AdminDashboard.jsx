import { useEffect, useState } from 'react'
import { FaHotel, FaBed, FaCalendarCheck, FaUsers } from 'react-icons/fa'
import Loader from '../components/Loader'
import { getHotels } from '../services/hotelService'
import { getRooms } from '../services/roomService'
import { getAllBookings } from '../services/bookingService'

export default function AdminDashboard(){const [stats,setStats]=useState({hotels:'—',rooms:'—',bookings:'—',users:'—'});const [loading,setLoading]=useState(true)
useEffect(()=>{Promise.all([getHotels(),getRooms(),getAllBookings()]).then(([h,r,b])=>setStats({hotels:h.data.length,rooms:r.data.length,bookings:b.data.length,users:'—'})).finally(()=>setLoading(false))},[])
if(loading)return <Loader/>
return <div><div className="admin-heading"><div><span>Overview</span><h1>Dashboard</h1></div></div><div className="stats-grid"><Stat icon={<FaHotel/>} label="Hotels" value={stats.hotels}/><Stat icon={<FaBed/>} label="Rooms" value={stats.rooms}/><Stat icon={<FaCalendarCheck/>} label="Bookings" value={stats.bookings}/><Stat icon={<FaUsers/>} label="Users" value={stats.users}/></div></div>
}
function Stat({icon,label,value}){return <div className="stat-card"><div>{icon}</div><span>{label}</span><strong>{value}</strong></div>}
