// '/api' is forwarded to the backend by vite.config.js locally and vercel.json in production
const BASE = '/api'

export const getToken = () => localStorage.getItem('gathr_token')

export function loadUser() {
    try {
        return JSON.parse(localStorage.getItem('gathr_user'))
    } catch {
        return null
    }
}

export function saveSession(token, user) {
    localStorage.setItem('gathr_token', token)
    localStorage.setItem('gathr_user', JSON.stringify(user))
}

export function clearSession() {
    localStorage.removeItem('gathr_token')
    localStorage.removeItem('gathr_user')
}

async function request(path, { method = 'GET', body, auth = true } = {}) {
    const headers = {}
    if (body) headers['Content-Type'] = 'application/json'
    const token = auth ? getToken() : null
    if (token) headers.Authorization = 'Bearer ' + token

    let res
    try {
        res = await fetch(BASE + path, { method, headers, body: body ? JSON.stringify(body) : undefined })
    } catch {
        throw new Error('Cannot reach the server. Check your connection and try again.')
    }
    if (res.ok) return res

    // Show the server's own message, never just the status name
    const data = await res.json().catch(() => null)
    const message = data?.message || (res.status >= 502
        ? 'The server is starting or unavailable. Try again in a minute.'
        : `Request failed (${res.status})`)

    if (res.status === 401 && token) {
        clearSession()
        window.dispatchEvent(new StorageEvent('storage', { key: null })) // AuthContext logs out
    }
    const error = new Error(message)
    error.status = res.status
    throw error
}

export async function api(path, options) {
    const res = await request(path, options)
    const text = await res.text()
    return text ? JSON.parse(text) : null
}

export async function apiBlobUrl(path) {
    const res = await request(path)
    return URL.createObjectURL(await res.blob())
}
