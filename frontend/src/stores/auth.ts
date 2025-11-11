import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { fetchProfileApi, loginApi, logoutApi } from '@/api/auth'
import type { LoginPayload, UserProfile } from '@/types/auth'

const TOKEN_KEY = 'weeklyreport_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const currentUser = ref<UserProfile | null>(null)
  const loading = ref(false)
  const initialized = ref(false)

  const isAuthenticated = computed(() => Boolean(token.value))
  const isManager = computed(() => currentUser.value?.role === 'MANAGER')

  async function login(payload: LoginPayload) {
    loading.value = true
    try {
      const response = await loginApi(payload)
      token.value = response.data.token
      localStorage.setItem(TOKEN_KEY, token.value)
      currentUser.value = response.data.user
      initialized.value = true
    } finally {
      loading.value = false
    }
  }

  async function fetchProfile() {
    if (!token.value || currentUser.value) {
      initialized.value = true
      return
    }
    try {
      const response = await fetchProfileApi()
      currentUser.value = response.data
    } catch {
      forceLogout()
    } finally {
      initialized.value = true
    }
  }

  async function logout() {
    try {
      if (token.value) {
        await logoutApi()
      }
    } finally {
      forceLogout()
    }
  }

  function forceLogout() {
    token.value = null
    currentUser.value = null
    localStorage.removeItem(TOKEN_KEY)
  }

  return {
    token,
    currentUser,
    loading,
    initialized,
    isAuthenticated,
    isManager,
    login,
    logout,
    fetchProfile,
    forceLogout,
  }
})
