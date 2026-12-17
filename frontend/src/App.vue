<script setup lang="ts">
import { onMounted } from 'vue'
import { useThemeStore } from './stores/themeStore'

const themeStore = useThemeStore()

onMounted(() => themeStore.initialize())
</script>

<template>
  <RouterView />
</template>

<style>
</style>
