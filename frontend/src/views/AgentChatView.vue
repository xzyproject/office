<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { chatWithAgent } from '../api'
import { useAuthStore } from '../stores/auth'

type ChatMessage = {
  role: 'user' | 'assistant'
  content: string
}

const auth = useAuthStore()
const input = ref('')
const loading = ref(false)
const error = ref('')
const messages = ref<ChatMessage[]>([
  {
    role: 'assistant',
    content: '你好，我是智能客服。可以咨询领用申请、审批、库存、低库存预警、报表等系统使用问题。',
  },
])
const listRef = ref<HTMLElement | null>(null)

async function scrollToBottom() {
  await nextTick()
  if (listRef.value) {
    listRef.value.scrollTop = listRef.value.scrollHeight
  }
}

async function send() {
  const text = input.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  error.value = ''
  loading.value = true
  await scrollToBottom()

  try {
    const res = await chatWithAgent(text)
    messages.value.push({ role: 'assistant', content: res.reply })
  } catch (e) {
    error.value = e instanceof Error ? e.message : '发送失败，请稍后再试'
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

function roleLabel(role?: string) {
  if (role === 'ADMIN') return '管理员'
  if (role === 'MANAGER') return '主管'
  return '员工'
}
</script>

<template>
  <section class="space-y-6">
    <div>
      <h1 class="text-2xl font-semibold text-slate-900">智能客服</h1>
      <p class="mt-2 text-sm text-slate-500">
        当前用户：{{ auth.user?.realName || auth.user?.username }} · {{ roleLabel(auth.user?.role) }}
      </p>
    </div>

    <div class="rounded-2xl border border-slate-200 bg-white shadow-sm overflow-hidden">
      <div class="border-b border-slate-100 px-5 py-4">
        <div class="font-semibold text-slate-800">办公用品系统助手</div>
        <div class="mt-1 text-xs text-slate-500">回答系统流程、权限、库存、审批和报表相关问题</div>
      </div>

      <div ref="listRef" class="h-[520px] overflow-y-auto bg-slate-50/70 p-5 space-y-4">
        <div
          v-for="(m, index) in messages"
          :key="index"
          class="flex"
          :class="m.role === 'user' ? 'justify-end' : 'justify-start'"
        >
          <div
            class="max-w-[76%] whitespace-pre-wrap rounded-2xl px-4 py-3 text-sm leading-6 shadow-sm"
            :class="m.role === 'user'
              ? 'bg-orange-500 text-white rounded-br-md'
              : 'bg-white text-slate-700 border border-slate-200 rounded-bl-md'"
          >
            {{ m.content }}
          </div>
        </div>

        <div v-if="loading" class="flex justify-start">
          <div class="rounded-2xl rounded-bl-md border border-slate-200 bg-white px-4 py-3 text-sm text-slate-500 shadow-sm">
            智能客服正在回复...
          </div>
        </div>
      </div>

      <div class="border-t border-slate-100 bg-white p-4">
        <div v-if="error" class="mb-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">
          {{ error }}
        </div>
        <form class="flex gap-3" @submit.prevent="send">
          <input
            v-model="input"
            type="text"
            class="flex-1 rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none transition focus:border-orange-400 focus:ring-2 focus:ring-orange-100"
            placeholder="例如：我怎么申请办公用品？"
            :disabled="loading"
          />
          <button
            type="submit"
            class="rounded-xl bg-orange-500 px-6 py-3 text-sm font-semibold text-white transition hover:bg-orange-600 disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="loading || !input.trim()"
          >
            发送
          </button>
        </form>
      </div>
    </div>
  </section>
</template>
