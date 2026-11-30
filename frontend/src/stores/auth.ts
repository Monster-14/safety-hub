import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import type { UserView } from '../api/types'

const TOKEN_KEY = 'safetyhub_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(sessionStorage.getItem(TOKEN_KEY) || '')
  const user = ref<UserView | null>(null)

  const loggedIn = computed(() => Boolean(token.value))
  const admin = computed(() => user.value?.role === 'ADMIN')

  function setSession(nextToken: string, nextUser: UserView) {
    token.value = nextToken
    user.value = nextUser
    sessionStorage.setItem(TOKEN_KEY, nextToken)
  }

  function clear() {
    token.value = ''
    user.value = null
    sessionStorage.removeItem(TOKEN_KEY)
  }

  return { token, user, loggedIn, admin, setSession, clear }
})
