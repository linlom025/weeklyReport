import http from '@/api/http'
import type { ApiResult, PageResult } from '@/types/common'
import type { AdminUser, AdminUserPayload, DepartmentSetting, AuditLog } from '@/types/admin'

export async function fetchUsers(params: { page?: number; size?: number; keyword?: string }) {
  const { data } = await http.get<ApiResult<PageResult<AdminUser>>>('/api/admin/users', {
    params,
  })
  return data
}

export async function createUser(payload: AdminUserPayload) {
  const { data } = await http.post<ApiResult<AdminUser>>('/api/admin/users', payload)
  return data
}

export async function updateUser(userId: number, payload: AdminUserPayload) {
  const { data } = await http.put<ApiResult<AdminUser>>(`/api/admin/users/${userId}`, payload)
  return data
}

export async function deleteUser(userId: number) {
  const { data } = await http.delete<ApiResult<void>>(`/api/admin/users/${userId}`)
  return data
}

export async function fetchDepartmentSetting() {
  const { data } = await http.get<ApiResult<DepartmentSetting>>(
    '/api/admin/settings/department',
  )
  return data
}

export async function updateDepartmentSetting(payload: { name: string }) {
  const { data } = await http.put<ApiResult<DepartmentSetting>>(
    '/api/admin/settings/department',
    payload,
  )
  return data
}
export async function fetchAuditLogs(params: {
  page?: number
  size?: number
  actorAccount?: string
  action?: string
  startDate?: string
  endDate?: string
}) {
  const { data } = await http.get<ApiResult<PageResult<AuditLog>>>('/api/admin/audits', {
    params,
  })
  return data
}
