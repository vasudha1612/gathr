import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api'

export default function Attendees() {
    const { id } = useParams()
    const [stats, setStats] = useState(null)
    const [attendees, setAttendees] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        Promise.all([api('/events/' + id + '/stats'), api('/events/' + id + '/attendees')])
            .then(([s, a]) => { setStats(s); setAttendees(a) })
            .catch((e) => setError(e.message))
            .finally(() => setLoading(false))
    }, [id])

    if (loading) return <p className="text-slate-400">Loading...</p>

    return (
        <div>
            <Link to="/organiser" className="text-sm text-indigo-300 hover:underline">← Back to dashboard</Link>
            {error && <p className="mt-4 text-red-400">{error}</p>}
            {stats && (
                <>
                    <h1 className="mt-4 text-3xl font-bold">{stats.name}</h1>
                    <p className="mt-1 text-slate-400">
                        {stats.registered} registered
                        {stats.capacity != null ? ' of ' + stats.capacity : ''} · {stats.checkedIn} checked in ({stats.attendancePercent}%)
                    </p>
                </>
            )}
            {!error && attendees.length === 0 && <p className="mt-6 text-slate-400">No registrations yet.</p>}
            {attendees.length > 0 && (
                <div className="mt-6 overflow-x-auto rounded-2xl border border-slate-700">
                    <table className="w-full text-left text-sm">
                        <thead className="bg-slate-800 text-slate-400">
                        <tr>
                            <th className="p-3">Name</th>
                            <th className="p-3">Email</th>
                            <th className="p-3">Ticket</th>
                        </tr>
                        </thead>
                        <tbody>
                        {attendees.map((a) => (
                            <tr key={a.registrationId} className="border-t border-slate-700">
                                <td className="p-3 font-medium">{a.name}</td>
                                <td className="p-3 text-slate-300">{a.email}</td>
                                <td className="p-3">
                    <span className={'rounded-full px-2.5 py-1 text-xs ' +
                        (a.ticketStatus === 'CHECKED_IN' ? 'bg-sky-500/20 text-sky-300' : 'bg-emerald-500/20 text-emerald-300')}>
                      {a.ticketStatus || 'NONE'}
                    </span>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    )
}