import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Navbar() {
    const { user, logout, isOrganiser } = useAuth()
    const navigate = useNavigate()

    function handleLogout() {
        logout()
        navigate('/')
    }

    const linkClass = ({ isActive }) =>
        'text-sm transition ' + (isActive ? 'text-white' : 'text-slate-400 hover:text-white')

    return (
        <nav className="sticky top-0 z-20 border-b border-white/10 bg-[#07070d]/70 backdrop-blur-xl">
            <div className="max-w-6xl mx-auto px-4 h-16 flex items-center justify-between">
                <div className="flex items-center gap-7">
                    <Link to="/"
                          className="font-heading text-2xl font-bold tracking-tight bg-gradient-to-r from-indigo-300 via-violet-300 to-fuchsia-300 bg-clip-text text-transparent">
                        Gathr
                    </Link>
                    <NavLink to="/" end className={linkClass}>Events</NavLink>
                    {user && <NavLink to="/tickets" className={linkClass}>My tickets</NavLink>}
                    {isOrganiser && <NavLink to="/organiser" className={linkClass}>Organiser</NavLink>}
                </div>
                <div className="flex items-center gap-4">
                    {user ? (
                        <>
                            <NavLink to="/profile" className={linkClass}>{user.name}</NavLink>
                            <button onClick={handleLogout}
                                    className="rounded-full border border-white/15 px-4 py-1.5 text-sm text-slate-200 transition hover:bg-white/10">
                                Log out
                            </button>
                        </>
                    ) : (
                        <>
                            <NavLink to="/login" className={linkClass}>Log in</NavLink>
                            <Link to="/register"
                                  className="rounded-full bg-gradient-to-r from-indigo-500 to-violet-500 px-4 py-1.5 text-sm font-medium text-white shadow-lg shadow-indigo-500/20 transition hover:brightness-110">
                                Sign up
                            </Link>
                        </>
                    )}
                </div>
            </div>
        </nav>
    )
}