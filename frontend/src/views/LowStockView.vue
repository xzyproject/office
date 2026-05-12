<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as api from '../api'
const router = useRouter(); const rows = ref<Record<string, unknown>[]>([]); const err = ref('')
onMounted(async () => { try { rows.value = await api.fetchLowStock() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })
</script>
<template><div><h1 class="text-2xl font-semibold text-slate-800">低库存预警</h1><p class="mt-1 text-sm text-slate-600">低于安全库存的用品及缺口数量。</p><p v-if="err" class="mt-4 text-red-600 text-sm">{{ err }}</p><div class="mt-6 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">分类</th><th>用品</th><th>SKU</th><th>当前库存</th><th>安全库存</th><th>缺口</th><th>操作</th></tr></thead><tbody><tr v-for="r in rows" :key="String(r.itemId)" class="border-b last:border-0"><td class="px-4 py-3">{{ r.categoryName }}</td><td>{{ r.itemName }}</td><td class="font-mono text-xs">{{ r.sku }}</td><td>{{ r.quantity }}</td><td>{{ r.safetyStock }}</td><td class="text-red-600 font-semibold">{{ r.shortage }}</td><td><button class="text-orange-600" @click="router.push('/inventory')">去调整</button></td></tr></tbody></table></div></div></template>
