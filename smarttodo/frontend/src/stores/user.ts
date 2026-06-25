import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { User } from '@/types'
import { authApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('smarttodo_token') || '')
  const user = ref<User | null>(
    localStorage.getItem('smarttodo_user')
      ? JSON.parse(localStorage.getItem('smarttodo_user') as string)
      : null
  )

  function setAuth(t: string, u: User) {
    token.value = t
    user.value = u
    localStorage.setItem('smarttodo_token', t)
    localStorage.setItem('smarttodo_user', JSON.stringify(u))
  }

  function clear() {
    token.value = ''
    user.value = null
    localStorage.removeItem('smarttodo_token')
    localStorage.removeItem('smarttodo_user')
  }

  async function refreshMe() {
    const me = await authApi.me()
    user.value = me
    localStorage.setItem('smarttodo_user', JSON.stringify(me))
    return me
  }

  return { token, user, setAuth, clear, refreshMe }
})
