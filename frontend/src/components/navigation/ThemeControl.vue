<script setup lang="ts">
import { computed } from 'vue'

import { useThemeStore } from '@/stores/themeStore'

const props = withDefaults(defineProps<{ compact?: boolean }>(), { compact: false })
const themeStore = useThemeStore()
const themePreference = computed(() => themeStore.preference)
const compactLabel = computed(() => themeStore.resolvedTheme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode')

function updateTheme(event: Event): void {
  themeStore.setPreference((event.target as HTMLSelectElement).value as 'light' | 'dark' | 'system')
}

function toggleTheme(): void {
  themeStore.setPreference(themeStore.resolvedTheme === 'dark' ? 'light' : 'dark')
}
</script>

<template>
  <button v-if="props.compact" class="theme-toggle" type="button" :aria-label="compactLabel" :title="compactLabel" @click="toggleTheme">
    <svg v-if="themeStore.resolvedTheme === 'dark'" viewBox="0 0 24 24" aria-hidden="true"><path d="M20.5 15.3A8.5 8.5 0 0 1 8.7 3.5 8.5 8.5 0 1 0 20.5 15.3Z" /></svg>
    <svg v-else viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" /></svg>
  </button>
  <label v-else class="theme-control">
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
.theme-toggle { display: inline-grid; width: 42px; height: 42px; place-items: center; border: 1px solid var(--color-decorative-border); border-radius: 50%; color: var(--color-text); background: var(--color-surface); cursor: pointer; box-shadow: var(--shadow-soft); transition: transform var(--motion-fast) ease, background-color var(--motion-fast) ease; }
.theme-toggle:hover { background: var(--color-primary-tint); transform: translateY(-1px); }
.theme-toggle svg { width: 19px; height: 19px; fill: none; stroke: currentColor; stroke-linecap: round; stroke-linejoin: round; stroke-width: 1.8; }
.theme-control__label { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); white-space: nowrap; }
</style>
