import { useEffect, useState } from 'react'
import { api } from '../api'

export default function AdminApplications() {
    const [items, setItems] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        api('/organiser-applications/pending').then(setItems).catch((e) => setError(e.message))
    }, [])

    async function review(id, decision) {
        setError('')
        try {
            await api(`/organiser-applications/${id}/review`, { method: 'PATCH', body: { decision } })
            setItems((list) => list.filter((a) => a.id !== id))
        } catch (e) {
            setError(e.message)
        }
    }

    return (
        <div className="mx-auto max-w-2xl space-y-4">
            <h1 className="text-2xl font-bold">Organiser applications</h1>
            {error && <p className="text-sm text-red-400">{error}</p>}
            {!items && !error && <p className="text-slate-400">Loading...</p>}
            {items?.length === 0 && <p className="text-slate-400">No pending applications.</p>}
            {items?.map((a) => (
                <div key={a.id} className="metal rounded-2xl p-5">
                    <p className="text-sm text-slate-400">Application #{a.id} · {a.applicantName} · {a.applicantEmail}</p>
                    <p className="mt-2 break-words">{a.reason}</p>
                    <div className="mt-3 flex gap-3">
                        <button className="rounded-lg bg-emerald-600 px-4 py-1.5 text-sm" onClick={() => review(a.id, 'APPROVED')}>Approve</button>
                        <button className="rounded-lg bg-white/10 px-4 py-1.5 text-sm" onClick={() => review(a.id, 'REJECTED')}>Reject</button>
                    </div>
                </div>
            ))}
        </div>
    )
}
