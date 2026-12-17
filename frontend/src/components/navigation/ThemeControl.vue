<script setup lang="ts">
import { computed } from 'vue'

import { useThemeStore } from '@/stores/themeStore'

const themeStore = useThemeStore()
const themePreference = computed(() => themeStore.preference)

function updateTheme(event: Event): void {
  themeStore.setPreference((event.target as HTMLSelectElement).value as 'light' | 'dark' | 'system')
}
</script>

<template>
  <label class="theme-control">
    <span class="theme-control__label">Theme</span>
    <select :value="themePreference" aria-label="Choose color theme" @change="updateTheme">
      <option value="system">System</option>
      <option value="light">Light</option>
      <option value="dark">Dark</option>
    </select>
  </label>
</template>

<style scoped>
.theme-control { display: inline-flex; align-items: center; gap: 0.5rem; color: var(--color-muted); font-size: 0.8125rem; font-weight: 700; }
.theme-control select { min-height: 40px; border: 1px solid var(--color-control-border); border-radius: var(--radius-control); padding: 0.4rem 0.6rem; color: var(--color-text); background: var(--color-surface); }
.theme-control__label { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); white-space: nowrap; }
</style>
