import { FaUsers } from 'react-icons/fa'

export default function RoomCard({ room, onSelect }) {
  return <div className="card room-card h-100">
    <div className="room-accent"><span>{room.roomType}</span></div>
    <div className="card-body">
      <h5>{room.roomType} · Room {room.roomNumber}</h5>
      <p className="text-secondary mb-2"><FaUsers /> Up to {room.capacity} guests</p>
      <div className="d-flex justify-content-between align-items-end">
        <div><strong className="price">₹{Number(room.pricePerNight).toLocaleString('en-IN')}</strong><small> / night</small></div>
        <button className="btn btn-primary" onClick={() => onSelect(room)} disabled={!room.available}>Select room</button>
      </div>
    </div>
  </div>
}
