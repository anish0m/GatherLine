<script setup lang="ts">
withDefaults(defineProps<{
  message: string
  tone?: 'success' | 'error' | 'info'
}>(), { tone: 'info' })
</script>

<template>
  <div class="toast" :class="`toast--${tone}`" role="status" aria-live="polite">{{ message }}</div>
</template>

<style scoped>
.toast { width: min(100%, 24rem); border: 1px solid currentColor; border-radius: var(--radius-control); padding: 0.75rem 1rem; color: var(--color-primary); background: var(--color-surface); box-shadow: var(--shadow-card); }
.toast--success { color: var(--color-success); }
.toast--error { color: var(--color-error); }
</style>
