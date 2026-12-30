import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'

const CATEGORIES = ['TECH', 'MUSIC', 'BUSINESS', 'SPORTS', 'ARTS', 'OTHER']

// The browser's date picker wants "2027-01-15T18:00", the backend sends "2027-01-15T18:00:00"
const toInput = (v) => (v ? v.slice(0, 16) : '')
// Browsers give "2027-01-15T18:00"; the server wants seconds too
const toApi = (v) => (v ? (v.length === 16 ? v + ':00' : v) : null)

// Checks that do not depend on the time zone. The server also checks "must be in the future".
function validate(form) {
        if (!form.startTime || !form.endTime) return 'Please choose a start time and an end time.'
        const start = new Date(form.startTime)
        const end = new Date(form.endTime)
        if (end <= start) return 'The end time must be after the start time.'
        if (form.registrationDeadline && new Date(form.registrationDeadline) >= start) {
                return 'The registration deadline must be before the event starts.'
        }
        if (form.capacity && Number(form.capacity) < 1) return 'Capacity must be at least 1.'
        return ''
}

export default function EventForm() {
    const { id } = useParams()
    const editing = Boolean(id)
    const navigate = useNavigate()

    const [form, setForm] = useState({
        name: '', venue: '', description: '', category: 'TECH',
        startTime: '', endTime: '', registrationDeadline: '', capacity: '',
    })
    const [loading, setLoading] = useState(editing)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {
        if (!editing) return
        api('/organiser/events')
            .then((events) => {
                const ev = events.find((e) => String(e.id) === String(id))
                if (!ev) { setError('Event not found'); return }
                setForm({
                    name: ev.name || '',
                    venue: ev.venue || '',
                    description: ev.description || '',
                    category: ev.category || 'TECH',
                    startTime: toInput(ev.startTime),
                    endTime: toInput(ev.endTime),
                    registrationDeadline: toInput(ev.registrationDeadline),
                    capacity: ev.capacity != null ? String(ev.capacity) : '',
                })
            })
            .catch((e) => setError(e.message))
            .finally(() => setLoading(false))
    }, [id, editing])

    function set(field) {
        return (e) => setForm({ ...form, [field]: e.target.value })
    }

    async function handleSubmit(e) {
        e.preventDefault()
        setError('')
        const problem = validate(form)
        if (problem) {
            setError(problem)
            return
        }
        setBusy(true)
        const body = {
            name: form.name,
            venue: form.venue,
            description: form.description,
            category: form.category,
            startTime: toApi(form.startTime),
            endTime: toApi(form.endTime),
            registrationDeadline: toApi(form.registrationDeadline),
            capacity: form.capacity ? Number(form.capacity) : null,
        }
        try {
            if (editing) await api('/events/' + id, { method: 'PUT', body })
            else await api('/events', { method: 'POST', body })
            navigate('/organiser')
        } catch (err) {
            setError(err.message)
        } finally {
            setBusy(false)
        }
    }

    if (loading) return <p className="text-slate-400">Loading...</p>

    const input = 'w-full rounded-lg bg-slate-800 border border-slate-700 px-3 py-2 text-white focus:outline-none focus:border-indigo-400'
    const label = 'block text-sm text-slate-400 mb-1'

    return (
        <div className="max-w-2xl mx-auto">
            <Link to="/organiser" className="text-sm text-indigo-300 hover:underline">← Back to dashboard</Link>
            <div className="mt-4 rounded-2xl border border-slate-700 metal p-8">
                <h1 className="text-2xl font-bold">{editing ? 'Edit event' : 'Create event'}</h1>
                <form onSubmit={handleSubmit} className="mt-6 space-y-4">
                    <div>
                        <label className={label}>Name</label>
                        <input className={input} value={form.name} onChange={set('name')} required minLength={3} maxLength={100} />
                    </div>
                    <div>
                        <label className={label}>Venue</label>
                        <input className={input} value={form.venue} onChange={set('venue')} required minLength={3} maxLength={150} />
                    </div>
                    <div>
                        <label className={label}>Description</label>
                        <textarea className={input} rows={4} value={form.description} onChange={set('description')} maxLength={2000} />
                    </div>
                    <div className="grid gap-4 sm:grid-cols-2">
                        <div>
                            <label className={label}>Category</label>
                            <select className={input} value={form.category} onChange={set('category')}>
                                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
                            </select>
                        </div>
                        <div>
                            <label className={label}>Capacity (empty = unlimited)</label>
                            <input className={input} type="number" min="1" max="100000" value={form.capacity} onChange={set('capacity')} />
                        </div>
                        <div>
                            <label className={label}>Starts</label>
                            <input className={input} type="datetime-local" value={form.startTime}
                                   onChange={set('startTime')} required />
                        </div>
                        <div>
                            <label className={label}>Ends</label>
                            <input className={input} type="datetime-local" value={form.endTime}
                                   min={form.startTime || undefined}
                                   onChange={set('endTime')} required />
                        </div>
                        <div className="sm:col-span-2">
                            <label className={label}>Registration deadline</label>
                            <input className={input} type="datetime-local" value={form.registrationDeadline}
                                   max={form.startTime || undefined}
                                   onChange={set('registrationDeadline')} />
                        </div>
                    </div>
                    <p className="text-xs text-slate-500">
                        All times are Japan Standard Time (JST). The registration deadline must be before the start,
                        and the end must be after the start.
                    </p>
                    {error && <p className="text-sm text-red-400">{error}</p>}
                    <button disabled={busy}
                            className="w-full rounded-lg bg-indigo-500 py-2 font-medium hover:bg-indigo-400 disabled:opacity-50">
                        {busy ? 'Saving...' : editing ? 'Save changes' : 'Create event (as draft)'}
                    </button>
                    {!editing && (
                        <p className="text-xs text-slate-500">New events start as drafts. Publish them from the dashboard.</p>
                    )}
                </form>
            </div>
        </div>
    )
}