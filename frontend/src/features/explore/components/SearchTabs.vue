<script setup lang="ts">
withDefaults(defineProps<{ active: 'people' | 'posts' }>(), { active: 'people' })
const emit = defineEmits<{ change: [tab: 'people' | 'posts'] }>()
</script>

<template>
  <div class="search-tabs" role="tablist" aria-label="Search type">
    <button type="button" role="tab" :aria-selected="active === 'people'" :class="{ active: active === 'people' }" @click="emit('change', 'people')">People</button>
    <button type="button" role="tab" :aria-selected="active === 'posts'" :class="{ active: active === 'posts' }" @click="emit('change', 'posts')">Posts</button>
  </div>
</template>

<style scoped>
.search-tabs { display: flex; gap: 0.25rem; }
.search-tabs button { min-height: 42px; border: 0; border-radius: var(--radius-control); padding: 0.5rem 0.8rem; color: var(--color-muted); background: transparent; cursor: pointer; font-weight: 800; }
.search-tabs button.active { color: var(--color-primary); background: var(--color-primary-tint); }
</style>
