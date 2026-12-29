import axios from 'axios'
import { loadSession } from '../auth/session'

// Every request goes through the API gateway.
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080',
  timeout: 20_000,
})

// Before each request: attach the JWT if the user is logged in.
api.interceptors.request.use((config) => {
  const session = loadSession()
  if (session) config.headers.Authorization = `Bearer ${session.token}`
  return config
})

// Calls onUnauthorized when the server rejects our token. Returns a cleanup function.
export function watchUnauthorized(onUnauthorized: () => void) {
  const id = api.interceptors.response.use(undefined, (error) => {
    // A 401 from login only means a wrong password, so it is ignored here.
    const isLogin = error.config?.url === '/api/auth/login'
    if (error.response?.status === 401 && !isLogin) onUnauthorized()
    return Promise.reject(error)
  })
  return () => api.interceptors.response.eject(id)
}

// Turns any failed request into one message the UI can show.
export function errorMessage(error: unknown): string {
  if (!axios.isAxiosError(error)) return 'Something went wrong. Please try again.'
  if (!error.response) return 'Cannot reach the server. Please check that it is running.'
  if (error.response.status === 503) return 'This service is unavailable right now. Please try again shortly.'
  return error.response.data?.message || 'Something went wrong. Please try again.'
}
