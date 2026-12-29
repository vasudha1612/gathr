import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Scene from '../components/Scene'
import Magnetic from '../components/Magnetic'
import { THEMES, DEFAULT_ACCENT, accentFor } from '../themes'

const CATEGORIES = Object.keys(THEMES)
const PROMPTS = [
    'tech events in Tokyo this weekend',
    '今週末の東京の技術イベント',
    'live music next month',
    'business meetups in Osaka',
]

function Chip({ label, active, accent, onClick }) {
    return (
        <Magnetic strength={0.25}>
            <button type="button" onClick={onClick}
                    className={'metal rounded-full px-4 py-2 text-xs font-bold uppercase tracking-[0.18em] transition ' +
                        (active ? 'text-[#0a0b0d]' : 'text-slate-300 hover:text-white')}
                    style={active ? { background: accent, borderColor: accent, boxShadow: `0 0 30px -6px ${accent}` } : undefined}>
                <span className="mr-2 inline-block h-1.5 w-1.5 rounded-full" style={{ background: active ? '#0a0b0d' : accent }} />
                {label}
            </button>
        </Magnetic>
    )
}

function EventCard({ event, index }) {
    const accent = accentFor(event.category)
    const date = event.startTime ? new Date(event.startTime) : null

    function move(e) {
        const r = e.currentTarget.getBoundingClientRect()
        e.currentTarget.style.setProperty('--mx', e.clientX - r.left + 'px')
        e.currentTarget.style.setProperty('--my', e.clientY - r.top + 'px')
    }

    return (
        <Link to={'/events/' + event.id} onMouseMove={move}
              style={{ animationDelay: Math.min(index, 8) * 60 + 'ms' }}
              className="metal-card group block animate-fade-up overflow-hidden rounded-2xl p-5">
            <Scene category={event.category} calm veil={false}
                   className="absolute inset-0 opacity-40 transition-opacity duration-300 group-hover:opacity-70" />
            <div className="absolute inset-x-0 top-0 h-[3px]" style={{ background: accent, boxShadow: `0 0 18px ${accent}` }} />
            <div className="relative flex gap-4">
                <div className="metal w-14 shrink-0 rounded-lg py-2 text-center">
                    {date ? (
                        <>
                            <p className="font-heading text-3xl font-extrabold leading-none">{date.getDate()}</p>
                            <p className="mt-1 text-[10px] font-bold uppercase tracking-widest" style={{ color: accent }}>
                                {date.toLocaleString(undefined, { month: 'short' })}
                            </p>
                        </>
                    ) : (
                        <p className="py-2 text-xs text-slate-400">TBA</p>
                    )}
                </div>
                <div className="min-w-0">
                    {event.category && (
                        <p className="text-[11px] font-bold uppercase tracking-[0.25em]" style={{ color: accent }}>{event.category}</p>
                    )}
                    <h3 className="mt-1 font-heading text-2xl font-extrabold uppercase leading-none tracking-wide">{event.name}</h3>
                    <p className="mt-2 truncate text-sm text-slate-400">{event.venue}</p>
                    {event.capacity != null && <p className="mt-3 text-xs text-slate-500">{event.capacity} spots</p>}
                </div>
            </div>
        </Link>
    )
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
    const [promptIndex, setPromptIndex] = useState(0)

    useEffect(() => {
        const t = setInterval(() => setPromptIndex((i) => (i + 1) % PROMPTS.length), 3200)
        return () => clearInterval(t)
    }, [])

    function buildParams(over = {}) {
        const v = { text, category, location, from, to, sort, ...over }
        const p = new URLSearchParams()
        if (v.text) p.set('q', v.text)
        if (v.category) p.set('category', v.category)
        if (v.location) p.set('location', v.location)
        if (v.from) p.set('from', v.from)
        if (v.to) p.set('to', v.to)
        p.set('sort', v.sort)
        return p
    }

    async function loadEvents(params) {
        setLoading(true)
        setError('')
        setAiInfo(null)
        try {
            setEvents(await api('/events?' + params.toString(), { auth: false }))
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    function normalSearch(e) {
        if (e) e.preventDefault()
        loadEvents(buildParams())
    }

    function pickCategory(c) {
        const next = c === category ? '' : c
        setCategory(next)
        loadEvents(buildParams({ category: next }))
    }

    async function aiSearch() {
        if (!text.trim()) return
        setLoading(true)
        setError('')
        try {
            const data = await api('/events/ai-search?query=' + encodeURIComponent(text))
            setEvents(data.events)
            setAiInfo({ aiUsed: data.aiUsed, filters: data.filters, note: data.note })
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadEvents(new URLSearchParams({ sort: 'date' }))
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [])

    const accent = category ? accentFor(category) : DEFAULT_ACCENT
    const field = 'rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-white focus:outline-none focus:border-white/40'
    const chips = aiInfo ? Object.entries(aiInfo.filters).filter(([, v]) => v) : []

    return (
        <div>
            <Scene category={category} className="fixed inset-0 -z-10" />

            <section className="animate-fade-up pb-10 pt-6 text-center">
                <p className="text-xs font-semibold uppercase tracking-[0.4em] text-slate-400">Gathr · ギャザー</p>
                <h1 className="chrome-text mt-4 font-sans text-[clamp(2.4rem,6vw,4.5rem)] font-semibold leading-[1.05] tracking-tight">
                    What's your scene?
                </h1>
                <p className="mt-3 text-lg text-slate-400">あなたのシーンは？ Pick a mood, or just ask.</p>

                <div className="mt-8 flex flex-wrap justify-center gap-3">
                    {CATEGORIES.map((c) => (
                        <Chip key={c} label={THEMES[c].label} active={category === c}
                              accent={THEMES[c].accent} onClick={() => pickCategory(c)} />
                    ))}
                </div>

                <form onSubmit={normalSearch} className="mx-auto mt-8 max-w-2xl">
                    <div className="metal flex items-center gap-2 rounded-2xl p-2">
                        <input value={text} onChange={(e) => setText(e.target.value)}
                               placeholder={'Ask Gathr: ' + PROMPTS[promptIndex]}
                               className="min-w-0 flex-1 bg-transparent px-3 py-2 text-white placeholder-slate-500 focus:outline-none" />
                        <button type="submit" className="rounded-xl px-4 py-2 text-sm text-slate-200 transition hover:bg-white/10">
                            Search
                        </button>
                        {user ? (
                            <Magnetic>
                                <button type="button" onClick={aiSearch}
                                        className="rounded-xl px-4 py-2 text-sm font-bold text-[#0a0b0d] transition hover:brightness-110"
                                        style={{ background: accent }}>
                                    Ask AI
                                </button>
                            </Magnetic>
                        ) : (
                            <Link to="/login" className="rounded-xl border border-white/20 px-4 py-2 text-sm text-slate-200 hover:bg-white/10">
                                Log in for AI
                            </Link>
                        )}
                    </div>

                    <details className="mt-4 text-left">
                        <summary className="cursor-pointer text-center text-sm text-slate-400 hover:text-white">More filters</summary>
                        <div className="mt-3 flex flex-wrap justify-center gap-3">
                            <input className={field} placeholder="Location" value={location} onChange={(e) => setLocation(e.target.value)} />
                            <input className={field} type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
                            <input className={field} type="date" value={to} onChange={(e) => setTo(e.target.value)} />
                            <select className={field} value={sort} onChange={(e) => setSort(e.target.value)}>
                                <option value="date">Soonest first</option>
                                <option value="name">Name A-Z</option>
                            </select>
                            <button type="submit" className="rounded-lg bg-white/10 px-4 py-2 text-sm hover:bg-white/15">Apply</button>
                        </div>
                    </details>
                </form>
            </section>

            {aiInfo && (
                <div className="mb-6 flex animate-fade-up flex-wrap items-center justify-center gap-2 text-sm">
                    <span className="text-slate-400">{aiInfo.aiUsed ? 'I heard:' : (aiInfo.note || 'AI is unavailable') + ' Showing a plain name search instead.'}</span>
                    {chips.map(([k, v]) => (
                        <span key={k} className="metal rounded-full px-3 py-1 text-xs" style={{ color: accent }}>
              {k}: {String(v)}
            </span>
                    ))}
                </div>
            )}

            {error && <p className="text-center text-red-400">{error}</p>}
            {loading && <p className="text-center text-slate-400">Tuning in...</p>}
            {!loading && !error && events.length === 0 && (
                <p className="text-center text-slate-400">Nothing here yet. Try another scene.</p>
            )}

            {!loading && (
                <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                    {events.map((ev, i) => <EventCard key={ev.id} event={ev} index={i} />)}
                </div>
            )}
        </div>
    )
}