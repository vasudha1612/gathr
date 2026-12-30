import { useEffect, useState } from 'react'
import { api } from '../api'
import { useAuth } from '../AuthContext'

export default function Profile() {
    const { user, updateUser } = useAuth()
    const [profile, setProfile] = useState(null)
    const [name, setName] = useState('')
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [reason, setReason] = useState('')
    const [sending, setSending] = useState(false)

    useEffect(() => {
        api('/users/me')
            .then((p) => { setProfile(p); setName(p.name) })
            .catch((e) => setError(e.message))
    }, [])

    async function handleSave(e) {
        e.preventDefault()
        setMessage('')
        setError('')
        try {
            const updated = await api('/users/me', { method: 'PUT', body: { name } })
            setProfile(updated)
            updateUser(updated)
            setMessage('Profile updated')
        } catch (err) {
            setError(err.message)
        }
    }

    async function handleApply(e) {
        e.preventDefault()
        setMessage('')
        setError('')
        setSending(true)
        try {
            await api('/organiser-applications', { method: 'POST', body: { reason } })
            setReason('')
            setMessage('Application sent. An admin will review it.')
        } catch (err) {
            setError(err.message)
        } finally {
            setSending(false)
        }
    }

    if (!profile && !error) return <p className="text-slate-400">Loading...</p>

    const input = 'w-full rounded-lg bg-slate-800 border border-slate-700 px-3 py-2 text-white focus:outline-none focus:border-indigo-400'

    return (
        <div className="max-w-md mx-auto mt-8 rounded-2xl border border-slate-700 metal p-8">
            <h1 className="text-2xl font-bold">Your profile</h1>
            {profile && (
                <form onSubmit={handleSave} className="mt-6 space-y-4">
                    <div>
                        <label className="text-sm text-slate-400">Email</label>
                        <p className="mt-1 text-slate-200">{profile.email}</p>
                    </div>
                    <div>
                        <label className="text-sm text-slate-400">Role</label>
                        <p className="mt-1 text-slate-200">{profile.role}</p>
                    </div>
                    <div>
                        <label className="text-sm text-slate-400">Name</label>
                        <input className={input + ' mt-1'} value={name} onChange={(e) => setName(e.target.value)} required maxLength={100} />
                    </div>
                    <button className="w-full rounded-lg bg-indigo-500 py-2 font-medium hover:bg-indigo-400">
                        Save changes
                    </button>
                </form>
            )}

            {profile?.role === 'ATTENDEE' && (
                <form onSubmit={handleApply} className="mt-8 border-t border-slate-700 pt-6">
                    <p className="text-sm text-slate-400">Want to host events? Tell us why.</p>
                    <textarea className={input + ' mt-2'} rows={3} maxLength={1000} required
                              value={reason} onChange={(e) => setReason(e.target.value)} />
                    <button disabled={sending}
                            className="mt-3 w-full rounded-lg border border-indigo-400 py-2 font-medium text-indigo-300 hover:bg-indigo-500/10 disabled:opacity-50">
                        {sending ? 'Sending...' : 'Apply to be an organiser'}
                    </button>
                </form>
            )}

            {profile && user && profile.role !== user.role && (
                <p className="mt-4 text-sm text-amber-300">Your role changed. Log out and log in again to use it.</p>
            )}

            {message && <p className="mt-4 text-sm text-emerald-400">{message}</p>}
            {error && <p className="mt-4 text-sm text-red-400">{error}</p>}
        </div>
    )
}