<script setup lang="ts">
withDefaults(defineProps<{ active: 'following' | 'discover' }>(), { active: 'following' })
const emit = defineEmits<{ change: [tab: 'following' | 'discover'] }>()
</script>

<template>
  <div class="feed-tabs" role="tablist" aria-label="Feed type">
    <button type="button" role="tab" :aria-selected="active === 'following'" :class="{ active: active === 'following' }" @click="emit('change', 'following')">Following</button>
    <button type="button" role="tab" :aria-selected="active === 'discover'" :class="{ active: active === 'discover' }" @click="emit('change', 'discover')">Discover</button>
  </div>
</template>

<style scoped>
.feed-tabs { display: flex; gap: 0.3rem; border-bottom: 1px solid var(--color-decorative-border); }
.feed-tabs button { min-height: 44px; border: 0; border-bottom: 3px solid transparent; padding: 0.55rem 0.85rem; color: var(--color-muted); background: transparent; cursor: pointer; font-weight: 800; }
.feed-tabs button.active { border-bottom-color: var(--color-primary); color: var(--color-primary); }
</style>
