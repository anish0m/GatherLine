<script setup lang="ts">
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import PostCard from '@/components/social/PostCard.vue'
import type { Post } from '@/types/domain'

withDefaults(defineProps<{ posts?: Post[]; loading?: boolean; error?: string }>(), { posts: () => [], loading: false })
</script>

<template>
  <aside class="rail" aria-labelledby="popular-title">
    <h2 id="popular-title">Popular</h2>
    <div v-if="loading" class="rail__list"><AppSkeleton v-for="item in 2" :key="item" height="120px" /></div>
    <ErrorState v-else-if="error" :message="error" />
    <EmptyState v-else-if="posts.length === 0" title="No popular posts" message="Popular posts will appear here." />
    <div v-else class="rail__list"><PostCard v-for="post in posts" :key="post.id" :post="post" /></div>
  </aside>
</template>

<style scoped>
.rail { display: grid; gap: 0.75rem; }
.rail h2 { margin: 0; font-size: 1.1rem; }
.rail__list { display: grid; gap: 0.75rem; }
</style>
