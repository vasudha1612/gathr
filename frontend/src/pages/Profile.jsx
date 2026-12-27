import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, saveSession } from '../api'
import { useAuth } from '../AuthContext'

export default function Profile() {
    const { updateUser } = useAuth()
    const navigate = useNavigate()
    const [profile, setProfile] = useState(null)
    const [name, setName] = useState('')
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [upgrading, setUpgrading] = useState(false)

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

    async function handleUpgrade() {
        if (!window.confirm('Become an organiser? You will be able to create and manage events.')) return
        setError('')
        setUpgrading(true)
        try {
            const data = await api('/users/me/become-organiser', { method: 'POST' })
            saveSession(data.token, data.user)   // the new token carries the new role
            updateUser(data.user)
            navigate('/organiser')
        } catch (err) {
            setError(err.message)
        } finally {
            setUpgrading(false)
        }
    }

    if (!profile && !error) return <p className="text-slate-400">Loading...</p>

    const input = 'w-full rounded-lg bg-slate-800 border border-slate-700 px-3 py-2 text-white focus:outline-none focus:border-indigo-400'

    return (
        <div className="max-w-md mx-auto mt-8 rounded-2xl border border-slate-700 bg-slate-800/60 p-8">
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
                        <input className={input + ' mt-1'} value={name} onChange={(e) => setName(e.target.value)} required />
                    </div>
                    <button className="w-full rounded-lg bg-indigo-500 py-2 font-medium hover:bg-indigo-400">
                        Save changes
                    </button>
                </form>
            )}

            {profile?.role === 'ATTENDEE' && (
                <div className="mt-8 border-t border-slate-700 pt-6">
                    <p className="text-sm text-slate-400">Want to host your own events?</p>
                    <button onClick={handleUpgrade} disabled={upgrading}
                            className="mt-3 w-full rounded-lg border border-indigo-400 py-2 font-medium text-indigo-300 hover:bg-indigo-500/10 disabled:opacity-50">
                        {upgrading ? 'Upgrading...' : 'Become an organiser'}
                    </button>
                </div>
            )}

            {message && <p className="mt-4 text-sm text-emerald-400">{message}</p>}
            {error && <p className="mt-4 text-sm text-red-400">{error}</p>}
        </div>
    )
}