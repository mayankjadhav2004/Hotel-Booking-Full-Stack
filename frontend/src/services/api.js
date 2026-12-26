import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('hotel_booking_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('hotel_booking_token')
      localStorage.removeItem('hotel_booking_user')
      window.dispatchEvent(new Event('auth:expired'))
    }
    return Promise.reject(error)
  }
)

export const getApiError = (error) => {
  if (error.response?.data?.message) return error.response.data.message
  if (error.response?.data?.validationErrors) {
    return Object.values(error.response.data.validationErrors).join(' ')
  }
  if (error.code === 'ERR_NETWORK') return 'Cannot connect to the backend at http://localhost:8080.'
  return 'Something went wrong. Please try again.'
}

export default api
