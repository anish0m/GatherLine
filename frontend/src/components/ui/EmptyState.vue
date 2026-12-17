<script setup lang="ts">
defineProps<{ title: string; message: string }>()
</script>

<template>
  <section class="state" aria-live="polite">
    <h2>{{ title }}</h2>
    <p>{{ message }}</p>
    <slot />
  </section>
</template>

<style scoped>
.state { border: 1px dashed var(--color-control-border); border-radius: var(--radius-card); padding: 2rem 1.25rem; color: var(--color-muted); background: var(--color-surface); text-align: center; }
.state h2 { margin: 0; color: var(--color-text); font-size: 1.125rem; }
.state p { margin: 0.5rem 0 0; }
</style>
