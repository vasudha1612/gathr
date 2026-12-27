import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

const statusBadge = {
    PUBLISHED: 'bg-emerald-500/20 text-emerald-300',
    DRAFT: 'bg-amber-500/20 text-amber-300',
    CANCELLED: 'bg-slate-600/40 text-slate-400',
}

function Stat({ label, value }) {
    return (
        <div className="rounded-2xl border border-slate-700 bg-slate-800/60 p-5">
            <p className="text-sm text-slate-400">{label}</p>
            <p className="mt-1 text-3xl font-bold">{value}</p>
        </div>
    )
}

export default function OrganiserDashboard() {
    const [data, setData] = useState(null)
    const [error, setError] = useState('')
    const [busyId, setBusyId] = useState(null)

    async function load() {
        try {
            setData(await api('/organiser/dashboard'))
        } catch (e) {
            setError(e.message)
        }
    }

    useEffect(() => { load() }, [])

    async function changeStatus(id, action) {
        if (action === 'cancel' && !window.confirm('Cancel this event? This cannot be undone.')) return
        setError('')
        setBusyId(id)
        try {
            await api('/events/' + id + '/' + action, { method: 'PATCH' })
            await load()
        } catch (e) {
            setError(e.message)
        } finally {
            setBusyId(null)
        }
    }

    if (!data && !error) return <p className="text-slate-400">Loading dashboard...</p>

    const btn = 'rounded-lg border border-slate-600 px-2.5 py-1 text-xs hover:bg-slate-700 disabled:opacity-50'

    return (
        <div>
            <div className="flex flex-wrap items-center justify-between gap-3">
                <h1 className="text-3xl font-bold">Organiser dashboard</h1>
                <div className="flex gap-3">
                    <Link to="/organiser/check-in"
                          className="rounded-lg border border-indigo-400 px-4 py-2 text-sm text-indigo-300 hover:bg-indigo-500/10">
                        Check-in
                    </Link>
                    <Link to="/organiser/events/new"
                          className="rounded-lg bg-indigo-500 px-4 py-2 text-sm font-medium hover:bg-indigo-400">
                        New event
                    </Link>
                </div>
            </div>

            {error && <p className="mt-4 text-red-400">{error}</p>}

            {data && (
                <>
                    <div className="mt-6 grid gap-4 sm:grid-cols-3 lg:grid-cols-6">
                        <Stat label="Events" value={data.totalEvents} />
                        <Stat label="Published" value={data.published} />
                        <Stat label="Drafts" value={data.drafts} />
                        <Stat label="Cancelled" value={data.cancelled} />
                        <Stat label="Registrations" value={data.totalRegistrations} />
                        <Stat label="Checked in" value={data.totalCheckedIn} />
                    </div>

                    {data.events.length === 0 && (
                        <p className="mt-8 text-slate-400">You have no events yet. Create your first one.</p>
                    )}

                    {data.events.length > 0 && (
                        <div className="mt-8 overflow-x-auto rounded-2xl border border-slate-700">
                            <table className="w-full text-left text-sm">
                                <thead className="bg-slate-800 text-slate-400">
                                <tr>
                                    <th className="p-3">Event</th>
                                    <th className="p-3">Status</th>
                                    <th className="p-3">Registered</th>
                                    <th className="p-3">Remaining</th>
                                    <th className="p-3">Checked in</th>
                                    <th className="p-3">Attendance</th>
                                    <th className="p-3">Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                {data.events.map((ev) => (
                                    <tr key={ev.eventId} className="border-t border-slate-700">
                                        <td className="p-3 font-medium">{ev.name}</td>
                                        <td className="p-3">
                        <span className={'rounded-full px-2.5 py-1 text-xs ' + (statusBadge[ev.status] || '')}>
                          {ev.status}
                        </span>
                                        </td>
                                        <td className="p-3">{ev.registered}{ev.capacity != null ? ' / ' + ev.capacity : ''}</td>
                                        <td className="p-3">{ev.remaining != null ? ev.remaining : 'Unlimited'}</td>
                                        <td className="p-3">{ev.checkedIn}</td>
                                        <td className="p-3">{ev.attendancePercent}%</td>
                                        <td className="p-3">
                                            <div className="flex flex-wrap gap-2">
                                                {ev.status === 'DRAFT' && (
                                                    <button className={btn} disabled={busyId === ev.eventId}
                                                            onClick={() => changeStatus(ev.eventId, 'publish')}>Publish</button>
                                                )}
                                                {ev.status !== 'CANCELLED' && (
                                                    <Link className={btn} to={'/organiser/events/' + ev.eventId + '/edit'}>Edit</Link>
                                                )}
                                                <Link className={btn} to={'/organiser/events/' + ev.eventId + '/attendees'}>Attendees</Link>
                                                {ev.status !== 'CANCELLED' && (
                                                    <button className={btn + ' text-red-300'} disabled={busyId === ev.eventId}
                                                            onClick={() => changeStatus(ev.eventId, 'cancel')}>Cancel</button>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </>
            )}
        </div>
    )
}