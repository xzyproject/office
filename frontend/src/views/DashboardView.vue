<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as api from '../api'

const router = useRouter()
const summary = ref<{
  itemCount: number
  inventoryQuantity: number
  lowStockCount: number
  pendingRequisitionCount: number
  approvedRequisitionCount: number
  monthlyFulfilledQuantity: number
} | null>(null)
const recent = ref<Record<string, unknown>[]>([])
const lowStock = ref<Record<string, unknown>[]>([])
const err = ref('')

const cards = [
  { key: 'itemCount' as const, title: '用品总数', hint: '已建档用品 SKU' },
  { key: 'inventoryQuantity' as const, title: '库存总量', hint: '所有用品当前库存' },
  { key: 'lowStockCount' as const, title: '低库存数量', hint: '低于安全库存' },
  { key: 'pendingRequisitionCount' as const, title: '待审批数量', hint: '等待主管处理' },
  { key: 'approvedRequisitionCount' as const, title: '待发放数量', hint: '已批准未出库' },
  { key: 'monthlyFulfilledQuantity' as const, title: '本月领用数量', hint: '本月已发放用品数' },
]

function statusText(s: string) {
  return { DRAFT: '草稿', PENDING: '待审批', APPROVED: '已批准', REJECTED: '已驳回', FULFILLED: '已发放' }[s] || s
}

onMounted(async () => {
  try {
    const [s, r, l] = await Promise.all([
      api.fetchDashboardSummary(),
      api.fetchDashboardRecentRequisitions(),
      api.fetchDashboardLowStock(),
    ])
    summary.value = s
    recent.value = r
    lowStock.value = l
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
})
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold text-slate-800">工作台</h1>
    <p class="mt-1 text-slate-600 text-sm">库存、领用和审批概览。</p>
    <p v-if="err" class="mt-4 text-red-600 text-sm">{{ err }}</p>
    <div v-else>
      <div class="mt-8 grid gap-5 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-6">
        <div v-for="c in cards" :key="c.key" class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <div class="text-sm font-medium text-slate-500">{{ c.title }}</div>
          <div class="mt-3 text-3xl font-semibold tabular-nums text-slate-800">{{ summary ? summary[c.key] : '—' }}</div>
          <div class="mt-2 text-xs text-slate-500">{{ c.hint }}</div>
        </div>
      </div>
      <div class="mt-8 grid gap-6 xl:grid-cols-2">
        <section class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <div class="flex items-center justify-between">
            <h2 class="font-semibold text-slate-800">最近申请</h2>
            <button class="text-sm text-orange-600 hover:underline" @click="router.push('/requisitions')">查看全部</button>
          </div>
          <div class="mt-4 overflow-x-auto">
            <table class="w-full text-sm">
              <thead class="text-left text-slate-500 border-b"><tr><th class="py-2">单号</th><th>申请人</th><th>部门</th><th>状态</th></tr></thead>
              <tbody>
                <tr v-for="r in recent" :key="String(r.id)" class="border-b last:border-0 hover:bg-slate-50 cursor-pointer" @click="router.push(`/requisitions/${r.id}`)">
                  <td class="py-2 font-mono text-xs">#{{ r.id }}</td><td>{{ r.applicantName }}</td><td>{{ r.deptName }}</td><td>{{ statusText(String(r.status)) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
        <section class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <div class="flex items-center justify-between">
            <h2 class="font-semibold text-slate-800">低库存提醒</h2>
            <button class="text-sm text-orange-600 hover:underline" @click="router.push('/low-stock')">查看预警</button>
          </div>
          <div class="mt-4 overflow-x-auto">
            <table class="w-full text-sm">
              <thead class="text-left text-slate-500 border-b"><tr><th class="py-2">用品</th><th>当前</th><th>安全</th><th>缺口</th></tr></thead>
              <tbody>
                <tr v-for="r in lowStock" :key="String(r.itemId)" class="border-b last:border-0">
                  <td class="py-2">{{ r.itemName }}</td><td>{{ r.quantity }}</td><td>{{ r.safetyStock }}</td><td class="text-red-600 font-medium">{{ r.shortage }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>
