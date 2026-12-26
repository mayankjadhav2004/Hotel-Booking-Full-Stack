import api from './api'

export const getHotels = (location) => api.get('/hotels', { params: location ? { location } : {} })
export const getHotel = (id) => api.get(`/hotels/${id}`)
export const createHotel = (payload) => api.post('/hotels', payload)
export const updateHotel = (id, payload) => api.put(`/hotels/${id}`, payload)
export const deleteHotel = (id) => api.delete(`/hotels/${id}`)
