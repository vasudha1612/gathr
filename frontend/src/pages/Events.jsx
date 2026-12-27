import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'

const CATEGORIES = ['TECH', 'MUSIC', 'BUSINESS', 'SPORTS', 'ARTS', 'OTHER']

const ACCENT = {
    TECH: 'from-indigo-400 to-violet-400',
    MUSIC: 'from-fuchsia-400 to-pink-400',
    BUSINESS: 'from-amber-300 to-orange-400',
    SPORTS: 'from-emerald-300 to-teal-400',
    ARTS: 'from-rose-300 to-red-400',
    OTHER: 'from-slate-300 to-slate-500',
}

function EventCard({ event, index }) {
    const date = event.startTime ? new Date(event.startTime) : null
    const accent = ACCENT[event.category] || ACCENT.OTHER

    return (
        <Link to={'/events/' + event.id}
              style={{ animationDelay: Math.min(index, 8) * 60 + 'ms' }}
              className="group relative block animate-fade-up overflow-hidden rounded-2xl border border-white/10 bg-white/[0.04] p-5 transition duration-300 hover:-translate-y-1 hover:border-white/25 hover:bg-white/[0.07] hover:shadow-[0_20px_50px_-20px_rgba(99,102,241,0.55)]">
            <div className={'absolute inset-x-0 top-0 h-1 bg-gradient-to-r ' + accent} />
            <div className="flex gap-4">
                <div className="w-14 shrink-0 rounded-xl bg-white/5 py-2 text-center">
                    {date ? (
                        <>
                            <p className="font-heading text-2xl font-bold leading-none">{date.getDate()}</p>
                            <p className="mt-1 text-xs uppercase tracking-wider text-slate-400">
                                {date.toLocaleString(undefined, { month: 'short' })}
                            </p>
                        </>
                    ) : (
                        <p className="py-2 text-xs text-slate-400">TBA</p>
                    )}
                </div>
                <div className="min-w-0">
                    {event.category && (
                        <p className="text-[11px] font-bold uppercase tracking-[0.2em] text-slate-400">{event.category}</p>
                    )}
                    <h3 className="mt-1 font-heading text-lg font-bold leading-snug group-hover:text-indigo-200 transition">
                        {event.name}
                    </h3>
                    <p className="mt-1 truncate text-sm text-slate-400">{event.venue}</p>
                    {event.capacity != null && (
                        <p className="mt-3 text-xs text-slate-500">{event.capacity} spots</p>
                    )}
                </div>
            </div>
        </Link>
    )
}

function SkeletonCard() {
    return <div className="h-32 animate-pulse rounded-2xl border border-white/10 bg-white/[0.04]" />
}

export default function Events() {
    const { user } = useAuth()
    const [text, setText] = useState('')
    const [category, setCategory] = useState('')
    const [location, setLocation] = useState('')
    const [from, setFrom] = useState('')
    const [to, setTo] = useState('')
    const [sort, setSort] = useState('date')
    const [events, setEvents] = useState([])
    const [aiInfo, setAiInfo] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    async function loadEvents(params) {
        setLoading(true)
        setError('')
        setAiInfo(null)
        try {
            const data = await api('/events?' + params.toString(), { auth: false })
            setEvents(data)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    function normalSearch(e) {
        if (e) e.preventDefault()
        const params = new URLSearchParams()
        if (text) params.set('q', text)
        if (category) params.set('category', category)
        if (location) params.set('location', location)
        if (from) params.set('from', from)
        if (to) params.set('to', to)
        params.set('sort', sort)
        loadEvents(params)
    }

    async function aiSearch() {
        if (!text.trim()) return
        setLoading(true)
        setError('')
        try {
            const data = await api('/events/ai-search?query=' + encodeURIComponent(text))
            setEvents(data.events)
            setAiInfo({ aiUsed: data.aiUsed, filters: data.filters })
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadEvents(new URLSearchParams({ sort: 'date' }))
    }, [])

    const field = 'rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-white focus:outline-none focus:border-indigo-400/60'
    const chips = aiInfo ? Object.entries(aiInfo.filters).filter(([, v]) => v) : []

    return (
        <div>
            <section className="animate-fade-up pb-10 pt-4 text-center">
                <p className="text-xs uppercase tracking-[0.35em] text-indigo-300/80">Events · イベント</p>
                <h1 className="mt-4 font-heading text-5xl font-bold leading-[1.05] tracking-tight sm:text-6xl">
                    Find your next{' '}
                    <span className="bg-gradient-to-r from-indigo-300 via-violet-300 to-fuchsia-300 bg-clip-text text-transparent">
            moment
          </span>
                </h1>
                <p className="mx-auto mt-4 max-w-xl text-slate-400">
                    Say what you're after, in English or 日本語. Try “tech events in Tokyo this weekend”.
                </p>

                <form onSubmit={normalSearch} className="mx-auto mt-8 max-w-2xl">
                    <div className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 p-2 backdrop-blur transition focus-within:border-indigo-400/60 focus-within:shadow-[0_0_45px_-12px_rgba(129,140,248,0.7)]">
                        <input value={text} onChange={(e) => setText(e.target.value)}
                               placeholder="Search events..."
                               className="min-w-0 flex-1 bg-transparent px-3 py-2 text-white placeholder-slate-500 focus:outline-none" />
                        <button type="submit"
                                className="rounded-xl px-4 py-2 text-sm text-slate-200 transition hover:bg-white/10">
                            Search
                        </button>
                        {user ? (
                            <button type="button" onClick={aiSearch}
                                    className="rounded-xl bg-gradient-to-r from-indigo-500 to-violet-500 px-4 py-2 text-sm font-medium shadow-lg shadow-indigo-500/25 transition hover:brightness-110">
                                ✦ Ask AI
                            </button>
                        ) : (
                            <Link to="/login"
                                  className="rounded-xl border border-indigo-400/50 px-4 py-2 text-sm text-indigo-200 transition hover:bg-indigo-500/10">
                                Log in for AI
                            </Link>
                        )}
                    </div>

                    <details className="mt-4 text-left">
                        <summary className="cursor-pointer text-center text-sm text-slate-400 hover:text-white">
                            Filters
                        </summary>
                        <div className="mt-3 flex flex-wrap justify-center gap-3">
                            <select className={field} value={category} onChange={(e) => setCategory(e.target.value)}>
                                <option value="">All categories</option>
                                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
                            </select>
                            <input className={field} placeholder="Location" value={location}
                                   onChange={(e) => setLocation(e.target.value)} />
                            <input className={field} type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
                            <input className={field} type="date" value={to} onChange={(e) => setTo(e.target.value)} />
                            <select className={field} value={sort} onChange={(e) => setSort(e.target.value)}>
                                <option value="date">Soonest first</option>
                                <option value="name">Name A-Z</option>
                            </select>
                            <button type="submit" className="rounded-lg bg-white/10 px-4 py-2 text-sm hover:bg-white/15">
                                Apply
                            </button>
                        </div>
                    </details>
                </form>
            </section>

            {aiInfo && (
                <div className="mb-6 flex animate-fade-up flex-wrap items-center justify-center gap-2 text-sm">
          <span className="text-slate-400">
            {aiInfo.aiUsed ? 'AI understood' : 'AI unavailable, plain name search'}
          </span>
                    {chips.map(([k, v]) => (
                        <span key={k} className="rounded-full border border-indigo-400/30 bg-indigo-400/10 px-3 py-1 text-xs text-indigo-200">
              {k}: {String(v)}
            </span>
                    ))}
                </div>
            )}

            {error && <p className="text-center text-red-400">{error}</p>}

            {loading && (
                <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                    {[0, 1, 2, 3, 4, 5].map((i) => <SkeletonCard key={i} />)}
                </div>
            )}

            {!loading && !error && events.length === 0 && (
                <p className="text-center text-slate-400">No events found. Try different words.</p>
            )}

            {!loading && (
                <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                    {events.map((ev, i) => <EventCard key={ev.id} event={ev} index={i} />)}
                </div>
            )}
        </div>
    )
}