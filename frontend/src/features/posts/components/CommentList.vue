<script setup lang="ts">
import EmptyState from '@/components/ui/EmptyState.vue'
import CommentItem from '@/components/social/CommentItem.vue'
import type { Comment } from '@/types/domain'

defineProps<{ comments: Comment[] }>()
const emit = defineEmits<{ edit: [comment: Comment]; delete: [comment: Comment] }>()
</script>

<template>
  <EmptyState v-if="comments.length === 0" title="No comments yet" message="Start the discussion." />
  <div v-else class="comment-list"><CommentItem v-for="comment in comments" :key="comment.id" :comment="comment" @edit="emit('edit', comment)" @delete="emit('delete', comment)" /></div>
</template>

<style scoped>
.comment-list { display: grid; }
</style>
