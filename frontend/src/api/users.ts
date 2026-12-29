import axios from 'axios'
import type { Role } from '../auth/roles'
import { api } from './client'

export const ACCOUNT_STATUSES = ['ACTIVE', 'INACTIVE', 'SUSPENDED'] as const
export type AccountStatus = (typeof ACCOUNT_STATUSES)[number]

export interface User {
  id: number
  fullName: string
  email: string
  phone: string | null
  registrationNumber: string | null
  role: Role
  accountStatus: AccountStatus
  createdAt: string
}

// The backend sends long lists in this shape, one page at a time.
export interface Page<T> {
  content: T[]
  page: { number: number; size: number; totalElements: number; totalPages: number }
}

export interface Application {
  id: number
  userId: number
  userName: string | null
  userEmail: string | null
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  reason: string | null
  createdAt: string
  approvedAt: string | null
}

export async function getProfile() {
  return (await api.get<User>('/api/users/profile')).data
}

export async function updateProfile(profile: { fullName: string; phone: string }) {
  return (await api.put<User>('/api/users/profile', profile)).data
}

export async function changePassword(currentPassword: string, newPassword: string) {
  await api.put('/api/users/password', { currentPassword, newPassword })
}

// Remembers names already asked for, so a list does not request the same user twice.
const userNames = new Map<number, Promise<string>>()

export function getUserName(id: number) {
  let name = userNames.get(id)
  if (!name) {
    name = api.get<User>(`/api/users/${id}`).then(({ data }) => data.fullName)
    userNames.set(id, name)
    // Forget failed requests, so the next page can try again.
    name.catch(() => userNames.delete(id))
  }
  return name
}

// An empty role or status means "show all".
export async function listUsers(role: Role | '', status: AccountStatus | '', page: number) {
  const params = { role: role || undefined, status: status || undefined, page }
  return (await api.get<Page<User>>('/api/users', { params })).data
}

export async function setUserRole(id: number, role: Role) {
  return (await api.patch<User>(`/api/users/${id}/role`, null, { params: { role } })).data
}

export async function setUserStatus(id: number, status: AccountStatus) {
  return (await api.patch<User>(`/api/users/${id}/status`, null, { params: { status } })).data
}

// Returns null when the user has not applied yet (the backend answers 404).
export async function getMyApplication() {
  try {
    return (await api.get<Application>('/api/users/representative/status')).data
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status === 404) return null
    throw error
  }
}

export async function applyAsRepresentative(reason: string) {
  return (await api.post<Application>('/api/users/representative/apply', { reason })).data
}

export async function listApplications() {
  return (await api.get<Application[]>('/api/users/representative/all')).data
}

export async function reviewApplication(id: number, status: 'APPROVED' | 'REJECTED') {
  return (await api.patch<Application>(`/api/users/representative/${id}/status`, null, { params: { status } })).data
}
