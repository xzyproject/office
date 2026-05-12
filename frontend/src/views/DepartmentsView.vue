<script setup lang="ts">
import { onMounted, ref } from 'vue'
import * as api from '../api'
const rows=ref<Record<string,unknown>[]>([]); const err=ref(''); const form=ref({id:null as number|null,name:'',code:''})
async function load(){
  rows.value=await api.fetchDepartments()
} function edit(r:Record<string,unknown>){form.value={id:r.id as number,name:String(r.name),code:String(r.code)}} function reset(){form.value={id:null,name:'',code:''}}
async function save(){err.value='';
  if(!form.value.name||!form.value.code)
  {
    err.value='部门名称和编码不能为空';
    return
  }
  try{
    await api.saveDepartment(form.value);
    reset();
    await load()
  }catch(e){
    err.value=e instanceof Error?e.message:'保存失败'}
}
async function remove(id:number){
  if(!confirm('确定删除该部门？部门下存在用户时不可删除。'))
    return;
  try{
    await api.deleteDepartment(id);
    await load()
  }catch(e){
    err.value=e instanceof Error?e.message:'删除失败'
  }
}
onMounted(async()=>{try{await load()}catch(e){err.value=e instanceof Error?e.message:'加载失败'}})
</script>
<template><div><h1 class="text-2xl font-semibold text-slate-800">部门管理</h1><p class="mt-1 text-sm text-slate-600">维护组织部门。</p><p v-if="err" class="mt-4 text-red-600 text-sm">{{err}}</p><div class="mt-6 rounded-xl border bg-white p-5 shadow-sm max-w-xl"><div class="grid gap-3 sm:grid-cols-2"><input v-model="form.name" class="rounded-lg border px-3 py-2 text-sm" placeholder="部门名称 *"/><input v-model="form.code" class="rounded-lg border px-3 py-2 text-sm" placeholder="部门编码 *"/></div><div class="mt-4 flex gap-2"><button class="rounded-lg bg-orange-500 px-4 py-2 text-sm text-white" @click="save">保存</button><button class="rounded-lg border px-4 py-2 text-sm" @click="reset">重置</button></div></div><div class="mt-8 rounded-xl border bg-white shadow-sm overflow-hidden"><table class="w-full text-sm text-left"><thead class="bg-slate-50 border-b"><tr><th class="px-4 py-3">名称</th><th>编码</th><th>操作</th></tr></thead><tbody><tr v-for="r in rows" :key="String(r.id)" class="border-b last:border-0"><td class="px-4 py-3">{{r.name}}</td><td>{{r.code}}</td><td class="space-x-2"><button class="text-orange-600" @click="edit(r)">编辑</button><button class="text-red-600" @click="remove(r.id as number)">删除</button></td></tr></tbody></table></div></div></template>
