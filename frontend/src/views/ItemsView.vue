<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import * as api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const items = ref<Record<string, unknown>[]>([])
const categories = ref<Record<string, unknown>[]>([])
const err = ref('')
const keyword = ref('')
const categoryId = ref<number | null>(null)
const form = ref({ id: null as number | null, categoryId: null as number | null, name: '', sku: '', unit: '件', unitPrice: 0, safetyStock: 0, remark: '' })
const categoryOptions = computed(() => categories.value.map((c) => ({ id: c.id as number, name: String(c.name) })))

async function load() {
  items.value = await api.fetchItems(
      { keyword: keyword.value, categoryId: categoryId.value ?? undefined })
  categories.value = await api.fetchCategories()
}

onMounted(async () => { try { await load(); reset() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })

function startEdit(row: Record<string, unknown>) {
  form.value = { id: row.id as number, categoryId: row.categoryId as number, name: String(row.name), sku: String(row.sku), unit: String(row.unit || '件'), unitPrice: Number(row.unitPrice), safetyStock: Number(row.safetyStock ?? 0), remark: String(row.remark || '') }
}
function reset() { form.value = { id: null, categoryId: (categories.value[0]?.id as number | undefined) ?? null, name: '', sku: '', unit: '件', unitPrice: 0, safetyStock: 0, remark: '' } }
async function save() {
  err.value = ''
  if (!form.value.name.trim() || !form.value.sku.trim() || !form.value.categoryId) {
    err.value = '名称、SKU、分类为必填项'; return
  }
  if (form.value.unitPrice < 0 || form.value.safetyStock < 0) {
    err.value = '单价和安全库存不能小于 0'; return
  }
  try {
    await api.saveItem(
        { ...form.value, id: form.value.id ?? undefined, remark: form.value.remark || null });
    reset();
    await load()
  } catch (e) {
    err.value = e instanceof Error ? e.message : '保存失败'
  }
}
async function remove(id: number) { if (!confirm('确定删除该用品？存在领用记录或库存流水时不可删除。')) return; try { await api.deleteItem(id); await load() } catch (e) { err.value = e instanceof Error ? e.message : '删除失败' } }
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold text-slate-800">用品档案</h1><p class="mt-1 text-sm text-slate-600">维护名称、SKU、分类、单位、单价、安全库存和备注。</p>
    <p v-if="err" class="mt-4 text-sm text-red-600">{{ err }}</p>
    <div class="mt-6 flex flex-wrap gap-2">
      <input v-model="keyword" class="rounded-lg border px-3 py-2 text-sm" placeholder="名称或 SKU" @keyup.enter="load" />
      <select v-model="categoryId" class="rounded-lg border px-3 py-2 text-sm"><option :value="null">全部分类</option><option v-for="c in categoryOptions" :key="c.id" :value="c.id">{{ c.name }}</option></select>
      <button class="rounded-lg bg-slate-800 px-4 py-2 text-sm text-white" @click="load">搜索</button>
    </div>
    <div v-if="auth.canManageMaster" class="mt-6 rounded-xl border bg-white p-5 shadow-sm">
      <h2 class="text-sm font-semibold">{{ form.id ? '编辑用品' : '新建用品' }}</h2>
      <div class="mt-4 grid gap-3 sm:grid-cols-3">
        <select v-model.number="form.categoryId" class="rounded-lg border px-3 py-2 text-sm"><option v-for="c in categoryOptions" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        <input v-model="form.name" class="rounded-lg border px-3 py-2 text-sm" placeholder="名称 *" />
        <input v-model="form.sku" class="rounded-lg border px-3 py-2 text-sm" placeholder="SKU *" />
        <input v-model="form.unit" class="rounded-lg border px-3 py-2 text-sm" placeholder="单位" />
        <input v-model.number="form.unitPrice" type="number" step="0.01" class="rounded-lg border px-3 py-2 text-sm" placeholder="单价" />
        <input v-model.number="form.safetyStock" type="number" class="rounded-lg border px-3 py-2 text-sm" placeholder="安全库存" />
        <input v-model="form.remark" class="rounded-lg border px-3 py-2 text-sm sm:col-span-3" placeholder="备注" />
      </div>
      <div class="mt-4 flex gap-2"><button class="rounded-lg bg-orange-500 px-4 py-2 text-sm font-semibold text-white" @click="save">保存</button><button v-if="form.id" class="rounded-lg border px-4 py-2 text-sm" @click="reset">取消编辑</button></div>
    </div>
    <div class="mt-8 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left min-w-[760px]"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">分类</th><th>名称</th><th>SKU</th><th>单位</th><th>单价</th><th>安全库存</th><th>备注</th><th v-if="auth.canManageMaster">操作</th></tr></thead><tbody><tr v-for="r in items" :key="String(r.id)" class="border-b last:border-0 hover:bg-slate-50"><td class="px-4 py-3">{{ r.categoryName }}</td><td class="font-medium">{{ r.name }}</td><td class="font-mono text-xs">{{ r.sku }}</td><td>{{ r.unit }}</td><td>{{ r.unitPrice }}</td><td>{{ r.safetyStock }}</td><td>{{ r.remark }}</td><td v-if="auth.canManageMaster" class="space-x-2"><button class="text-orange-600" @click="startEdit(r)">编辑</button><button class="text-red-600" @click="remove(r.id as number)">删除</button></td></tr></tbody></table></div>
  </div>
</template>
