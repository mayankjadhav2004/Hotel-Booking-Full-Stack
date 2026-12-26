import api from './api'

export const getHotelReviews = (hotelId) => api.get(`/hotels/${hotelId}/reviews`)
export const getMyReviews = () => api.get('/reviews/my')
export const createReview = (payload) => api.post('/reviews', payload)
