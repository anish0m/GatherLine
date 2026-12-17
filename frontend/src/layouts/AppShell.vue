<script setup lang="ts">
import DesktopNav from '@/components/navigation/DesktopNav.vue'
import MobileNav from '@/components/navigation/MobileNav.vue'
import ThemeControl from '@/components/navigation/ThemeControl.vue'
</script>

<template>
  <div class="app-layout">
    <DesktopNav />
    <div class="app-layout__content">
      <header class="app-layout__header">
        <RouterLink class="app-layout__brand" to="/home"><img src="/gatherline-logo.png" alt="" aria-hidden="true" />Gatherline</RouterLink>
        <ThemeControl compact />
      </header>
      <main class="app-layout__main"><RouterView /></main>
    </div>
    <MobileNav />
  </div>
</template>

<style scoped>
.app-layout { min-height: 100vh; color: var(--color-text); background: var(--color-canvas); }
.app-layout__content { min-width: 0; }
.app-layout__header { position: sticky; z-index: 5; top: 0; display: flex; align-items: center; justify-content: space-between; max-width: 82rem; margin: 0 auto; padding: 1.15rem clamp(1rem, 3vw, 2.75rem); background: color-mix(in srgb, var(--color-canvas) 88%, transparent); backdrop-filter: blur(16px); }
.app-layout__brand { display: inline-flex; align-items: center; gap: 0.55rem; color: var(--color-text); font-size: 1.1rem; font-weight: 850; letter-spacing: -0.04em; text-decoration: none; }
.app-layout__brand img { width: 2rem; height: 2rem; border-radius: 0.6rem; object-fit: cover; box-shadow: 0 4px 12px rgb(35 39 75 / 18%); }
.app-layout__main { max-width: 82rem; margin: 0 auto; padding: 1rem clamp(1rem, 3vw, 2.75rem) 5rem; }
@media (min-width: 1024px) { .app-layout { display: grid; grid-template-columns: 15.5rem minmax(0, 1fr); } .app-layout__header { padding-top: 1.35rem; } .app-layout__main { padding-top: 1.35rem; } }
</style>
