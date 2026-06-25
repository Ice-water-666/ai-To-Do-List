import request from '@/utils/request'
import type { LoginVO, User } from '@/types'

export const authApi = {
  register: (data: { username: string; password: string; email?: string }) =>
    request.post<unknown, LoginVO>('/auth/register', data),
  login: (data: { username: string; password: string }) =>
    request.post<unknown, LoginVO>('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  me: () => request.get<unknown, User>('/auth/me')
}
