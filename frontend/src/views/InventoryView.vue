<script setup lang="ts">
import { onMounted, ref } from 'vue'
import * as api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const rows = ref<Record<string, unknown>[]>([])
const categories = ref<Record<string, unknown>[]>([])
const err = ref('')
const msg = ref('')
const keyword = ref('')
const categoryId = ref<number | null>(null)
const status = ref('')
const itemId = ref<number | null>(null)
const delta = ref(0)
const type = ref('INBOUND')
const note = ref('')

async function load() {
  rows.value = await api.fetchInventory(
      { keyword: keyword.value, categoryId: categoryId.value ?? undefined, status: status.value || undefined });
  categories.value = await api.fetchCategories() }
onMounted(async () => { try { await load() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })
function statusText(s: unknown) {
  return s === 'LOW' ? '低库存' : s === 'WARN' ? '接近预警' : '正常'
}
async function adjust() {
  msg.value = '';
  err.value = '';
  if (itemId.value == null) {
    err.value = '请选择用品'; return }
  try {
    await api.adjustInventory(
        { itemId: itemId.value, delta: delta.value, type: type.value, note: note.value || undefined });
    note.value = '';
    delta.value = 0;
    itemId.value = null;
    msg.value = '调整已保存';
    await load()
  } catch (e) {
    err.value = e instanceof Error ? e.message : '调整失败' }
}
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold text-slate-800">库存管理</h1><p class="mt-1 text-sm text-slate-600">查看库存状态，支持入库、盘点修正、报损和手动出库。</p>
    <p v-if="err" class="mt-4 text-sm text-red-600">{{ err }}</p><p v-if="msg" class="mt-4 text-sm text-emerald-700">{{ msg }}</p>
    <div class="mt-6 flex flex-wrap gap-2"><input v-model="keyword" class="rounded-lg border px-3 py-2 text-sm" placeholder="用品名称或 SKU" @keyup.enter="load" /><select v-model="categoryId" class="rounded-lg border px-3 py-2 text-sm"><option :value="null">全部分类</option><option v-for="c in categories" :key="String(c.id)" :value="c.id as number">{{ c.name }}</option></select><select v-model="status" class="rounded-lg border px-3 py-2 text-sm"><option value="">全部状态</option><option value="LOW">低库存</option></select><button class="rounded-lg bg-slate-800 px-4 py-2 text-sm text-white" @click="load">搜索</button></div>
    <div v-if="auth.canManageMaster" class="mt-6 rounded-xl border bg-white p-5 shadow-sm max-w-3xl"><h2 class="text-sm font-semibold">库存调整</h2><div class="mt-4 grid gap-3 sm:grid-cols-4"><select v-model.number="itemId" class="rounded-lg border px-3 py-2 text-sm sm:col-span-2"><option :value="null">请选择用品</option><option v-for="r in rows" :key="String(r.itemId)" :value="r.itemId as number">{{ r.itemName }}（当前 {{ r.quantity }}）</option></select><select v-model="type" class="rounded-lg border px-3 py-2 text-sm"><option value="INBOUND">入库</option><option value="STOCKTAKE">盘点修正</option><option value="DAMAGE">报损</option><option value="MANUAL_OUT">手动出库</option></select><input v-model.number="delta" type="number" class="rounded-lg border px-3 py-2 text-sm" placeholder="变动数量" /><input v-model="note" class="rounded-lg border px-3 py-2 text-sm sm:col-span-4" placeholder="备注" /></div><button class="mt-4 rounded-lg bg-orange-500 px-4 py-2 text-sm font-semibold text-white" @click="adjust">提交调整</button></div>
    <div class="mt-8 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left min-w-[820px]"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">分类</th><th>用品</th><th>SKU</th><th>当前库存</th><th>安全库存</th><th>状态</th><th>单位</th><th>库存金额</th></tr></thead><tbody><tr v-for="r in rows" :key="String(r.itemId)" class="border-b last:border-0 hover:bg-slate-50"><td class="px-4 py-3">{{ r.categoryName }}</td><td class="font-medium">{{ r.itemName }}</td><td class="font-mono text-xs">{{ r.sku }}</td><td>{{ r.quantity }}</td><td>{{ r.safetyStock }}</td><td :class="r.stockStatus === 'LOW' ? 'text-red-600 font-semibold' : ''">{{ statusText(r.stockStatus) }}</td><td>{{ r.unit }}</td><td>{{ (Number(r.quantity) * Number(r.unitPrice || 0)).toFixed(2) }}</td></tr></tbody></table></div>
  </div>
</template>
