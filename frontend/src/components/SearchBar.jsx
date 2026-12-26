import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { FaCalendarAlt, FaMapMarkerAlt, FaSearch } from 'react-icons/fa'

export default function SearchBar({ compact = false }) {
  const navigate = useNavigate()
  const [values, setValues] = useState({ location: '', checkIn: '', checkOut: '', guests: 2 })
  const update = (event) => setValues({ ...values, [event.target.name]: event.target.value })
  const submit = (event) => {
    event.preventDefault()
    const params = new URLSearchParams()
    if (values.location) params.set('location', values.location)
    if (values.checkIn) params.set('checkIn', values.checkIn)
    if (values.checkOut) params.set('checkOut', values.checkOut)
    navigate(`/hotels${params.toString() ? `?${params}` : ''}`)
  }
  return <form className={`search-bar ${compact ? 'search-bar-compact' : ''}`} onSubmit={submit}>
    <label><FaMapMarkerAlt /><span><small>Location</small><input name="location" value={values.location} onChange={update} placeholder="Where are you going?" /></span></label>
    <label><FaCalendarAlt /><span><small>Check-in</small><input name="checkIn" type="datetime-local" value={values.checkIn} onChange={update} /></span></label>
    <label><FaCalendarAlt /><span><small>Check-out</small><input name="checkOut" type="datetime-local" value={values.checkOut} onChange={update} /></span></label>
    <label><span><small>Guests</small><input name="guests" type="number" min="1" max="20" value={values.guests} onChange={update} /></span></label>
    <button className="btn btn-primary search-button" type="submit"><FaSearch /><span>Search</span></button>
  </form>
}
