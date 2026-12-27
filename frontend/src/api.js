const TOKEN_KEY = 'gathr_token'
const USER_KEY = 'gathr_user'

export function getToken() {
    try { return localStorage.getItem(TOKEN_KEY) } catch { return null }
}

export function saveSession(token, user) {
    try {
        localStorage.setItem(TOKEN_KEY, token)
        localStorage.setItem(USER_KEY, JSON.stringify(user))
    } catch { /* storage unavailable */ }
}

export function clearSession() {
    try {
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(USER_KEY)
    } catch { /* storage unavailable */ }
}

export function loadUser() {
    try { return JSON.parse(localStorage.getItem(USER_KEY)) } catch { return null }
}

function errorMessage(data, status) {
    if (typeof data === 'string' && data) return data
    if (data && typeof data === 'object') {
        if (data.message) return data.message
        if (!data.path) {
            const parts = Object.values(data).filter((v) => typeof v === 'string')
            if (parts.length) return parts.join(', ')
        }
        if (data.error) return data.error
    }
    return 'Request failed (' + status + ')'
}

// path example: '/events'. The Vite proxy forwards /api/... to http://localhost:8080/...
export async function api(path, { method = 'GET', body, auth = true } = {}) {
    const headers = {}
    const token = getToken()
    if (body !== undefined) headers['Content-Type'] = 'application/json'
    if (token && auth) headers.Authorization = 'Bearer ' + token

    let res
    try {
        res = await fetch('/api' + path, {
            method,
            headers,
            body: body !== undefined ? JSON.stringify(body) : undefined,
        })
    } catch {
        throw new Error('Cannot reach the server. Is the backend running?')
    }

    const text = await res.text()
    let data = null
    if (text) {
        try { data = JSON.parse(text) } catch { data = text }
    }

    if (!res.ok) {
        // An expired or invalid token: log out and go to the login page
        if (res.status === 401 && token && auth) {
            clearSession()
            window.location.href = '/login'
        }
        throw new Error(errorMessage(data, res.status))
    }
    return data
}

// Fetches an image that needs the login token and returns a URL the <img> tag can show
export async function apiBlobUrl(path) {
    const token = getToken()
    const res = await fetch('/api' + path, {
        headers: token ? { Authorization: 'Bearer ' + token } : {},
    })
    if (!res.ok) throw new Error('Could not load image')
    return URL.createObjectURL(await res.blob())
}