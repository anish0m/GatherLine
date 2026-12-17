<script setup lang="ts">
import { onMounted } from 'vue'

import ThemeControl from '@/components/navigation/ThemeControl.vue'
import { useThemeStore } from '@/stores/themeStore'

const themeStore = useThemeStore()
onMounted(() => themeStore.initialize())
</script>

<template>
  <section class="settings-card" aria-labelledby="appearance-title">
    <div><h2 id="appearance-title">Appearance</h2><p>Choose how Gatherline looks on this device.</p></div>
    <ThemeControl />
  </section>
</template>

<style scoped>
.settings-card { display: flex; align-items: center; justify-content: space-between; gap: 1rem; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 1.1rem 1.25rem; background: var(--color-surface); }
.settings-card h2 { margin: 0; font-size: 1.1rem; }
.settings-card p { margin: 0.35rem 0 0; color: var(--color-muted); font-size: 0.875rem; }
@media (max-width: 480px) { .settings-card { align-items: start; flex-direction: column; } }
</style>
