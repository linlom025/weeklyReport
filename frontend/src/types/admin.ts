export interface AdminUser {
  id: number
  account: string
  username: string
  role: 'MANAGER' | 'EMPLOYEE' | 'QUIT'
  ignored: boolean
}

export interface AdminUserPayload {
  account: string
  username: string
  password: string
  role: string
  ignored: boolean
}

export interface DepartmentSetting {
  id: number
  name: string
}

export interface AuditLog {
  id: number
  actorAccount: string
  actorRole: string
  action: string
  target: string
  detail: string
  createdAt: string
}
