import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/NavBar'
import { useAuth } from './AuthContext'
import Events from './pages/Events'
import EventDetail from './pages/EventDetail'
import Login from './pages/Login'
import Register from './pages/Register'
import Tickets from './pages/Tickets'
import Profile from './pages/Profile'
import OrganiserDashboard from './pages/OrganiserDashboard'
import EventForm from './pages/EventForm'
import Attendees from './pages/Attendees'
import CheckIn from './pages/CheckIn'
import AdminApplications from './pages/AdminApplications'

function RequireAuth({ children }) {
    const { user } = useAuth()
    return user ? children : <Navigate to="/login" replace />
}

function RequireOrganiser({ children }) {
    const { user, isOrganiser } = useAuth()
    if (!user) return <Navigate to="/login" replace />
    return isOrganiser ? children : <Navigate to="/" replace />
}

function NotFound() {
    return <p className="mt-10 text-slate-400">Page not found.</p>
}

export default function App() {
    return (
        <div className="relative isolate min-h-screen bg-[#0a0b0d] text-white">
            <div aria-hidden className="brushed pointer-events-none fixed inset-0 -z-10 opacity-60" />
            <Navbar />
            <main className="mx-auto max-w-6xl px-4 py-10">
                <Routes>
                    <Route path="/" element={<Events />} />
                    <Route path="/events/:id" element={<EventDetail />} />
                    <Route path="/login" element={<Login />} />
                    <Route path="/register" element={<Register />} />
                    <Route path="/tickets" element={<RequireAuth><Tickets /></RequireAuth>} />
                    <Route path="/profile" element={<RequireAuth><Profile /></RequireAuth>} />
                    <Route path="/organiser" element={<RequireOrganiser><OrganiserDashboard /></RequireOrganiser>} />
                    <Route path="/organiser/events/new" element={<RequireOrganiser><EventForm /></RequireOrganiser>} />
                    <Route path="/organiser/events/:id/edit" element={<RequireOrganiser><EventForm /></RequireOrganiser>} />
                    <Route path="/organiser/events/:id/attendees" element={<RequireOrganiser><Attendees /></RequireOrganiser>} />
                    <Route path="/organiser/check-in" element={<RequireOrganiser><CheckIn /></RequireOrganiser>} />
                    <Route path="/admin/applications" element={<RequireAuth><AdminApplications /></RequireAuth>} />
                    <Route path="*" element={<NotFound />} />
                </Routes>
            </main>
        </div>
    )
}