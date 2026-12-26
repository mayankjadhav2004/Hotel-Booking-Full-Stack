import api from './api'

export const getRooms = (params = {}) => api.get('/rooms', { params })
export const getRoom = (id) => api.get(`/rooms/${id}`)
export const getHotelRooms = (hotelId, params = {}) => api.get(`/hotels/${hotelId}/rooms`, { params })
export const getRoomTypes = () => api.get('/room-types')
export const createRoom = (hotelId, payload) => api.post(`/hotels/${hotelId}/rooms`, payload)
export const updateRoom = (id, payload) => api.put(`/rooms/${id}`, payload)
export const deleteRoom = (id) => api.delete(`/rooms/${id}`)
