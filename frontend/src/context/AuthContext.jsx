import { createContext, useContext, useEffect, useState } from 'react'
import { login as loginRequest, register as registerRequest } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('hotel_booking_token'))
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('hotel_booking_user')) } catch { return null }
  })
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    const expire = () => {
      setToken(null)
      setUser(null)
    }
    window.addEventListener('auth:expired', expire)
    return () => window.removeEventListener('auth:expired', expire)
  }, [])

  const saveAuth = (data) => {
    localStorage.setItem('hotel_booking_token', data.accessToken)
    localStorage.setItem('hotel_booking_user', JSON.stringify(data.user))
    setToken(data.accessToken)
    setUser(data.user)
  }

  const login = async (credentials) => {
    setLoading(true)
    try {
      const response = await loginRequest(credentials)
      saveAuth(response.data)
      return response.data
    } finally { setLoading(false) }
  }

  const register = async (payload) => {
    setLoading(true)
    try {
      const response = await registerRequest(payload)
      return response.data
    } finally { setLoading(false) }
  }

  const logout = () => {
    localStorage.removeItem('hotel_booking_token')
    localStorage.removeItem('hotel_booking_user')
    setToken(null)
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ token, user, loading, login, register, logout, isAdmin: user?.role === 'ADMIN', isAuthenticated: Boolean(token) }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
