import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import MainLayout from './layouts/MainLayout'
import AdminLayout from './layouts/AdminLayout'
import Home from './pages/Home'
import Login from './pages/Login'
import Register from './pages/Register'
import HotelList from './pages/HotelList'
import HotelDetails from './pages/HotelDetails'
import RoomSelection from './pages/RoomSelection'
import Booking from './pages/Booking'
import Payment from './pages/Payment'
import MyBookings from './pages/MyBookings'
import Profile from './pages/Profile'
import NotFound from './pages/NotFound'
import AdminDashboard from './admin/AdminDashboard'
import ManageHotels from './admin/ManageHotels'
import ManageRooms from './admin/ManageRooms'
import ManageBookings from './admin/ManageBookings'
import ManageUsers from './admin/ManageUsers'
import ManageReviews from './admin/ManageReviews'

export default function App() {
  return <AuthProvider><BrowserRouter><Routes>
    <Route element={<MainLayout />}>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/hotels" element={<HotelList />} />
      <Route path="/hotels/:id" element={<HotelDetails />} />
      <Route path="/hotels/:hotelId/rooms" element={<RoomSelection />} />
      <Route path="/booking/:roomId" element={<ProtectedRoute><Booking /></ProtectedRoute>} />
      <Route path="/payment" element={<ProtectedRoute><Payment /></ProtectedRoute>} />
      <Route path="/bookings" element={<ProtectedRoute><MyBookings /></ProtectedRoute>} />
      <Route path="/profile" element={<ProtectedRoute><Profile /></ProtectedRoute>} />
      <Route path="*" element={<NotFound />} />
    </Route>
    <Route path="/admin" element={<ProtectedRoute adminOnly><AdminLayout /></ProtectedRoute>}>
      <Route index element={<AdminDashboard />} />
      <Route path="hotels" element={<ManageHotels />} />
      <Route path="rooms" element={<ManageRooms />} />
      <Route path="bookings" element={<ManageBookings />} />
      <Route path="users" element={<ManageUsers />} />
      <Route path="reviews" element={<ManageReviews />} />
    </Route>
  </Routes></BrowserRouter></AuthProvider>
}
