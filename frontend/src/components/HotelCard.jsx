import { Link } from 'react-router-dom'
import { FaMapMarkerAlt, FaStar } from 'react-icons/fa'

export default function HotelCard({ hotel }) {
  const image = `https://images.unsplash.com/photo-${[ '1566073771259-6a8506099945','1551882547-ff40c63fe5fa','1564501049412-61c2a3083791','1542314831-068cd1dbfeeb','1582719478250-c89cae4dc85b'][hotel.id % 5]}?auto=format&fit=crop&w=900&q=80`
  return <div className="card hotel-card h-100">
    <img src={image} className="card-img-top" alt={hotel.name} />
    <div className="card-body d-flex flex-column">
      <div className="d-flex justify-content-between align-items-start"><h5 className="card-title">{hotel.name}</h5><span className="rating"><FaStar /> {hotel.rating ?? 'New'}</span></div>
      <p className="location"><FaMapMarkerAlt /> {hotel.location}</p>
      <p className="card-text text-secondary flex-grow-1">{hotel.description || 'Comfortable rooms, thoughtful amenities and a memorable stay.'}</p>
      <Link to={`/hotels/${hotel.id}`} className="btn btn-outline-primary mt-2">View details</Link>
    </div>
  </div>
}
