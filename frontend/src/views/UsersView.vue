<script lang="ts" setup>
import { onMounted, ref } from 'vue'
import * as api from '../api'
const rows = ref<Record<string, unknown>[]>([]);
const depts = ref<Record<string, unknown>[]>([]);
const err = ref('');
const form = ref({ id: null as number | null, username: '', password: '', realName: '', role: 'STAFF', deptId: null as number | null, active: true })
async function load() { rows.value = await api.fetchUsers();
  depts.value = await api.fetchDepartments();
  if (!form.value.deptId) form.value.deptId = depts.value[0]?.id as number }
function edit(r: Record<string, unknown>)
{ form.value = {
  id: r.id as number,
  username: String(r.username),
  password: '',
  realName: String(r.realName),
  role: String(r.role),
  deptId: r.deptId as number,
  active: Boolean(r.active) } }
function reset() {
  form.value = { id: null,
    username: '',
    password: '',
    realName: '',
    role: 'STAFF',
    deptId: depts.value[0]?.id as number, active: true } }
async function save() {
  err.value='';
  if (!form.value.username || !form.value.realName || !form.value.deptId)
  { err.value='用户名、姓名、部门为必填'; return }
  try { await api.saveUser(form.value); reset(); await load()
  }
  catch(e){ err.value=e instanceof Error?e.message:'保存失败'} }
async function active(id:number, v:boolean)
{ if(!confirm(v?'确定启用该用户？':'确定停用该用户？'))
  return;
  try{ await api.setUserActive(id,v); await load()
  }catch(e){err.value=e instanceof Error?e.message:'操作失败'}
}
onMounted(async()=>{try{await load()}catch(e){err.value=e instanceof Error?e.message:'加载失败'}})
</script>
<template><div><h1 class="text-2xl font-semibold text-slate-800">用户管理</h1><p class="mt-1 text-sm text-slate-600">新增、编辑、停用用户，分配角色和部门。</p><p v-if="err" class="mt-4 text-red-600 text-sm">{{err}}</p><div class="mt-6 rounded-xl border bg-white p-5 shadow-sm"><h2 class="font-semibold text-sm">{{form.id?'编辑用户':'新增用户'}}</h2><div class="mt-4 grid gap-3 sm:grid-cols-3"><input v-model="form.username" :disabled="!!form.id" class="rounded-lg border px-3 py-2 text-sm" placeholder="用户名 *"/><input v-model="form.password" class="rounded-lg border px-3 py-2 text-sm" placeholder="密码（新增必填，编辑可空）" type="password"/><input v-model="form.realName" class="rounded-lg border px-3 py-2 text-sm" placeholder="姓名 *"/><select v-model="form.role" class="rounded-lg border px-3 py-2 text-sm"><option value="ADMIN">管理员</option><option value="MANAGER">主管</option><option value="STAFF">员工</option></select><select v-model.number="form.deptId" class="rounded-lg border px-3 py-2 text-sm"><option v-for="d in depts" :key="String(d.id)" :value="d.id as number">{{d.name}}</option></select><label class="text-sm flex items-center gap-2"><input v-model="form.active" type="checkbox"/>启用</label></div><div class="mt-4 flex gap-2"><button class="rounded-lg bg-orange-500 px-4 py-2 text-sm text-white" @click="save">保存</button><button class="rounded-lg border px-4 py-2 text-sm" @click="reset">重置</button></div></div><div class="mt-8 overflow-x-auto rounded-xl border bg-white shadow-sm"><table class="w-full text-sm text-left"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">用户名</th><th>姓名</th><th>角色</th><th>部门</th><th>状态</th><th>操作</th></tr></thead><tbody><tr v-for="r in rows" :key="String(r.id)" class="border-b last:border-0"><td class="px-4 py-3">{{r.username}}</td><td>{{r.realName}}</td><td>{{r.role}}</td><td>{{r.deptName}}</td><td>{{r.active?'启用':'停用'}}</td><td class="space-x-2"><button class="text-orange-600" @click="edit(r)">编辑</button><button class="text-red-600" @click="active(r.id as number, !r.active)">{{r.active?'停用':'启用'}}</button></td></tr></tbody></table></div></div></template>
