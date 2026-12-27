import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, apiBlobUrl } from '../api'
import TicketCard from '../components/TicketCard'

function QrImage({ ticketId }) {
    const [url, setUrl] = useState(null)

    useEffect(() => {
        let objectUrl = null
        let cancelled = false
        apiBlobUrl('/tickets/' + ticketId + '/qr')
            .then((u) => {
                if (cancelled) URL.revokeObjectURL(u)
                else { objectUrl = u; setUrl(u) }
            })
            .catch(() => {})
        return () => {
            cancelled = true
            if (objectUrl) URL.revokeObjectURL(objectUrl)
        }
    }, [ticketId])

    if (!url) return <div className="h-40 w-40 animate-pulse rounded-xl bg-white/10" />
    return <img src={url} alt="Ticket QR code" className="h-40 w-40 rounded-xl bg-white p-2" />
}

export default function Tickets() {
    const [items, setItems] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    async function load() {
        try {
            const [registrations, tickets] = await Promise.all([
                api('/registrations/me'),
                api('/tickets/me'),
            ])
            const byEvent = {}
            tickets.forEach((t) => { byEvent[t.eventId] = t })
            setItems(registrations.map((r) => ({ registration: r, ticket: byEvent[r.eventId] })))
        } catch (e) {
            setError(e.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => { load() }, [])

    async function cancel(registrationId) {
        if (!window.confirm('Cancel this registration?')) return
        setError('')
        try {
            await api('/registrations/' + registrationId, { method: 'DELETE' })
            await load()
        } catch (e) {
            setError(e.message)
        }
    }

    if (loading) return <p className="text-slate-400">Loading your tickets...</p>

    return (
        <div>
            <h1 className="font-heading text-4xl font-bold tracking-tight">My tickets</h1>
            <p className="mt-1 text-slate-400">Show the QR code at the door.</p>
            {error && <p className="mt-4 text-red-400">{error}</p>}
            {items.length === 0 && (
                <p className="mt-8 text-slate-400">
                    No tickets yet. <Link to="/" className="text-indigo-300 hover:underline">Find an event</Link>
                </p>
            )}
            <div className="mt-8 space-y-6">
                {items.map(({ registration, ticket }, i) => {
                    const status = ticket ? ticket.status : registration.status
                    const active = registration.status === 'CONFIRMED' && ticket && ticket.status !== 'CANCELLED'
                    return (
                        <TicketCard
                            key={registration.id}
                            index={i}
                            eventId={registration.eventId}
                            eventName={registration.eventName}
                            status={status}
                            code={ticket ? ticket.code : null}
                            registeredAt={registration.createdAt}
                            qr={active ? <QrImage ticketId={ticket.id} /> : null}
                            onCancel={active && ticket.status === 'VALID' ? () => cancel(registration.id) : null}
                        />
                    )
                })}
            </div>
        </div>
    )
}