<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  name?: string
  color?: string
  size?: 'small' | 'medium' | 'large'
}>(), { name: 'Member', color: 'var(--brand-periwinkle)', size: 'medium' })

const initials = computed(() => props.name.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase() || 'M')
</script>

<template>
  <span class="avatar" :class="`avatar--${size}`" :style="{ backgroundColor: color }" aria-hidden="true">{{ initials }}</span>
</template>

<style scoped>
.avatar { display: inline-grid; flex: 0 0 auto; place-items: center; border-radius: 50%; color: #211b38; font-weight: 800; }
.avatar--small { width: 32px; height: 32px; font-size: 0.7rem; }
.avatar--medium { width: 42px; height: 42px; font-size: 0.8rem; }
.avatar--large { width: 72px; height: 72px; font-size: 1.25rem; }
</style>
