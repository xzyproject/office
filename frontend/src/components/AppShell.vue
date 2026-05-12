<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, RouterView } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const links = computed(() => {
  const base = [
    { to: '/dashboard', label: '工作台', roles: ['ADMIN', 'MANAGER', 'STAFF'] },
    { to: '/agent', label: '智能客服', roles: ['ADMIN', 'MANAGER', 'STAFF'] },
    { to: '/requisitions', label: '领用申请', roles: ['ADMIN', 'MANAGER', 'STAFF'] },
    { to: '/inventory', label: '库存管理', roles: ['ADMIN', 'MANAGER'] },
    { to: '/inventory/transactions', label: '库存流水', roles: ['ADMIN', 'MANAGER'] },
    { to: '/low-stock', label: '低库存预警', roles: ['ADMIN', 'MANAGER'] },
    { to: '/items', label: '用品档案', roles: ['ADMIN', 'MANAGER'] },
    { to: '/categories', label: '分类管理', roles: ['ADMIN', 'MANAGER'] },
    { to: '/reports', label: '统计报表', roles: ['ADMIN', 'MANAGER'] },
    { to: '/users', label: '用户管理', roles: ['ADMIN'] },
    { to: '/departments', label: '部门管理', roles: ['ADMIN'] },
    { to: '/logs', label: '操作日志', roles: ['ADMIN'] },
  ]
  const role = auth.user?.role || 'STAFF'
  return base.filter((x) => x.roles.includes(role))
})

function roleLabel(role: string) {
  if (role === 'ADMIN') return '管理员'
  if (role === 'MANAGER') return '主管'
  return '员工'
}
</script>

<template>
  <div class="flex min-h-screen">
    <aside
      class="w-56 shrink-0 border-r border-slate-200 bg-white shadow-sm flex flex-col"
      aria-label="主导航"
    >
      <div class="p-5 border-b border-slate-100">
        <div class="text-lg font-semibold text-slate-800 tracking-tight">办公用品</div>
        <div class="text-xs text-slate-500 mt-1">制造企业内部系统</div>
      </div>
      <nav class="flex-1 p-3 space-y-1 overflow-y-auto">
        <RouterLink
          v-for="l in links"
          :key="l.to"
          :to="l.to"
          class="block rounded-lg px-3 py-2.5 text-sm font-medium text-slate-600 transition-colors duration-200 cursor-pointer hover:bg-slate-100 hover:text-slate-900 focus:outline-none focus-visible:ring-2 focus-visible:ring-orange-400 focus-visible:ring-offset-2"
          active-class="!bg-slate-100 !text-slate-900 !font-semibold"
        >
          {{ l.label }}
        </RouterLink>
      </nav>
      <div class="p-4 border-t border-slate-100 text-xs text-slate-500">
        <div class="font-medium text-slate-700">{{ auth.user?.realName }}</div>
        <div class="mt-0.5">{{ roleLabel(auth.user?.role || '') }}</div>
        <button
          type="button"
          class="mt-3 w-full rounded-lg border border-slate-200 py-2 text-slate-600 text-sm font-medium cursor-pointer transition-colors duration-200 hover:bg-slate-50 hover:border-slate-300 focus:outline-none focus-visible:ring-2 focus-visible:ring-orange-400"
          @click="auth.logout(); $router.push('/login')"
        >
          退出登录
        </button>
      </div>
    </aside>
    <main class="flex-1 min-w-0 p-6 lg:p-10 bg-slate-50/60">
      <RouterView />
    </main>
  </div>
</template>
