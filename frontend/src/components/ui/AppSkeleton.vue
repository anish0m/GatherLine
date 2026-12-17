<script setup lang="ts">
withDefaults(defineProps<{ width?: string; height?: string }>(), { width: '100%', height: '1rem' })
</script>

<template>
  <span class="skeleton" aria-hidden="true" :style="{ width, height }"></span>
</template>

<style scoped>
.skeleton { display: block; border-radius: 0.5rem; background: linear-gradient(90deg, var(--color-raised-surface), var(--color-primary-tint), var(--color-raised-surface)); background-size: 200% 100%; animation: shimmer 1.4s ease-in-out infinite; }
@keyframes shimmer { from { background-position: 200% 0; } to { background-position: -200% 0; } }
</style>
