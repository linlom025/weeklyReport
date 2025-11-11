import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const LoginView = () => import('@/views/LoginView.vue')
const DashboardView = () => import('@/views/DashboardView.vue')
const WriteView = () => import('@/views/WriteView.vue')
const ManagerListView = () => import('@/views/ManagerListView.vue')
const ManagerStatsView = () => import('@/views/ManagerStatsView.vue')
const AdminUsersView = () => import('@/views/AdminUsersView.vue')
const AdminReportsView = () => import('@/views/AdminReportsView.vue')
const DepartmentSettingView = () => import('@/views/DepartmentSettingView.vue')
const AuditLogsView = () => import('@/views/AuditLogsView.vue')
const HistoryView = () => import('@/views/HistoryView.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { requiresAuth: false, requiresLayout: false },
    },
    {
      path: '/',
      redirect: '/dashboard',
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: DashboardView,
      meta: { requiresAuth: true },
    },
    {
      path: '/write',
      name: 'write',
      component: WriteView,
      meta: { requiresAuth: true },
    },
    {
      path: '/history',
      name: 'history',
      component: HistoryView,
      meta: { requiresAuth: true },
    },
    {
      path: '/manager/list',
      name: 'manager-list',
      component: ManagerListView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/manager/stats',
      name: 'manager-stats',
      component: ManagerStatsView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/admin/users',
      name: 'admin-users',
      component: AdminUsersView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/admin/reports',
      name: 'admin-reports',
      component: AdminReportsView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/admin/settings/department',
      name: 'department-setting',
      component: DepartmentSettingView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/admin/audits',
      name: 'audit-logs',
      component: AuditLogsView,
      meta: { requiresAuth: true, requiredRole: 'MANAGER' },
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/dashboard',
    },
  ],
})

router.beforeEach(async (to, _from, next) => {
  const auth = useAuthStore()
  if (!auth.initialized) {
    await auth.fetchProfile()
  }

  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  if (to.meta.requiredRole && auth.currentUser?.role !== to.meta.requiredRole) {
    return next({ name: 'dashboard' })
  }

  if (to.name === 'login' && auth.isAuthenticated) {
    return next({ name: 'dashboard' })
  }

  return next()
})

export default router
