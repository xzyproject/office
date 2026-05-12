<script setup lang="ts">
import { onMounted, ref } from 'vue'
import * as api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const rows = ref<Record<string, unknown>[]>([])
const err = ref('')
const keyword = ref('')
const name = ref('')
const sortOrder = ref(0)
const editingId = ref<number | null>(null)

async function load() {
  rows.value = await api.fetchCategories({ keyword: keyword.value })
}

onMounted(async () => {
  try { await load() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' }
})

function startEdit(r: Record<string, unknown>) {
  editingId.value = r.id as number
  name.value = String(r.name)
  sortOrder.value = Number(r.sortOrder ?? 0)
}

function resetForm() {
  editingId.value = null
  name.value = ''
  sortOrder.value = 0
}

async function save() {
  err.value = ''
  if (!name.value.trim()) { err.value = '分类名称不能为空'; return }
  try {
    await api.saveCategory({ id: editingId.value ?? undefined, name: name.value.trim(), sortOrder: sortOrder.value })
    resetForm()
    await load()
  } catch (e) { err.value = e instanceof Error ? e.message : '保存失败' }
}

async function remove(id: number) {
  if (!confirm('确定删除该分类？删除前需确保分类下无用品。')) return
  try { await api.deleteCategory(id); await load() } catch (e) { err.value = e instanceof Error ? e.message : '删除失败' }
}
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold text-slate-800">用品分类</h1>
    <p class="mt-1 text-sm text-slate-600">维护用品大类，支持新增、编辑、删除和排序。</p>
    <p v-if="err" class="mt-4 text-sm text-red-600">{{ err }}</p>
    <div class="mt-6 flex gap-2">
      <input v-model="keyword" class="rounded-lg border border-slate-200 px-3 py-2 text-sm" placeholder="搜索分类名称" @keyup.enter="load" />
      <button class="rounded-lg bg-slate-800 px-4 py-2 text-sm font-semibold text-white" @click="load">搜索</button>
    </div>
    <div v-if="auth.canManageMaster" class="mt-6 rounded-xl border border-slate-200 bg-white p-5 shadow-sm max-w-xl">
      <h2 class="text-sm font-semibold text-slate-700">{{ editingId ? '编辑分类' : '新建分类' }}</h2>
      <div class="mt-4 grid gap-3 sm:grid-cols-2">
        <input v-model="name" type="text" class="rounded-lg border border-slate-200 px-3 py-2 text-sm" placeholder="分类名称 *" />
        <input v-model.number="sortOrder" type="number" class="rounded-lg border border-slate-200 px-3 py-2 text-sm" placeholder="排序" />
      </div>
      <div class="mt-4 flex gap-2">
        <button class="rounded-lg bg-orange-500 px-4 py-2 text-sm font-semibold text-white" @click="save">保存</button>
        <button v-if="editingId" class="rounded-lg border border-slate-200 px-4 py-2 text-sm" @click="resetForm">取消</button>
      </div>
    </div>
    <div class="mt-8 overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
      <table class="w-full text-sm text-left">
        <thead class="bg-slate-50 text-slate-600 border-b"><tr><th class="px-4 py-3">名称</th><th class="px-4 py-3">排序</th><th v-if="auth.canManageMaster" class="px-4 py-3 w-40">操作</th></tr></thead>
        <tbody>
          <tr v-for="r in rows" :key="String(r.id)" class="border-b last:border-0 hover:bg-slate-50">
            <td class="px-4 py-3 font-medium">{{ r.name }}</td><td class="px-4 py-3">{{ r.sortOrder }}</td>
            <td v-if="auth.canManageMaster" class="px-4 py-3 space-x-2"><button class="text-orange-600" @click="startEdit(r)">编辑</button><button class="text-red-600" @click="remove(r.id as number)">删除</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
