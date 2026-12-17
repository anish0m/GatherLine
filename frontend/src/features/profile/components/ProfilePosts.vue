<script setup lang="ts">
import EmptyState from '@/components/ui/EmptyState.vue'
import PostCard from '@/components/social/PostCard.vue'
import type { Post } from '@/types/domain'

defineProps<{ posts: Post[] }>()
const emit = defineEmits<{ like: [post: Post]; edit: [post: Post]; delete: [post: Post] }>()
</script>

<template>
  <section class="profile-posts" aria-labelledby="profile-posts-title">
    <h2 id="profile-posts-title">Posts</h2>
    <EmptyState v-if="posts.length === 0" title="No posts yet" message="There are no posts to show here." />
    <div v-else class="profile-posts__list"><PostCard v-for="post in posts" :key="post.id" :post="post" @like="emit('like', post)" @edit="emit('edit', post)" @delete="emit('delete', post)" /></div>
  </section>
</template>

<style scoped>
.profile-posts { display: grid; gap: 0.8rem; }
.profile-posts h2 { margin: 0; font-size: 1.25rem; }
.profile-posts__list { display: grid; gap: 0.8rem; }
</style>
