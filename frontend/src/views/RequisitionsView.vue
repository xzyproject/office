<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as api from '../api'

const router = useRouter(); const rows = ref<Record<string, unknown>[]>([]); const err = ref(''); const keyword = ref(''); const status = ref('')
function statusText(s: string) {
  return { DRAFT: '草稿', PENDING: '待审批', APPROVED: '已批准', REJECTED: '已驳回', FULFILLED: '已发放' }[s] || s }
async function load() {
  rows.value = await api.fetchRequisitions(
      {
        keyword: keyword.value, status: status.value || undefined
      }
      )
}
onMounted(async () => { try { await load() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })
</script>
<template><div><div class="flex flex-wrap items-start justify-between gap-4"><div><h1 class="text-2xl font-semibold text-slate-800">领用申请</h1><p class="mt-1 text-sm text-slate-600">员工查看本人单据，主管和管理员查看全部单据。</p></div><button class="rounded-lg bg-orange-500 px-4 py-2.5 text-sm font-semibold text-white" @click="router.push('/requisitions/new')">新建申请</button></div><p v-if="err" class="mt-4 text-sm text-red-600">{{err}}</p><div class="mt-6 flex gap-2"><input v-model="keyword" class="rounded-lg border px-3 py-2 text-sm" placeholder="申请人/部门/备注" @keyup.enter="load"/><select v-model="status" class="rounded-lg border px-3 py-2 text-sm"><option value="">全部状态</option><option value="DRAFT">草稿</option><option value="PENDING">待审批</option><option value="APPROVED">已批准</option><option value="REJECTED">已驳回</option><option value="FULFILLED">已发放</option></select><button class="rounded-lg bg-slate-800 px-4 py-2 text-sm text-white" @click="load">筛选</button></div><div class="mt-8 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left min-w-[720px]"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">单号</th><th>申请人</th><th>部门</th><th>状态</th><th>创建时间</th><th>备注</th><th>操作</th></tr></thead><tbody><tr v-for="r in rows" :key="String(r.id)" class="border-b last:border-0 hover:bg-slate-50"><td class="px-4 py-3 font-mono text-xs">#{{r.id}}</td><td>{{r.applicantName}}</td><td>{{r.deptName}}</td><td>{{statusText(String(r.status))}}</td><td>{{r.createdAt}}</td><td>{{r.remark}}</td><td><button class="text-orange-600" @click="router.push(`/requisitions/${r.id}`)">详情</button></td></tr></tbody></table></div></div></template>
