import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { AxiosError, type AxiosAdapter, type AxiosResponse } from 'axios'
import { MemoryRouter } from 'react-router'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { App } from './App'
import { api, errorMessage } from './api/client'
import { AuthProvider } from './auth/AuthProvider'
import type { Role } from './auth/roles'
import { loadSession, saveSession } from './auth/session'

// Answers every request from this list, so tests never need a running backend.
let replies: Record<string, unknown> = {}
const requests: string[] = []

beforeEach(() => {
  replies = {}
  requests.length = 0
  api.defaults.adapter = async (config) => {
    const key = `${config.method?.toUpperCase()} ${api.getUri(config).replace(/^https?:\/\/[^/]+/, '')}`
    requests.push(key)
    const status = key in replies ? 200 : 404
    const response = { status, data: replies[key], headers: {}, config, statusText: '' } as AxiosResponse
    if (status === 404) throw new AxiosError('x', 'y', config, null, response)
    return response
  }
})

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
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

const asha = { id: 7, fullName: 'Asha', email: 'asha@campus.edu', role: 'STUDENT', accountStatus: 'ACTIVE' }

test('a role change is saved only after the admin confirms', async () => {
  replies['GET /api/users?page=0'] = { content: [asha], page: { number: 0, totalPages: 1, totalElements: 1 } }
  replies['PATCH /api/users/7/role?role=FACULTY'] = { ...asha, role: 'FACULTY' }
  open('/admin/users', 'ADMIN')
  const select = (await screen.findByLabelText('Role of Asha')) as HTMLSelectElement

  const confirm = vi.spyOn(window, 'confirm').mockReturnValue(false)
  fireEvent.change(select, { target: { value: 'FACULTY' } })
  expect(requests.some((request) => request.startsWith('PATCH'))).toBe(false)
  expect(select.value).toBe('STUDENT')

  confirm.mockReturnValue(true)
  fireEvent.change(select, { target: { value: 'FACULTY' } })
  await vi.waitFor(() => expect(select.value).toBe('FACULTY'))
})

test('a student who has not applied sees the form, then the status', async () => {
  replies['POST /api/users/representative/apply'] = { id: 1, approvalStatus: 'PENDING', createdAt: '2026-01-01T10:00:00' }
  open('/representative', 'STUDENT')
  fireEvent.change(await screen.findByRole('textbox'), { target: { value: 'I want to help' } })
  fireEvent.click(screen.getByRole('button', { name: 'Send application' }))
  expect(await screen.findByText('Pending')).toBeTruthy()
})

test('after a logout, the next user starts at home', async () => {
  replies['POST /api/auth/login'] = { accessToken: 't', userId: 2, email: 'b@campus.edu', role: 'STUDENT', expiresIn: 60_000 }
  open('/admin/users', 'ADMIN')
  fireEvent.click(screen.getByRole('button', { name: 'Log out' }))
  fireEvent.change(await screen.findByLabelText('Email'), { target: { value: 'b@campus.edu' } })
  fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'x' } })
  fireEvent.click(screen.getByRole('button', { name: 'Log in' }))
  expect(await screen.findByRole('heading', { name: 'Welcome to Vendora' })).toBeTruthy()
})
