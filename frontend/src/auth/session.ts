import type { Role } from './roles'

export interface Session {
  token: string
  userId: number
  email: string
  role: Role
  expiresAt: number
}

const KEY = 'vendora.session'

// localStorage survives a page refresh, which keeps the user logged in.
export function saveSession(session: Session) {
  localStorage.setItem(KEY, JSON.stringify(session))
}

export function clearSession() {
  localStorage.removeItem(KEY)
}

// Returns null when nobody is logged in or the token has expired.
export function loadSession(): Session | null {
  try {
    const session = JSON.parse(localStorage.getItem(KEY) ?? 'null') as Session | null
    if (session?.token && session.expiresAt > Date.now()) return session
  } catch {
    // Damaged data is treated the same as being logged out.
  }
  clearSession()
  return null
}
