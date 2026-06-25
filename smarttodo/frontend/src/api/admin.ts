import request from '@/utils/request'
import type { PageResult, Todo, User } from '@/types'

export const adminApi = {
  users: () => request.get<unknown, User[]>('/admin/users'),
  allTodos: (params: any) => request.get<unknown, PageResult<Todo>>('/admin/todos', { params }),
  stats: () => request.get<unknown, Record<string, number>>('/admin/stats')
}
