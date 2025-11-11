<template>
  <header class="app-header">
    <button class="logo" @click="goHome">Weekly Report</button>
    <div class="actions" v-if="auth.isAuthenticated">
      <button class="ghost" @click="goHome">回到主页</button>
      <span class="user">👤 {{ auth.currentUser?.username }}</span>
      <button class="ghost" @click="handleLogout">退出登录</button>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

const goHome = () => {
  router.push('/dashboard')
}

const handleLogout = async () => {
  await auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 24px;
  background: #1e293b;
  color: #fff;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  background: transparent;
  border: none;
  color: #fff;
  cursor: pointer;
}

.actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.user {
  font-size: 14px;
}

.ghost {
  border-radius: 8px;
  padding: 6px 12px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: #fff;
  cursor: pointer;
}
</style>
