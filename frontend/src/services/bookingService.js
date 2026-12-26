import api from './api'

export const getAvailability = (roomId, checkInDateTime, checkOutDateTime) =>
  api.get('/bookings/availability', { params: { roomId, checkInDateTime, checkOutDateTime } })
export const createBooking = (payload) => api.post('/bookings', payload)
export const getMyBookings = () => api.get('/bookings/my')
export const getBooking = (id) => api.get(`/bookings/${id}`)
export const cancelBooking = (id) => api.patch(`/bookings/${id}/cancel`)
export const getAllBookings = () => api.get('/admin/bookings')
