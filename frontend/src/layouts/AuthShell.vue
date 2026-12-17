<script setup lang="ts">
import ThemeControl from '@/components/navigation/ThemeControl.vue'
</script>

<template>
  <div class="auth-shell">
    <header class="auth-shell__header">
      <RouterLink class="auth-shell__brand" to="/login">Gatherline</RouterLink>
      <ThemeControl />
    </header>
    <main class="auth-shell__main"><RouterView /></main>
  </div>
</template>

<style scoped>
.auth-shell { min-height: 100vh; color: var(--color-text); background: var(--color-canvas); }
.auth-shell__header { display: flex; align-items: center; justify-content: space-between; max-width: 76rem; margin: 0 auto; padding: 1.25rem 1.5rem; }
.auth-shell__brand { color: var(--color-primary); font-size: 1.25rem; font-weight: 800; text-decoration: none; }
.auth-shell__main { padding: 2rem 1.5rem 4rem; }
</style>
