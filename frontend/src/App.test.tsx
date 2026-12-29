import { cleanup, render, screen } from '@testing-library/react'
import { AxiosError, type AxiosAdapter, type AxiosResponse } from 'axios'
import { MemoryRouter } from 'react-router'
import { afterEach, expect, test } from 'vitest'
import { App } from './App'
import { api, errorMessage } from './api/client'
import { AuthProvider } from './auth/AuthProvider'
import type { Role } from './auth/roles'
import { loadSession, saveSession } from './auth/session'

afterEach(() => {
  cleanup()
  localStorage.clear()
})

// Opens the app at a path, optionally logged in with a role.
function open(path: string, role?: Role, expiresAt = Date.now() + 60_000) {
  if (role) saveSession({ token: 't', userId: 1, email: 'a@campus.edu', role, expiresAt })
  render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider>
        <App />
      </AuthProvider>
    </MemoryRouter>,
  )
  return screen.getByRole('heading', { level: 1 }).textContent
}

test('visitors are sent to login', () => {
  expect(open('/marketplace')).toBe('Log in')
})

test('a saved session keeps the user logged in', () => {
  expect(open('/marketplace', 'STUDENT')).toBe('Marketplace')
})

test('an expired session is removed', () => {
  expect(open('/', 'STUDENT', Date.now() - 1)).toBe('Log in')
  expect(loadSession()).toBeNull()
})

test('logged-in users skip the login page', () => {
  expect(open('/login', 'STUDENT')).toBe('Welcome to Vendora')
})

test.each<[Role, string, string]>([
  ['STUDENT', '/admin/users', 'No access'],
  ['ADMIN', '/admin/users', 'Manage users'],
  ['MAINTENANCE_STAFF', '/staff/tickets', 'Ticket queue'],
  ['MAINTENANCE_STAFF', '/staff/pickups', 'No access'],
  ['APP_REPRESENTATIVE', '/representative', 'Representative'],
])('%s opening %s sees "%s"', (role, path, heading) => {
  expect(open(path, role)).toBe(heading)
})

test('errorMessage uses the backend message', () => {
  const response = { status: 409, data: { message: 'Email is already registered' } } as AxiosResponse
  expect(errorMessage(new AxiosError('x', 'y', undefined, undefined, response))).toBe('Email is already registered')
  expect(errorMessage(new AxiosError('Network Error'))).toContain('Cannot reach the server')
})

test('a 401 from the server logs the user out', async () => {
  open('/marketplace', 'STUDENT')
  // This fake adapter answers every request with 401, like a rejected token would.
  const adapter: AxiosAdapter = (config) =>
    Promise.reject(new AxiosError('x', 'y', config, null, { status: 401, data: {} } as AxiosResponse))
  await expect(api.get('/api/users/profile', { adapter })).rejects.toThrow()
  expect(await screen.findByRole('heading', { name: 'Log in' })).toBeTruthy()
  expect(loadSession()).toBeNull()
})
