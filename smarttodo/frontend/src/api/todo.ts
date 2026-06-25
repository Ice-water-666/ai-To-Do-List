import request from '@/utils/request'
import type { AiSuggestVO, Category, PageResult, Todo } from '@/types'

export interface TodoQuery {
  status?: string
  priority?: string
  categoryId?: number
  keyword?: string
  current?: number
  size?: number
}

export const todoApi = {
  list: (params: TodoQuery) => request.get<unknown, PageResult<Todo>>('/todos', { params }),
  detail: (id: number) => request.get<unknown, Todo>(`/todos/${id}`),
  create: (data: Partial<Todo>) => request.post<unknown, Todo>('/todos', data),
  update: (id: number, data: Partial<Todo>) => request.put<unknown, Todo>(`/todos/${id}`, data),
  remove: (id: number) => request.delete(`/todos/${id}`),
  changeStatus: (id: number, status: string) =>
    request.put<unknown, Todo>(`/todos/${id}/status`, { status }),
  submit:   (id: number) => request.post<unknown, Todo>(`/todos/${id}/submit`),
  start:    (id: number) => request.post<unknown, Todo>(`/todos/${id}/start`),
  complete: (id: number) => request.post<unknown, Todo>(`/todos/${id}/complete`),
  archive:  (id: number) => request.post<unknown, Todo>(`/todos/${id}/archive`),
  aiSuggest: (title: string, description?: string) =>
    request.get<unknown, AiSuggestVO>('/todos/ai/suggest', { params: { title, description } })
}

export const categoryApi = {
  list: () => request.get<unknown, Category[]>('/categories')
}
