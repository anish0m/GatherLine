<script setup lang="ts">
defineProps<{ title?: string; message: string }>()
</script>

<template>
  <section class="state" role="alert">
    <h2>{{ title ?? 'Something went wrong' }}</h2>
    <p>{{ message }}</p>
    <slot />
  </section>
</template>

<style scoped>
.state { border: 1px solid color-mix(in srgb, var(--color-error) 55%, transparent); border-radius: var(--radius-card); padding: 2rem 1.25rem; color: var(--color-error); background: var(--color-surface); text-align: center; }
.state h2 { margin: 0; font-size: 1.125rem; }
.state p { margin: 0.5rem 0 0; }
</style>
