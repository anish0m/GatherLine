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
.auth-shell { min-height: 100vh; color: var(--color-text); background: radial-gradient(circle at 15% 0%, rgb(169 155 255 / 20%), transparent 28rem), radial-gradient(circle at 90% 100%, rgb(255 150 125 / 12%), transparent 26rem), var(--color-canvas); }
.auth-shell__header { display: flex; align-items: center; justify-content: space-between; max-width: 82rem; margin: 0 auto; padding: 1.35rem clamp(1rem, 4vw, 3rem); }
.auth-shell__brand { color: var(--color-text); font-size: 1.1rem; font-weight: 850; letter-spacing: -0.04em; text-decoration: none; }
.auth-shell__brand::before { display: inline-block; width: 0.65rem; height: 0.65rem; margin-right: 0.45rem; border-radius: 0.22rem; background: linear-gradient(135deg, var(--color-primary), var(--brand-coral)); content: ''; transform: rotate(12deg); }
.auth-shell__main { display: grid; min-height: calc(100vh - 5rem); align-items: center; padding: 2rem 1.5rem 4rem; }
</style>
