<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const departments = ref<Record<string, unknown>[]>([])
const items = ref<Record<string, unknown>[]>([])
const err = ref('')

const form = reactive({
  deptId: null as number | null,
  remark: '',
  lines: [] as { itemId: number | null; qtyRequested: number }[],
})

function addLine() {
  form.lines.push({ itemId: null, qtyRequested: 1 })
}

function removeLine(i: number) {
  form.lines.splice(i, 1)
}

onMounted(async () => {
  try {
    departments.value = (await api.fetchDepartments()) as Record<string, unknown>[]
    items.value = (await api.fetchItems()) as Record<string, unknown>[]
    form.deptId = (auth.user?.deptId as number) ?? (departments.value[0]?.id as number) ?? null
    if (form.lines.length === 0) addLine()
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
})

async function saveDraft() {
  err.value = ''
  const lines = form.lines
    .filter((l) => l.itemId != null && l.qtyRequested > 0)
    .map((l) => ({ itemId: l.itemId as number, qtyRequested: l.qtyRequested }))
  if (lines.length === 0) {
    err.value = '请至少选择一项用品并填写数量'
    return
  }
  const res = await api.createRequisition({
    deptId: form.deptId ?? undefined,
    remark: form.remark || undefined,
    lines,
  })
  await router.replace(`/requisitions/${res.id}`)
}
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold text-slate-800">新建领用申请</h1>
    <p class="mt-1 text-sm text-slate-600">保存为草稿后，在详情页提交审批。</p>
    <p v-if="err" class="mt-4 text-sm text-red-600">{{ err }}</p>
    <div class="mt-6 max-w-3xl rounded-xl border border-slate-200 bg-white p-6 shadow-sm space-y-5">
      <div>
        <label class="block text-xs font-medium text-slate-600 mb-1">领用部门</label>
        <select
          v-model.number="form.deptId"
          class="w-full max-w-md rounded-lg border border-slate-200 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-orange-400 cursor-pointer"
        >
          <option v-for="d in departments" :key="String(d.id)" :value="d.id as number">
            {{ d.name }}
          </option>
        </select>
      </div>
      <div>
        <label class="block text-xs font-medium text-slate-600 mb-1">备注</label>
        <input
          v-model="form.remark"
          type="text"
          class="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-orange-400"
          placeholder="用途说明（可选）"
        />
      </div>
      <div>
        <div class="flex items-center justify-between">
          <span class="text-sm font-semibold text-slate-700">明细</span>
          <button
            type="button"
            class="text-sm font-medium text-orange-600 cursor-pointer hover:underline"
            @click="addLine"
          >
            + 添加一行
          </button>
        </div>
        <div class="mt-3 space-y-3">
          <div
            v-for="(line, idx) in form.lines"
            :key="idx"
            class="flex flex-wrap items-end gap-3 rounded-lg border border-slate-100 bg-slate-50/80 p-3"
          >
            <div class="flex-1 min-w-[200px]">
              <label class="block text-xs text-slate-500 mb-1">用品</label>
              <select
                v-model.number="line.itemId"
                class="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm cursor-pointer"
              >
                <option :value="null">请选择</option>
                <option v-for="it in items" :key="String(it.id)" :value="it.id as number">
                  {{ it.name }}（{{ it.sku }}）
                </option>
              </select>
            </div>
            <div class="w-28">
              <label class="block text-xs text-slate-500 mb-1">数量</label>
              <input
                v-model.number="line.qtyRequested"
                type="number"
                min="1"
                class="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm"
              />
            </div>
            <button
              type="button"
              class="text-sm text-red-600 font-medium cursor-pointer hover:underline pb-2"
              @click="removeLine(idx)"
            >
              删除
            </button>
          </div>
        </div>
      </div>
      <div class="flex gap-3 pt-2">
        <button
          type="button"
          class="rounded-lg bg-orange-500 px-5 py-2.5 text-sm font-semibold text-white cursor-pointer hover:bg-orange-600"
          @click="saveDraft"
        >
          保存草稿
        </button>
        <button
          type="button"
          class="rounded-lg border border-slate-200 px-5 py-2.5 text-sm font-medium text-slate-600 cursor-pointer hover:bg-slate-50"
          @click="router.back()"
        >
          返回
        </button>
      </div>
    </div>
  </div>
</template>
