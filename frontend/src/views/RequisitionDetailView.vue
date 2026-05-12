<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as api from '../api'
import { useAuthStore } from '../stores/auth'

const props = defineProps<{ id: string }>()
const route = useRoute(); const router = useRouter(); const auth = useAuthStore()
const detail = ref<Record<string, unknown> | null>(null); const err = ref(''); const busy = ref(false); const rejectNote = ref(''); const approveLines = ref<{ lineId: number; qtyApproved: number }[]>([])
const reqId = computed(() => Number(props.id || route.params.id))
function statusText(s: string) { return { DRAFT: '草稿', PENDING: '待审批', APPROVED: '已批准', REJECTED: '已驳回', FULFILLED: '已发放' }[s] || s }
const lines = computed(() => (detail.value?.lines as Record<string, unknown>[]) || [])
const isOwner = computed(() => detail.value && Number(detail.value.applicantId) === auth.user?.id)
const canSubmit = computed(() => detail.value?.status === 'DRAFT' && isOwner.value)
const canApprove = computed(() => auth.canApprove && detail.value?.status === 'PENDING')
const canFulfill = computed(() => auth.canApprove && detail.value?.status === 'APPROVED')
async function load() { detail.value = await api.fetchRequisition(reqId.value); approveLines.value = lines.value.map((l) => ({ lineId: l.id as number, qtyApproved: Number(l.qtyApproved ?? l.qtyRequested) })) }
onMounted(async () => { try { await load() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })
watch(() => route.params.id, async () => { err.value = ''; try { await load() } catch (e) { err.value = e instanceof Error ? e.message : '加载失败' } })
async function run(fn: () => Promise<unknown>) { busy.value = true; err.value = ''; try { await fn(); await load() } catch (e) { err.value = e instanceof Error ? e.message : '操作失败' } finally { busy.value = false } }
function approvedFor(id: unknown) { return approveLines.value.find((x) => x.lineId === Number(id)) }
</script>
<template><div><button class="text-sm text-slate-600 hover:text-slate-900 mb-4" @click="router.push('/requisitions')">← 返回列表</button><h1 class="text-2xl font-semibold text-slate-800">申请单 #{{reqId}}</h1><p v-if="err" class="mt-4 text-sm text-red-600">{{err}}</p><template v-else-if="detail"><div class="mt-4 grid gap-3 sm:grid-cols-2 xl:grid-cols-4 text-sm"><div>状态：<b>{{statusText(String(detail.status))}}</b></div><div>申请人：{{detail.applicantName}}</div><div>部门：{{detail.deptName}}</div><div>创建时间：{{detail.createdAt}}</div><div>审批人：{{detail.approverName || '-'}}</div><div>审批时间：{{detail.approvedAt || '-'}}</div><div>发放人：{{detail.fulfilledByName || '-'}}</div><div>发放时间：{{detail.fulfilledAt || '-'}}</div><div class="sm:col-span-2">备注：{{detail.remark || '-'}}</div><div class="sm:col-span-2">审批说明：{{detail.approveNote || '-'}}</div></div><div class="mt-8 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left min-w-[680px]"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">用品</th><th>SKU</th><th>单位</th><th>申请数量</th><th>批准数量</th></tr></thead><tbody><tr v-for="ln in lines" :key="String(ln.id)" class="border-b last:border-0"><td class="px-4 py-3 font-medium">{{ln.itemName}}</td><td class="font-mono text-xs">{{ln.sku}}</td><td>{{ln.unit}}</td><td>{{ln.qtyRequested}}</td><td><input v-if="canApprove" v-model.number="approvedFor(ln.id)!.qtyApproved" type="number" min="0" :max="Number(ln.qtyRequested)" class="w-24 rounded border px-2 py-1"/><span v-else>{{ln.qtyApproved ?? '—'}}</span></td></tr></tbody></table></div><div class="mt-8 flex flex-wrap gap-3"><button v-if="canSubmit" :disabled="busy" class="rounded-lg bg-orange-500 px-4 py-2 text-sm font-semibold text-white" @click="run(() => api.submitRequisition(reqId))">提交审批</button><template v-if="canApprove"><button :disabled="busy" class="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white" @click="run(() => api.approveRequisition(reqId, { lines: approveLines }))">批准</button><input v-model="rejectNote" placeholder="驳回原因 *" class="rounded-lg border px-3 py-2 text-sm"/><button :disabled="busy" class="rounded-lg border border-red-200 text-red-700 px-4 py-2 text-sm" @click="run(() => api.rejectRequisition(reqId, { note: rejectNote }))">驳回</button></template><button v-if="canFulfill" :disabled="busy" class="rounded-lg bg-slate-800 px-4 py-2 text-sm font-semibold text-white" @click="run(() => api.fulfillRequisition(reqId))">确认发放</button></div></template></div></template>
