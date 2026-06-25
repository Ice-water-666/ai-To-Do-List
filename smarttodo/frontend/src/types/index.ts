/** 通用 API 响应 */
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

/** 用户 */
export interface User {
  id: number
  username: string
  email?: string
  role: 'USER' | 'ADMIN'
  createdAt?: string
  updatedAt?: string
}

/** 登录结果 */
export interface LoginVO {
  token: string
  userId: number
  username: string
  role: string
}

/** 分类 */
export interface Category {
  id: number
  name: string
  description?: string
  color?: string
}

/** 待办 */
export interface Todo {
  id: number
  title: string
  description?: string
  categoryId?: number
  userId: number
  priority: 'HIGH' | 'MEDIUM' | 'LOW'
  status: 'DRAFT' | 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'ARCHIVED'
  dueDate?: string
  aiTag?: string
  aiSummary?: string
  createdAt: string
  updatedAt: string
  username?: string
  categoryName?: string
  categoryColor?: string
  statusDesc?: string
  priorityDesc?: string
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

/** AI 推荐 */
export interface AiSuggestVO {
  tag: string
  priority: 'HIGH' | 'MEDIUM' | 'LOW'
  summary: string
}

/** 状态流转 */
export const STATUS_OPTIONS = [
  { value: 'DRAFT',       label: '草稿',   color: '#909399' },
  { value: 'PENDING',     label: '待分配', color: '#E6A23C' },
  { value: 'IN_PROGRESS', label: '进行中', color: '#409EFF' },
  { value: 'COMPLETED',   label: '已完成', color: '#67C23A' },
  { value: 'ARCHIVED',    label: '已归档', color: '#C0C4CC' }
]

export const PRIORITY_OPTIONS = [
  { value: 'HIGH',   label: '高', color: '#F56C6C' },
  { value: 'MEDIUM', label: '中', color: '#E6A23C' },
  { value: 'LOW',    label: '低', color: '#67C23A' }
]
