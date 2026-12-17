<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'

import { useSessionStore } from '@/stores/sessionStore'

const router = useRouter()
const session = useSessionStore()
const profilePath = computed(() => session.currentUser ? `/u/${session.currentUser.id}` : '/login')

function signOut(): void {
  session.signOut()
  void router.push('/login')
}
</script>

<template>
  <aside class="desktop-nav" aria-label="Primary navigation">
    <RouterLink class="desktop-nav__brand" to="/home">Gatherline</RouterLink>
    <nav class="desktop-nav__links">
      <RouterLink to="/home">Home</RouterLink>
      <RouterLink to="/explore">Explore</RouterLink>
      <RouterLink :to="profilePath">Profile</RouterLink>
      <RouterLink to="/settings">Settings</RouterLink>
    </nav>
    <button class="desktop-nav__signout" type="button" @click="signOut">Sign out</button>
  </aside>
</template>

<style scoped>
.desktop-nav { display: none; flex-direction: column; min-height: 100vh; gap: 2rem; border-right: 1px solid var(--color-decorative-border); padding: 2rem 1rem; background: var(--color-surface); }
.desktop-nav__brand { color: var(--color-primary); font-size: 1.25rem; font-weight: 800; text-decoration: none; }
.desktop-nav__links { display: grid; gap: 0.35rem; }
.desktop-nav__links a, .desktop-nav__signout { min-height: 44px; border: 0; border-radius: var(--radius-control); padding: 0.7rem 0.85rem; color: var(--color-muted); background: transparent; text-align: left; text-decoration: none; cursor: pointer; font-weight: 700; }
.desktop-nav__links a:hover, .desktop-nav__links a.router-link-active, .desktop-nav__signout:hover { color: var(--color-primary); background: var(--color-primary-tint); }
.desktop-nav__signout { margin-top: auto; font: inherit; }
@media (min-width: 1024px) { .desktop-nav { display: flex; } }
</style>
