import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Login() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    async function handleSubmit(e) {
        e.preventDefault()
        setError('')
        setBusy(true)
        try {
            await login(email, password)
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
            <h1 className="text-2xl font-bold mb-6">Welcome back</h1>
            <form onSubmit={handleSubmit} className="space-y-4">
                <input className={input} type="email" placeholder="Email" value={email}
                       onChange={(e) => setEmail(e.target.value)} required />
                <input className={input} type="password" placeholder="Password" value={password}
                       onChange={(e) => setPassword(e.target.value)} required />
                {error && <p className="text-sm text-red-400">{error}</p>}
                <button disabled={busy}
                        className="w-full rounded-lg bg-indigo-500 py-2 font-medium hover:bg-indigo-400 disabled:opacity-50">
                    {busy ? 'Logging in...' : 'Log in'}
                </button>
            </form>
            <p className="mt-4 text-sm text-slate-400">
                New here? <Link to="/register" className="text-indigo-400 hover:underline">Create an account</Link>
            </p>
        </div>
    )
}