export type UserRole = 'EMPLOYEE' | 'MANAGER' | 'QUIT'

export interface UserProfile {
  id: number
  account: string
  username: string
  role: UserRole
  departmentName: string
  ignored: boolean
}

export interface LoginPayload {
  account: string
  password: string
  rememberMe: boolean
}

export interface LoginResponse {
  code: number
  data: {
    token: string
    expiresIn: number
    user: UserProfile
  }
  message?: string
}
