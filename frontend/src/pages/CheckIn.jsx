import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

export default function CheckIn() {
    const [code, setCode] = useState('')
    const [busy, setBusy] = useState(false)
    const [result, setResult] = useState(null)
    const [history, setHistory] = useState([])

    async function handleSubmit(e) {
        e.preventDefault()
        const trimmed = code.trim()
        if (!trimmed) return
        setBusy(true)
        setResult(null)
        try {
            const data = await api('/tickets/check-in', { method: 'POST', body: { code: trimmed } })
            const entry = { ok: true, text: data.attendeeName + ' checked in for ' + data.eventName }
            setResult(entry)
            setHistory((h) => [entry, ...h].slice(0, 5))
        } catch (err) {
            const entry = { ok: false, text: err.message }
            setResult(entry)
            setHistory((h) => [entry, ...h].slice(0, 5))
        } finally {
            setBusy(false)
            setCode('')
        }
    }

    return (
        <div className="max-w-xl mx-auto">
            <Link to="/organiser" className="text-sm text-indigo-300 hover:underline">← Back to dashboard</Link>
            <div className="mt-4 rounded-2xl border border-slate-700 bg-slate-800/60 p-8">
                <h1 className="text-2xl font-bold">Ticket check-in</h1>
                <p className="mt-1 text-sm text-slate-400">Scan a ticket's QR code and paste or type the code here.</p>
                <form onSubmit={handleSubmit} className="mt-6 flex gap-3">
                    <input autoFocus value={code} onChange={(e) => setCode(e.target.value)}
                           placeholder="Ticket code"
                           className="flex-1 rounded-lg bg-slate-800 border border-slate-700 px-3 py-2 text-white focus:outline-none focus:border-indigo-400" />
                    <button disabled={busy}
                            className="rounded-lg bg-indigo-500 px-5 py-2 font-medium hover:bg-indigo-400 disabled:opacity-50">
                        {busy ? '...' : 'Check in'}
                    </button>
                </form>

                {result && (
                    <div className={'mt-6 rounded-xl p-4 text-center text-lg font-semibold ' +
                        (result.ok ? 'bg-emerald-500/20 text-emerald-300' : 'bg-red-500/20 text-red-300')}>
                        {result.ok ? '✓ ' : '✗ '}{result.text}
                    </div>
                )}

                {history.length > 1 && (
                    <div className="mt-6">
                        <p className="text-sm text-slate-400">Recent scans</p>
                        <ul className="mt-2 space-y-1 text-sm">
                            {history.slice(1).map((h, i) => (
                                <li key={i} className={h.ok ? 'text-emerald-300' : 'text-red-300'}>
                                    {h.ok ? '✓ ' : '✗ '}{h.text}
                                </li>
                            ))}
                        </ul>
                    </div>
                )}
            </div>
        </div>
    )
}