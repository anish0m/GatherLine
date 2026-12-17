<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
  <section class="placeholder" :aria-labelledby="`${String(route.name)}-title`">
    <p class="placeholder__eyebrow">Gatherline</p>
    <h1 :id="`${String(route.name)}-title`">{{ route.meta.label }}</h1>
    <p>This page is ready for the next implementation task.</p>
  </section>
</template>

<style scoped>
.placeholder { max-width: 42rem; margin: 0 auto; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 2rem; background: var(--color-surface); box-shadow: var(--shadow-card); }
.placeholder__eyebrow { margin: 0 0 0.5rem; color: var(--color-primary); font-size: 0.8125rem; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; }
.placeholder h1 { margin: 0; color: var(--color-text); font-size: 2rem; }
.placeholder p:last-child { margin: 0.75rem 0 0; color: var(--color-muted); }
</style>
