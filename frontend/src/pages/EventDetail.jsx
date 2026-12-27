import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Scene from '../components/Scene'
import Magnetic from '../components/Magnetic'
import { accentFor } from '../themes'

function formatDate(value) {
    if (!value) return 'To be announced'
    return new Date(value).toLocaleString(undefined, { dateStyle: 'full', timeStyle: 'short' })
}

export default function EventDetail() {
    const { id } = useParams()
    const { user } = useAuth()
    const navigate = useNavigate()
    const [event, setEvent] = useState(null)
    const [error, setError] = useState('')
    const [actionError, setActionError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        api('/events/' + id, { auth: false }).then(setEvent).catch((e) => setError(e.message))
    }, [id])

    async function handleRegister() {
        setActionError('')
        setBusy(true)
        try {
            await api('/events/' + id + '/register', { method: 'POST' })
            navigate('/tickets')
        } catch (e) {
            setActionError(e.message)
        } finally {
            setBusy(false)
        }
    }

    if (error) return <p className="text-red-400">{error}</p>
    if (!event) return <p className="text-slate-400">Loading...</p>

    const accent = accentFor(event.category)
    const row = 'flex justify-between border-b border-white/10 py-3 text-sm'
    const cta = 'inline-block rounded-xl px-6 py-3 font-bold text-[#0a0b0d] transition hover:brightness-110 disabled:opacity-50'

    return (
        <div className="mx-auto max-w-3xl">
            <Link to="/" className="text-sm text-slate-400 hover:text-white">← All events</Link>

            <div className="metal relative mt-4 overflow-hidden rounded-3xl">
                <Scene category={event.category} className="absolute inset-0" />
                <div className="relative p-8 sm:p-10">
                    {event.category && (
                        <p className="text-xs font-bold uppercase tracking-[0.3em]" style={{ color: accent }}>{event.category}</p>
                    )}
                    <h1 className="chrome-text mt-2 font-heading text-5xl font-black uppercase leading-[0.95] tracking-tight sm:text-6xl">
                        {event.name}
                    </h1>
                    {event.organiser?.name && <p className="mt-3 text-slate-400">Hosted by {event.organiser.name}</p>}
                    {event.description && <p className="mt-6 max-w-xl whitespace-pre-line text-slate-300">{event.description}</p>}

                    <div className="mt-8">
                        <div className={row}><span className="text-slate-400">Venue</span><span>{event.venue}</span></div>
                        <div className={row}><span className="text-slate-400">Starts</span><span>{formatDate(event.startTime)}</span></div>
                        <div className={row}><span className="text-slate-400">Ends</span><span>{formatDate(event.endTime)}</span></div>
                        <div className={row}><span className="text-slate-400">Register by</span><span>{formatDate(event.registrationDeadline)}</span></div>
                        <div className={row}>
                            <span className="text-slate-400">Capacity</span>
                            <span>{event.capacity != null ? event.capacity + ' spots' : 'Unlimited'}</span>
                        </div>
                        <div className={row}>
                            <span className="text-slate-400">Entry</span>
                            <span>{event.seatingType === 'ASSIGNED' ? 'Assigned seating' : 'General admission'}</span>
                        </div>
                    </div>

                    <div className="mt-8">
                        {event.seatingType === 'ASSIGNED' ? (
                            <p className="text-slate-400">This event uses assigned seating, which is booked through the seat API.</p>
                        ) : !user ? (
                            <Magnetic>
                                <Link to="/login" className={cta} style={{ background: accent }}>Log in to register</Link>
                            </Magnetic>
                        ) : (
                            <Magnetic>
                                <button onClick={handleRegister} disabled={busy} className={cta} style={{ background: accent }}>
                                    {busy ? 'Registering...' : 'Get my ticket'}
                                </button>
                            </Magnetic>
                        )}
                        {actionError && <p className="mt-3 text-sm text-red-400">{actionError}</p>}
                    </div>
                </div>
            </div>
        </div>
    )
}