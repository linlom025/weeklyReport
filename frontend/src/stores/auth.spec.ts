import { describe, expect, it, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'

vi.mock('@/api/auth', () => ({
  loginApi: vi.fn(() =>
    Promise.resolve({
      data: {
        token: 'TOKEN',
        expiresIn: 3600,
        user: { id: 1, username: 'tester', role: 'EMPLOYEE', departmentName: '唯一部门', ignored: false },
      },
    }),
  ),
  logoutApi: vi.fn(() => Promise.resolve({ data: { code: 0 } })),
  fetchProfileApi: vi.fn(() =>
    Promise.resolve({
      data: {
        id: 1,
        account: 'tester',
        username: '测试',
        role: 'EMPLOYEE',
        departmentName: '唯一部门',
        ignored: false,
      },
    }),
  ),
}))

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('should store token after login', async () => {
    const store = useAuthStore()
    await store.login({ account: 'tester', password: '123456', rememberMe: true })
    expect(store.token).toBe('TOKEN')
    expect(store.currentUser?.username).toBe('tester')
  })

  it('should clear token on logout', async () => {
    const store = useAuthStore()
    store.token = 'TOKEN'
    await store.logout()
    expect(store.token).toBeNull()
  })
})
