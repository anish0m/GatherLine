<script setup lang="ts">
defineProps<{ label: string; value: number }>()
</script>

<template>
  <div class="profile-stat"><strong>{{ value }}</strong><span>{{ label }}</span></div>
</template>

<style scoped>
.profile-stat { display: grid; gap: 0.15rem; text-align: center; }
.profile-stat strong { color: var(--color-text); font-size: 1.2rem; }
.profile-stat span { color: var(--color-muted); font-size: 0.75rem; }
</style>
