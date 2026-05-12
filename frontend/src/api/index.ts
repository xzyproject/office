import { client, unwrap } from './client'
import type { LoginResponse, PageResult, UserProfile } from './types'

// 把查询条件包装成 Axios 需要的 { params: ... } 格式。
function params(input?: Record<string, unknown>) {
  return { params: input }
}

// 下面这些函数是前端访问后端接口的统一入口。
// 页面组件只调用这些函数，不直接拼 URL，后期接口变化时更容易维护。

export async function login(username: string, password: string) {
  return unwrap(client.post<LoginResponse>('/auth/login', { username, password }))
}

export async function fetchMe() {
  return unwrap(client.get<UserProfile>('/auth/me'))
}

export async function fetchDepartments() {
  return unwrap(client.get<Record<string, unknown>[]>('/departments'))
}

export async function saveDepartment(body: Record<string, unknown>) {
  return unwrap(client.post('/departments', body))
}

export async function deleteDepartment(id: number) {
  return unwrap(client.delete(`/departments/${id}`))
}

export async function fetchUsers(query?: Record<string, unknown>) {
  return unwrap(client.get<Record<string, unknown>[]>('/users', params(query)))
}

export async function saveUser(body: Record<string, unknown>) {
  return unwrap(client.post('/users', body))
}

export async function setUserActive(id: number, active: boolean) {
  return unwrap(client.post(`/users/${id}/active`, null, params({ active })))
}

export async function fetchCategories(query?: Record<string, unknown>) {
  return unwrap(client.get<Record<string, unknown>[]>('/categories', params(query)))
}

export async function saveCategory(body: Record<string, unknown>) {
  return unwrap(client.post('/categories', body))
}

export async function deleteCategory(id: number) {
  return unwrap(client.delete(`/categories/${id}`))
}

export async function fetchItems(query?: Record<string, unknown>) {
  return unwrap(client.get<Record<string, unknown>[]>('/items', params(query)))
}

export async function saveItem(body: Record<string, unknown>) {
  return unwrap(client.post('/items', body))
}

export async function deleteItem(id: number) {
  return unwrap(client.delete(`/items/${id}`))
}

export async function fetchInventory(query?: Record<string, unknown>) {
  return unwrap(client.get<Record<string, unknown>[]>('/inventory', params(query)))
}

export async function fetchLowStock() {
  return unwrap(client.get<Record<string, unknown>[]>('/inventory/low-stock'))
}

export async function adjustInventory(body: { itemId: number; delta: number; type?: string; note?: string }) {
  return unwrap(client.post('/inventory/adjust', body))
}

export async function fetchInventoryTransactions(query?: Record<string, unknown>) {
  return unwrap(client.get<PageResult<Record<string, unknown>>>('/inventory/transactions', params(query)))
}

export async function fetchDashboardSummary() {
  return unwrap(
    client.get<{
      itemCount: number
      inventoryQuantity: number
      lowStockCount: number
      pendingRequisitionCount: number
      approvedRequisitionCount: number
      monthlyFulfilledQuantity: number
    }>('/dashboard/summary'),
  )
}

export async function fetchDashboardRecentRequisitions() {
  return unwrap(client.get<Record<string, unknown>[]>('/dashboard/recent-requisitions'))
}

export async function fetchDashboardLowStock() {
  return unwrap(client.get<Record<string, unknown>[]>('/dashboard/low-stock'))
}

export async function fetchReports() {
  return unwrap(client.get<Record<string, unknown>>('/reports'))
}

export async function fetchRequisitions(query?: Record<string, unknown>) {
  return unwrap(client.get<Record<string, unknown>[]>('/requisitions', params(query)))
}

export async function fetchRequisition(id: number) {
  return unwrap(client.get<Record<string, unknown>>(`/requisitions/${id}`))
}

export async function createRequisition(body: Record<string, unknown>) {
  return unwrap(client.post<{ id: number }>('/requisitions', body))
}

export async function submitRequisition(id: number) {
  return unwrap(client.post(`/requisitions/${id}/submit`))
}

export async function approveRequisition(id: number, body?: Record<string, unknown>) {
  return unwrap(client.post(`/requisitions/${id}/approve`, body ?? {}))
}

export async function rejectRequisition(id: number, body?: Record<string, unknown>) {
  return unwrap(client.post(`/requisitions/${id}/reject`, body ?? {}))
}

export async function fulfillRequisition(id: number) {
  return unwrap(client.post(`/requisitions/${id}/fulfill`))
}

export async function fetchOperationLogs(query?: Record<string, unknown>) {
  return unwrap(client.get<PageResult<Record<string, unknown>>>('/logs', params(query)))
}

export async function chatWithAgent(message: string) {
  return unwrap(client.post<{ reply: string }>('/agent/chat', { message }))
}
