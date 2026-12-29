import type { Role } from '../auth/roles'
import { api } from './client'

export interface LoginResponse {
  accessToken: string
  userId: number
  email: string
  role: Role
  expiresIn: number
}

export interface RegisterRequest {
  fullName: string
  email: string
  phone: string
  registrationNumber: string
  password: string
}

export async function login(email: string, password: string) {
  const { data } = await api.post<LoginResponse>('/api/auth/login', { email, password })
  return data
}

export async function register(request: RegisterRequest) {
  await api.post('/api/registration/register', request)
}
