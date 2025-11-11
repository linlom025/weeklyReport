import http from './http'
import type { LoginPayload, LoginResponse, UserProfile } from '@/types/auth'

const BASE_URL = '/api'

export async function loginApi(payload: LoginPayload) {
  const { data } = await http.post<LoginResponse>(`${BASE_URL}/auth/login`, payload)
  return data
}

export async function logoutApi() {
  const { data } = await http.post<{ code: number; message: string }>(`${BASE_URL}/auth/logout`)
  return data
}

export async function fetchProfileApi() {
  const { data } = await http.get<{ code: number; data: UserProfile }>(`${BASE_URL}/users/me`)
  return data
}
