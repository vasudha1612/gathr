import { useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

export default function CheckIn() {
    const [code, setCode] = useState('')
    const [busy, setBusy] = useState(false)
    const [result, setResult] = useState(null)
    const [history, setHistory] = useState([])
    const inputRef = useRef(null)

    async function handleSubmit(e) {
        e.preventDefault()
        const trimmed = code.trim()
        if (!trimmed) return
        setBusy(true)
        let entry
        try {
            const data = await api('/tickets/check-in', { method: 'POST', body: { code: trimmed } })
            entry = { ok: true, title: data.attendeeName, detail: 'Checked in · ' + data.eventName, at: Date.now() }
        } catch (err) {
            entry = { ok: false, title: 'Not allowed in', detail: err.message, at: Date.now() }
        }
        setResult(entry)
        setHistory((h) => [entry, ...h].slice(0, 6))
        setBusy(false)
        setCode('')
        if (inputRef.current) inputRef.current.focus()
    }

    const panel = !result
        ? 'border-white/10'
        : result.ok
            ? 'border-emerald-400/70 bg-emerald-500/10 shadow-[0_0_80px_-20px_rgba(52,211,153,0.7)]'
            : 'border-red-400/70 bg-red-500/10 shadow-[0_0_80px_-20px_rgba(248,113,113,0.7)]'

    return (
        <div className="mx-auto max-w-xl">
            <Link to="/organiser" className="text-sm text-slate-400 hover:text-white">← Back to dashboard</Link>

            <div className="metal brushed mt-4 rounded-3xl p-8">
                <p className="text-xs font-bold uppercase tracking-[0.35em] text-[#ff7a2f]">At the door</p>
                <h1 className="chrome-text mt-2 font-heading text-5xl font-black uppercase leading-none tracking-wide">
                    Check-in
                </h1>
                <p className="mt-3 text-sm text-slate-400">
                    Scan a ticket's QR code with any scanner app. It types the code here, and Enter checks it in.
                </p>

                <form onSubmit={handleSubmit} className="mt-6 flex gap-3">
                    <input ref={inputRef} autoFocus value={code} onChange={(e) => setCode(e.target.value)}
                           placeholder="Ticket code"
                           className="min-w-0 flex-1 rounded-lg border border-white/10 bg-white/5 px-3 py-2 font-mono text-sm text-white placeholder-slate-500 focus:border-white/40 focus:outline-none" />
                    <button disabled={busy}
                            className="rounded-lg bg-[#ff7a2f] px-5 py-2 font-bold text-[#0a0b0d] transition hover:brightness-110 disabled:opacity-50">
                        {busy ? '...' : 'Check in'}
                    </button>
                </form>

                <div className={'mt-6 min-h-52 rounded-2xl border-2 p-6 text-center transition-all duration-300 ' + panel}>
                    {!result && (
                        <p className="mt-16 text-slate-500">Waiting for the first ticket...</p>
                    )}
                    {result && (
                        <div key={result.at}>
                            <div className={'mx-auto grid h-24 w-24 animate-stamp place-items-center rounded-full border-4 text-6xl font-black ' +
                                (result.ok ? 'border-emerald-400 text-emerald-300' : 'border-red-400 text-red-300')}>
                                {result.ok ? '✓' : '✗'}
                            </div>
                            <p className={'mt-4 font-heading text-4xl font-black uppercase leading-none tracking-wide ' +
                                (result.ok ? 'text-emerald-300' : 'text-red-300')}>
                                {result.title}
                            </p>
                            <p className="mt-2 text-slate-300">{result.detail}</p>
                        </div>
                    )}
                </div>

                {history.length > 1 && (
                    <div className="mt-6">
                        <p className="text-xs font-bold uppercase tracking-[0.25em] text-slate-500">Recent scans</p>
                        <ul className="mt-2 space-y-1 text-sm">
                            {history.slice(1).map((h) => (
                                <li key={h.at} className={h.ok ? 'text-emerald-300' : 'text-red-300'}>
                                    {h.ok ? '✓ ' : '✗ '}{h.title}
                                    <span className="text-slate-500"> · {h.detail}</span>
                                </li>
                            ))}
                        </ul>
                    </div>
                )}
            </div>
        </div>
    )
}