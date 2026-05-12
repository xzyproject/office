<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const username = ref('staff1')
const password = ref('123456')
const loading = ref(false)
const error = ref('')

async function onSubmit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(username.value.trim(), password.value)
    const redirect = (route.query.redirect as string) || '/dashboard'
    await router.replace(redirect)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center p-6 bg-slate-50">
    <div
      class="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-lg shadow-slate-200/60"
    >
      <h1 class="text-2xl font-semibold text-slate-800">办公用品管理系统</h1>
      <p class="mt-2 text-sm text-slate-600">请使用分配账号登录（演示：staff1 / 123456）</p>
      <form class="mt-8 space-y-4" @submit.prevent="onSubmit">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1" for="user">用户名</label>
          <input
            id="user"
            v-model="username"
            type="text"
            autocomplete="username"
            class="w-full rounded-lg border border-slate-200 px-3 py-2.5 text-slate-900 outline-none transition-shadow focus:ring-2 focus:ring-orange-400 focus:border-orange-400"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1" for="pwd">密码</label>
          <input
            id="pwd"
            v-model="password"
            type="password"
            autocomplete="current-password"
            class="w-full rounded-lg border border-slate-200 px-3 py-2.5 text-slate-900 outline-none transition-shadow focus:ring-2 focus:ring-orange-400 focus:border-orange-400"
          />
        </div>
        <p v-if="error" class="text-sm text-red-600" role="alert">{{ error }}</p>
        <button
          type="submit"
          :disabled="loading"
          class="w-full rounded-lg bg-orange-500 text-white font-semibold py-3 cursor-pointer transition-colors duration-200 hover:bg-orange-600 disabled:opacity-60 focus:outline-none focus-visible:ring-2 focus-visible:ring-orange-400 focus-visible:ring-offset-2"
        >
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </form>
    </div>
  </div>
</template>
