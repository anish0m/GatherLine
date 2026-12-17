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
        <RouterLink class="app-layout__brand" to="/home">Gatherline</RouterLink>
        <ThemeControl />
      </header>
      <main class="app-layout__main"><RouterView /></main>
    </div>
    <MobileNav />
  </div>
</template>

<style scoped>
.app-layout { min-height: 100vh; color: var(--color-text); background: var(--color-canvas); }
.app-layout__content { min-width: 0; }
.app-layout__header { display: flex; align-items: center; justify-content: space-between; max-width: 76rem; margin: 0 auto; padding: 1.25rem 1.5rem; }
.app-layout__brand { color: var(--color-primary); font-size: 1.25rem; font-weight: 800; text-decoration: none; }
.app-layout__main { max-width: 76rem; margin: 0 auto; padding: 1rem 1.5rem 5rem; }
@media (min-width: 1024px) { .app-layout { display: grid; grid-template-columns: 14rem minmax(0, 1fr); } .app-layout__header { padding-top: 1.5rem; } .app-layout__main { padding-top: 1.5rem; } }
</style>
