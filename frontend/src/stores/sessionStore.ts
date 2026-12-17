import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import type { User } from '@/types/domain'

export const useSessionStore = defineStore('session', () => {
  const currentUser = ref<User | null>(null)
  const isAuthenticated = computed(() => currentUser.value !== null)

  function setAuthenticatedUser(user: User): void {
    currentUser.value = user
  }

  function clearSession(): void {
    currentUser.value = null
  }

  function signOut(): void {
    clearSession()
  }

  return { currentUser, isAuthenticated, setAuthenticatedUser, clearSession, signOut }
})
