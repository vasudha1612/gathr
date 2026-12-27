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
                'relative flex animate-fade-up flex-col rounded-3xl border border-white/10 bg-gradient-to-br from-white/[0.09] to-white/[0.02] backdrop-blur transition duration-300 hover:-translate-y-1 hover:shadow-[0_25px_60px_-25px_rgba(129,140,248,0.6)] sm:flex-row ' +
                (inactive ? 'opacity-60 grayscale' : '')
            }>
            <div className="flex-1 p-6 sm:p-8">
                <p className="text-xs uppercase tracking-[0.3em] text-indigo-300/80">Admit one</p>
                <Link to={'/events/' + eventId}
                      className="mt-2 block font-heading text-2xl font-bold transition hover:text-indigo-200">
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
            <div className="relative border-t border-dashed border-white/20 sm:border-l sm:border-t-0">
                <span className="absolute -left-3 -top-3 hidden h-6 w-6 rounded-full bg-[#07070d] sm:block" />
                <span className="absolute -bottom-3 -left-3 hidden h-6 w-6 rounded-full bg-[#07070d] sm:block" />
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