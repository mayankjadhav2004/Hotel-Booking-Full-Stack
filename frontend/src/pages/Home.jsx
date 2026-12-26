import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { FaGlobeAmericas, FaShieldAlt, FaTag } from 'react-icons/fa'
import SearchBar from '../components/SearchBar'
import HotelCard from '../components/HotelCard'
import Loader from '../components/Loader'
import { getHotels } from '../services/hotelService'
import { getApiError } from '../services/api'

export default function Home() {
  const [hotels, setHotels] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => { getHotels().then(r => setHotels(r.data.slice(0, 6))).catch(e => setError(getApiError(e))).finally(() => setLoading(false)) }, [])
  const destinations = ['Paris','Dubai','Rome','Bali']
  return <>
    <section className="hero-section" id="top">
      <div className="hero-overlay" />
      <div className="container hero-content"><span className="eyebrow">Your next memorable stay</span><h1>Find your perfect stay</h1><p>Discover exceptional hotels and book your ideal room with confidence.</p><SearchBar /></div>
    </section>
    <section className="section container"><div className="section-heading"><div><span>Curated stays</span><h2>Featured hotels</h2></div><Link to="/hotels">View all hotels</Link></div>
      {loading ? <Loader /> : error ? <div className="alert alert-warning">{error}</div> : hotels.length ? <div className="row g-4">{hotels.map(h => <div className="col-md-6 col-lg-4" key={h.id}><HotelCard hotel={h} /></div>)}</div> : <div className="empty-state">No hotels available yet.</div>}
    </section>
    <section className="section destinations-section"><div className="container"><div className="section-heading"><div><span>Explore</span><h2>Popular destinations</h2></div></div><div className="destination-grid">{destinations.map((name, i) => <Link className={`destination destination-${i}`} to={`/hotels?location=${name}`} key={name}><span>{name}</span></Link>)}</div></div></section>
    <section className="section container"><div className="section-heading text-center"><div><span>Why StayBook</span><h2>Travel better, every time</h2></div></div><div className="row g-4"><Feature icon={<FaGlobeAmericas />} title="Worldwide selection" text="Explore handpicked hotels in the world's most loved destinations." /><Feature icon={<FaShieldAlt />} title="Secure booking" text="Protected authentication and clear, reliable booking confirmation." /><Feature icon={<FaTag />} title="Transparent pricing" text="See the total stay price and room details before confirming." /></div></section>
  </>
}
function Feature({ icon, title, text }) { return <div className="col-md-4"><div className="feature-card">{icon}<h5>{title}</h5><p>{text}</p></div></div> }
