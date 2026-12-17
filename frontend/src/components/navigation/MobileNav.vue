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
  <nav class="mobile-nav" aria-label="Mobile navigation">
    <RouterLink to="/home">Home</RouterLink>
    <RouterLink to="/explore">Explore</RouterLink>
    <RouterLink :to="profilePath">Profile</RouterLink>
    <button type="button" @click="signOut">Sign out</button>
  </nav>
</template>

<style scoped>
.mobile-nav { position: fixed; z-index: 10; right: 0.75rem; bottom: 0.75rem; left: 0.75rem; display: grid; grid-template-columns: repeat(4, 1fr); border: 1px solid var(--color-decorative-border); border-radius: 18px; padding: 0.4rem; background: color-mix(in srgb, var(--color-surface) 92%, transparent); box-shadow: var(--shadow-card); backdrop-filter: blur(14px); }
.mobile-nav a, .mobile-nav button { min-height: 44px; border: 0; border-radius: var(--radius-control); color: var(--color-muted); background: transparent; text-align: center; text-decoration: none; cursor: pointer; font: inherit; font-size: 0.75rem; font-weight: 700; }
.mobile-nav a:hover, .mobile-nav a.router-link-active, .mobile-nav button:hover { color: var(--color-primary); background: var(--color-primary-tint); }
@media (min-width: 1024px) { .mobile-nav { display: none; } }
</style>
