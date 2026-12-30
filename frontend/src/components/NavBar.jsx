import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import Magnetic from './Magnetic'

export default function Navbar() {
    const { user, logout, isOrganiser } = useAuth()
    const navigate = useNavigate()

    function handleLogout() {
        logout()
        navigate('/')
    }

    const linkClass = ({ isActive }) =>
        'border-b-2 py-1 text-sm whitespace-nowrap transition ' +
        (isActive ? 'border-[#ff7a2f] text-white' : 'border-transparent text-slate-400 hover:text-white')

    return (
        <nav className="sticky top-0 z-20 border-b border-white/10 bg-[#0a0b0d]/80 backdrop-blur-md">
            <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-6 gap-y-1 px-4 py-2 sm:py-0 sm:h-16">
                <Link to="/" className="chrome-text font-heading text-3xl font-black uppercase tracking-wider">Gathr</Link>

                <div className="order-3 flex w-full items-center gap-5 overflow-x-auto sm:order-none sm:w-auto sm:flex-1">
                    <NavLink to="/" end className={linkClass}>Events</NavLink>
                    {user && <NavLink to="/tickets" className={linkClass}>My tickets</NavLink>}
                    {isOrganiser && <NavLink to="/organiser" className={linkClass}>Organiser</NavLink>}
                    {user?.role === 'ADMIN' && <NavLink to="/admin/applications" className={linkClass}>Applications</NavLink>}
                </div>

                <div className="flex items-center gap-3">
                    {user ? (
                        <>
                            <NavLink to="/profile" className={linkClass}>
                                <span className="hidden sm:inline">{user.name}</span>
                                <span className="sm:hidden">Profile</span>
                            </NavLink>
                            <Magnetic>
                                <button onClick={handleLogout}
                                        className="metal rounded-full px-4 py-1.5 text-sm text-slate-200 transition hover:text-white">
                                    Log out
                                </button>
                            </Magnetic>
                        </>
                    ) : (
                        <>
                            <NavLink to="/login" className={linkClass}>Log in</NavLink>
                            <Magnetic>
                                <Link to="/register"
                                      className="block rounded-full bg-[#ff7a2f] px-4 py-1.5 text-sm font-bold text-[#0a0b0d] transition hover:brightness-110">
                                    Sign up
                                </Link>
                            </Magnetic>
                        </>
                    )}
                </div>
            </div>
        </nav>
    )
}