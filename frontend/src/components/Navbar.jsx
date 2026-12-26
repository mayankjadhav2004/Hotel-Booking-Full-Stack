import { Link, NavLink, useNavigate } from 'react-router-dom'
import { FaBed, FaBars, FaSignOutAlt } from 'react-icons/fa'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { isAuthenticated, isAdmin, user, logout } = useAuth()
  const navigate = useNavigate()
  const signOut = () => { logout(); navigate('/') }
  return <nav className="navbar navbar-expand-lg sticky-top bg-white shadow-sm">
    <div className="container">
      <Link className="navbar-brand brand" to="/"><FaBed /> Stay<span>Book</span></Link>
      <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"><FaBars /></button>
      <div className="collapse navbar-collapse" id="mainNav">
        <ul className="navbar-nav mx-auto mb-2 mb-lg-0">
          <li className="nav-item"><NavLink className="nav-link" to="/">Home</NavLink></li>
          <li className="nav-item"><NavLink className="nav-link" to="/hotels">Explore Hotels</NavLink></li>
          {isAuthenticated && <li className="nav-item"><NavLink className="nav-link" to="/bookings">My Bookings</NavLink></li>}
        </ul>
        <div className="d-flex align-items-center gap-2">
          {isAuthenticated ? <>
            {isAdmin && <Link className="btn btn-light" to="/admin">Dashboard</Link>}
            <Link className="profile-chip" to="/profile">{user?.name?.charAt(0) || 'U'}<span>{user?.name}</span></Link>
            <button className="btn btn-outline-danger btn-sm" onClick={signOut} title="Logout"><FaSignOutAlt /></button>
          </> : <><Link className="btn btn-link text-dark" to="/login">Log in</Link><Link className="btn btn-primary" to="/register">Sign up</Link></>}
        </div>
      </div>
    </div>
  </nav>
}
