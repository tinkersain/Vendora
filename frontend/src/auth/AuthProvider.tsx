import { useCallback, useEffect, useState, type ReactNode } from 'react'
import * as authApi from '../api/auth'
import { watchUnauthorized } from '../api/client'
import { AuthContext } from './auth-context'
import { clearSession, loadSession, saveSession, type Session } from './session'

export function AuthProvider({ children }: { children: ReactNode }) {
  // Reading the saved session first keeps the user logged in after a refresh.
  const [session, setSession] = useState<Session | null>(loadSession)

  const logout = useCallback(() => {
    clearSession()
    setSession(null)
  }, [])

  // Log out automatically when the server says the token is no longer valid.
  useEffect(() => watchUnauthorized(logout), [logout])

  const login = useCallback(async (email: string, password: string) => {
    const data = await authApi.login(email, password)
    const next: Session = {
      token: data.accessToken,
      userId: data.userId,
      email: data.email,
      role: data.role,
      expiresAt: Date.now() + data.expiresIn,
    }
    saveSession(next)
    setSession(next)
  }, [])

  return <AuthContext value={{ session, login, logout }}>{children}</AuthContext>
}
