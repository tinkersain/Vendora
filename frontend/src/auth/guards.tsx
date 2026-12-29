import { useState } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from './auth-context'
import type { Role } from './roles'

// Only logged-in users may pass; others go to login and return here afterwards.
export function RequireAuth() {
  const { session } = useAuth()
  const location = useLocation()
  // After a logout, do not send the next person to the previous user's page.
  const [wasLoggedIn] = useState(session !== null)
  if (!session) return <Navigate to="/login" replace state={wasLoggedIn ? null : { from: location.pathname }} />
  return <Outlet />
}

// Only the listed roles may pass. The backend still checks permissions itself.
export function RequireRole({ roles }: { roles: Role[] }) {
  const { session } = useAuth()
  if (!session || !roles.includes(session.role)) return <Navigate to="/forbidden" replace />
  return <Outlet />
}

// Login and register are only for visitors who are not logged in.
export function GuestOnly() {
  const { session } = useAuth()
  const from = (useLocation().state as { from?: string } | null)?.from
  if (session) return <Navigate to={from ?? '/'} replace />
  return <Outlet />
}
