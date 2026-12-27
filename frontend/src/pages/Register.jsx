import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Register() {
    const { register } = useAuth()
    const navigate = useNavigate()
    const [name, setName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    async function handleSubmit(e) {
        e.preventDefault()
        setError('')
        setBusy(true)
        try {
            await register(name, email, password)
            navigate('/')
        } catch (err) {
            setError(err.message)
        } finally {
            setBusy(false)
        }
    }

    const input = 'w-full rounded-lg bg-slate-800 border border-slate-700 px-3 py-2 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-400'

    return (
        <div className="max-w-md mx-auto mt-16 rounded-2xl bg-slate-800/60 border border-slate-700 p-8">
            <h1 className="text-2xl font-bold mb-6">Create your account</h1>
            <form onSubmit={handleSubmit} className="space-y-4">
                <input className={input} placeholder="Full name" value={name}
                       onChange={(e) => setName(e.target.value)} required />
                <input className={input} type="email" placeholder="Email" value={email}
                       onChange={(e) => setEmail(e.target.value)} required />
                <input className={input} type="password" placeholder="Password (at least 8 characters)" value={password}
                       onChange={(e) => setPassword(e.target.value)} required minLength={8} />
                {error && <p className="text-sm text-red-400">{error}</p>}
                <button disabled={busy}
                        className="w-full rounded-lg bg-indigo-500 py-2 font-medium hover:bg-indigo-400 disabled:opacity-50">
                    {busy ? 'Creating...' : 'Sign up'}
                </button>
            </form>
            <p className="mt-4 text-sm text-slate-400">
                Already registered? <Link to="/login" className="text-indigo-400 hover:underline">Log in</Link>
            </p>
        </div>
    )
}