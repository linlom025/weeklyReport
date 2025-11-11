<template>
  <aside class="sidebar">
    <nav>
      <router-link v-for="item in menu" :key="item.route" :to="item.route" class="nav-item">
        {{ item.label }}
      </router-link>
    </nav>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()

const menu = computed(() => {
  const base = [
    { label: '仪表盘', route: '/dashboard' },
    { label: '写周报', route: '/write' },
    { label: '历史记录', route: '/history' },
  ]
  if (auth.currentUser?.role === 'MANAGER') {
    base.push(
      { label: '部门列表', route: '/manager/list' },
      { label: '部门统计', route: '/manager/stats' },
      { label: '后台用户', route: '/admin/users' },
      { label: '后台周报', route: '/admin/reports' },
      { label: '部门设置', route: '/admin/settings/department' },
      { label: '审计日志', route: '/admin/audits' },
    )
  }
  return base
})
</script>

<style scoped>
.sidebar {
  width: 240px;
  background: #0f172a;
  color: #cbd5f5;
  padding: 32px 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  box-shadow: inset -1px 0 0 rgba(255, 255, 255, 0.05);
}

.nav-item {
  display: block;
  padding: 10px 12px;
  border-radius: 8px;
  color: inherit;
  text-decoration: none;
}

.nav-item.router-link-active {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}
</style>
