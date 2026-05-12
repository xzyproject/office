// 前后端共享的基础类型定义。
// TypeScript 类型不会出现在运行后的浏览器代码中，但能在开发阶段帮助检查字段是否写错。

export type ApiEnvelope<T> = {
  code: number
  message: string
  data: T
}

export type Role = 'ADMIN' | 'MANAGER' | 'STAFF'

export type UserProfile = {
  id: number
  username: string
  realName: string
  role: Role
  deptId: number
}

export type LoginResponse = {
  token: string
  user: UserProfile
}

export type PageResult<T> = {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export type OptionRecord = Record<string, unknown>
