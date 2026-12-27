import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'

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
        api('/events/' + id, { auth: false })
            .then(setEvent)
            .catch((e) => setError(e.message))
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

    const row = 'flex justify-between border-b border-slate-700 py-3 text-sm'

    return (
        <div className="max-w-3xl mx-auto">
            <Link to="/" className="text-sm text-indigo-300 hover:underline">← Back to events</Link>
            <div className="mt-4 rounded-2xl border border-slate-700 bg-slate-800/60 p-8">
                {event.category && (
                    <span className="rounded-full bg-indigo-500/20 px-3 py-1 text-xs font-medium text-indigo-300">
            {event.category}
          </span>
                )}
                <h1 className="mt-3 text-3xl font-bold">{event.name}</h1>
                {event.organiser?.name && (
                    <p className="mt-1 text-slate-400">Organised by {event.organiser.name}</p>
                )}
                {event.description && <p className="mt-6 text-slate-300 whitespace-pre-line">{event.description}</p>}

                <div className="mt-6">
                    <div className={row}><span className="text-slate-400">Venue</span><span>{event.venue}</span></div>
                    <div className={row}><span className="text-slate-400">Starts</span><span>{formatDate(event.startTime)}</span></div>
                    <div className={row}><span className="text-slate-400">Ends</span><span>{formatDate(event.endTime)}</span></div>
                    <div className={row}>
                        <span className="text-slate-400">Register by</span><span>{formatDate(event.registrationDeadline)}</span>
                    </div>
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
                        <Link to="/login" className="inline-block rounded-lg bg-indigo-500 px-5 py-2.5 font-medium hover:bg-indigo-400">
                            Log in to register
                        </Link>
                    ) : (
                        <button onClick={handleRegister} disabled={busy}
                                className="rounded-lg bg-indigo-500 px-5 py-2.5 font-medium hover:bg-indigo-400 disabled:opacity-50">
                            {busy ? 'Registering...' : 'Register for this event'}
                        </button>
                    )}
                    {actionError && <p className="mt-3 text-sm text-red-400">{actionError}</p>}
                </div>
            </div>
        </div>
    )
}