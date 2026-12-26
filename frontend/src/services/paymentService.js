import api from './api'

export const createPayment = (payload) => api.post('/payments', payload)
export const getPayment = (id) => api.get(`/payments/${id}`)
export const updatePaymentStatus = (id, payload) => api.patch(`/payments/${id}/status`, payload)
