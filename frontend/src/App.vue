<script setup lang="ts">
import { onMounted } from 'vue'
import { useThemeStore } from './stores/themeStore'

const appName = 'Gatherline'
const themeStore = useThemeStore()

onMounted(() => themeStore.initialize())
</script>

<template>
  <main class="app-shell">
    <p class="eyebrow">Community, thoughtfully connected</p>
    <h1>{{ appName }}</h1>
    <p class="status">Frontend scaffold ready.</p>
  </main>
</template>

<style>
.app-shell {
  display: grid;
  min-height: 100vh;
  place-content: center;
  padding: 2rem;
  text-align: center;
}

.eyebrow {
  margin: 0 0 0.75rem;
  color: var(--color-primary);
  font-size: 0.875rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

h1 {
  margin: 0;
  color: var(--color-primary);
  font-size: clamp(2.5rem, 8vw, 4.5rem);
  line-height: 1;
}

.status {
  margin: 1rem 0 0;
  color: var(--color-muted);
}
</style>
