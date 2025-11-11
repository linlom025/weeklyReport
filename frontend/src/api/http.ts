import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import { feedback } from '@/composables/useFeedback'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    if (
      response.data &&
      typeof response.data.code !== 'undefined' &&
      response.data.code !== 0
    ) {
      const message = response.data.message || '请求失败'
      feedback.error(message)
      return Promise.reject(new Error(message))
    }
    return response
  },
  (error) => {
    const auth = useAuthStore()
    const message = error.response?.data?.message || error.message || '网络错误'
    feedback.error(message)
    if (error.response?.status === 401) {
      auth.forceLogout()
    }
    return Promise.reject(error)
  },
)

export default http
