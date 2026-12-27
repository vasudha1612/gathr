import { createContext, useContext, useEffect ,useState } from 'react'
import { api, saveSession, clearSession, loadUser, getToken } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(loadUser)

    // When another tab logs in, logs out or switches account, follow it
    useEffect(() => {
        function onStorage(e) {
            if (e.key === 'gathr_user' || e.key === 'gathr_token' || e.key === null) {
                setUser(loadUser())
            }
        }
        window.addEventListener('storage', onStorage)
        return () => window.removeEventListener('storage', onStorage)
    }, [])
    async function login(email, password) {
        const data = await api('/auth/login', { method: 'POST', body: { email, password }, auth: false })
        saveSession(data.token, data.user)
        setUser(data.user)
        return data.user
    }

    async function register(name, email, password) {
        await api('/auth/register', { method: 'POST', body: { name, email, password }, auth: false })
        return login(email, password)
    }

    function logout() {
        clearSession()
        setUser(null)
    }

    function updateUser(newUser) {
        saveSession(getToken(), newUser)
        setUser(newUser)
    }

    const isOrganiser = user?.role === 'ORGANISER' || user?.role === 'ADMIN'

    return (
        <AuthContext.Provider value={{ user, login, register, logout, updateUser, isOrganiser }}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    return useContext(AuthContext)
}