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
    <RouterLink class="desktop-nav__brand" to="/home"><img src="/gatherline-logo.png" alt="" aria-hidden="true" />Gatherline</RouterLink>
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
.desktop-nav { display: none; flex-direction: column; min-height: 100vh; gap: 2rem; padding: 2rem 1.1rem 1.25rem; color: #eef0ff; background: linear-gradient(160deg, #171a35 0%, #29245a 60%, #403579 100%); }
.desktop-nav__brand { display: inline-flex; align-items: center; gap: 0.55rem; color: #fff; font-size: 1.35rem; font-weight: 850; letter-spacing: -0.05em; text-decoration: none; }
.desktop-nav__brand img { width: 2.2rem; height: 2.2rem; border: 2px solid rgb(255 255 255 / 30%); border-radius: 0.7rem; object-fit: cover; box-shadow: 0 5px 14px rgb(0 0 0 / 20%); }
.desktop-nav__links { display: grid; gap: 0.4rem; }
.desktop-nav__links a, .desktop-nav__signout { min-height: 48px; border: 0; border-radius: 13px; padding: 0.75rem 0.9rem; color: #b9bddb; background: transparent; text-align: left; text-decoration: none; cursor: pointer; font-weight: 750; transition: background-color var(--motion-fast) ease, color var(--motion-fast) ease, transform var(--motion-fast) ease; }
.desktop-nav__links a:hover, .desktop-nav__links a.router-link-active, .desktop-nav__signout:hover { color: #fff; background: rgb(255 255 255 / 13%); transform: translateX(2px); }
.desktop-nav__signout { margin-top: auto; font: inherit; }
@media (min-width: 1024px) { .desktop-nav { display: flex; } }
</style>
