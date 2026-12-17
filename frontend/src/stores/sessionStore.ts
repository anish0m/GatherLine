import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import type { User } from '@/types/domain'

export const useSessionStore = defineStore('session', () => {
  const currentUser = ref<User | null>(null)
  const isAuthenticated = computed(() => currentUser.value !== null)

  function setAuthenticatedUser(user: User): void {
    currentUser.value = user
  }

  function signOut(): void {
    currentUser.value = null
  }

  return { currentUser, isAuthenticated, setAuthenticatedUser, signOut }
})
