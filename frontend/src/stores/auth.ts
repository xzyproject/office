import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import type { UserProfile } from '../api/types'
import * as api from '../api'

function readUser(): UserProfile | null {
  const raw = localStorage.getItem('user')
  if (!raw) return null
  try {
    return JSON.parse(raw) as UserProfile
  } catch {
    return null
  }
}

// Pinia store 用来保存全局登录状态。
// 任何页面都可以通过 useAuthStore() 获取当前用户、角色和权限判断结果。
export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref<UserProfile | null>(readUser())

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isManager = computed(() => user.value?.role === 'MANAGER')
  const isStaff = computed(() => user.value?.role === 'STAFF')

  // 这些 computed 是页面按钮/菜单权限判断的快捷写法。
  const canManageMaster = computed(() => isAdmin.value || isManager.value)
  const canApprove = computed(() => isAdmin.value || isManager.value)
  const canViewReports = computed(() => isAdmin.value || isManager.value)

  function setSession(t: string, u: UserProfile) {
    token.value = t
    user.value = u
    localStorage.setItem('token', t)
    localStorage.setItem('user', JSON.stringify(u))
  }

  function clearSession() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function login(username: string, password: string) {
    const res = await api.login(username, password)
    setSession(res.token, res.user)
  }

  async function restore() {
    if (!token.value) return
    try {
      // 用 token 调后端 /auth/me，确认 token 仍有效，并刷新用户资料。
      const me = await api.fetchMe()
      user.value = me
      localStorage.setItem('user', JSON.stringify(me))
    } catch {
      clearSession()
    }
  }

  function logout() {
    clearSession()
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    isManager,
    isStaff,
    canManageMaster,
    canApprove,
    canViewReports,
    login,
    logout,
    restore,
    clearSession,
  }
})
