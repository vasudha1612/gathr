import { Link } from 'react-router-dom'

const STAMP = {
    VALID: { label: 'Valid', cls: 'border-emerald-400 text-emerald-300' },
    CONFIRMED: { label: 'Confirmed', cls: 'border-emerald-400 text-emerald-300' },
    CHECKED_IN: { label: 'Checked in', cls: 'border-sky-400 text-sky-300' },
    CANCELLED: { label: 'Cancelled', cls: 'border-slate-500 text-slate-400' },
}

export default function TicketCard({ eventId, eventName, status, code, registeredAt, qr, onCancel, index = 0 }) {
    const stamp = STAMP[status] || STAMP.CANCELLED
    const inactive = status === 'CANCELLED'

    return (
        <div
            style={{ animationDelay: index * 90 + 'ms' }}
            className={
                'metal brushed relative flex animate-fade-up flex-col rounded-3xl transition duration-300 hover:-translate-y-1 sm:flex-row ' +
                (inactive ? 'opacity-60 grayscale' : '')
            }>
            <div className="absolute inset-x-0 top-0 h-[3px] rounded-t-3xl bg-[#ff7a2f]" />

            <div className="flex-1 p-6 sm:p-8">
                <p className="text-xs font-bold uppercase tracking-[0.35em] text-[#ff7a2f]">Admit one</p>
                <Link to={'/events/' + eventId}
                      className="chrome-text mt-2 block font-heading text-4xl font-black uppercase leading-none tracking-wide">
                    {eventName}
                </Link>
                {registeredAt && (
                    <p className="mt-2 text-sm text-slate-400">
                        Registered {new Date(registeredAt).toLocaleDateString(undefined, { dateStyle: 'medium' })}
                    </p>
                )}
                <div className="mt-6 flex flex-wrap items-center gap-4">
          <span key={status}
                className={'inline-block animate-stamp rounded-md border-2 px-3 py-1 text-xs font-bold uppercase tracking-[0.2em] ' + stamp.cls}>
            {stamp.label}
          </span>
                    {onCancel && (
                        <button onClick={onCancel}
                                className="rounded-full border border-red-400/40 px-3 py-1 text-xs text-red-300 transition hover:bg-red-500/10">
                            Cancel registration
                        </button>
                    )}
                </div>
                {code && !inactive && (
                    <p className="mt-6 break-all font-mono text-[11px] text-slate-500">{code}</p>
                )}
            </div>

            {/* Perforated edge with the two notches */}
            <div className="relative border-t border-dashed border-white/25 sm:border-l sm:border-t-0">
                <span className="absolute -left-3 -top-3 hidden h-6 w-6 rounded-full bg-[#0a0b0d] sm:block" />
                <span className="absolute -bottom-3 -left-3 hidden h-6 w-6 rounded-full bg-[#0a0b0d] sm:block" />
            </div>

            <div className="flex items-center justify-center p-6 sm:p-8">
                {qr || (
                    <div className="grid h-40 w-40 place-items-center rounded-xl border border-dashed border-white/15 text-xs text-slate-500">
                        No QR
                    </div>
                )}
            </div>
        </div>
    )
}