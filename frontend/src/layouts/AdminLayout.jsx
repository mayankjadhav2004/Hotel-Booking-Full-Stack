import { NavLink, Outlet } from 'react-router-dom'
import { FaBed, FaHotel, FaCalendarCheck, FaTachometerAlt, FaArrowLeft, FaStar } from 'react-icons/fa'

export default function AdminLayout(){return <div className="admin-shell"><aside className="admin-sidebar"><div className="admin-brand"><FaBed/> StayBook</div><nav><NavLink to="/admin"><FaTachometerAlt/> Dashboard</NavLink><NavLink to="/admin/hotels"><FaHotel/> Hotels</NavLink><NavLink to="/admin/rooms"><FaBed/> Rooms</NavLink><NavLink to="/admin/bookings"><FaCalendarCheck/> Bookings</NavLink><NavLink to="/admin/reviews"><FaStar/> Reviews</NavLink></nav><NavLink className="back-site" to="/"><FaArrowLeft/> Back to website</NavLink></aside><main className="admin-main"><Outlet/></main></div>}
