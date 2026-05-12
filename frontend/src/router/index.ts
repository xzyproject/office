import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

// Vue Router 负责“URL 地址”和“页面组件”的对应关系。
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      component: () => import('../components/AppShell.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', name: 'dashboard', component: () => import('../views/DashboardView.vue') },
        { path: 'agent', name: 'agent', component: () => import('../views/AgentChatView.vue') },
        { path: 'categories', name: 'categories', component: () => import('../views/CategoriesView.vue') },
        { path: 'items', name: 'items', component: () => import('../views/ItemsView.vue') },
        { path: 'inventory', name: 'inventory', component: () => import('../views/InventoryView.vue') },
        { path: 'inventory/transactions', name: 'inventory-transactions', component: () => import('../views/InventoryTransactionsView.vue') },
        { path: 'low-stock', name: 'low-stock', component: () => import('../views/LowStockView.vue') },
        { path: 'reports', name: 'reports', component: () => import('../views/ReportsView.vue') },
        { path: 'users', name: 'users', component: () => import('../views/UsersView.vue') },
        { path: 'departments', name: 'departments', component: () => import('../views/DepartmentsView.vue') },
        { path: 'logs', name: 'logs', component: () => import('../views/OperationLogsView.vue') },
        { path: 'requisitions', name: 'requisitions', component: () => import('../views/RequisitionsView.vue') },
        { path: 'requisitions/new', name: 'requisition-new', component: () => import('../views/RequisitionFormView.vue') },
        {
          path: 'requisitions/:id',
          name: 'requisition-detail',
          component: () => import('../views/RequisitionDetailView.vue'),
          props: true,
        },
      ],
    },
  ],
})

// 全局路由守卫：每次切换页面前都会执行，用来判断是否需要登录。
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.isLoggedIn && to.name === 'login') {
      return { name: 'dashboard' }
    }
    return true
  }
  if (!auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (!auth.user) {
    // 页面刷新后 Pinia 内存会丢失，但 localStorage 里可能还有 token，因此尝试恢复用户信息。
    await auth.restore()
    if (!auth.isLoggedIn) return { name: 'login' }
  }
  return true
})

export default router
