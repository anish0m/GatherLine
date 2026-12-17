<script setup lang="ts">
import type { Comment } from '@/types/domain'
import Avatar from './Avatar.vue'

defineProps<{ comment: Comment }>()
const emit = defineEmits<{ edit: []; delete: [] }>()
</script>

<template>
  <article class="comment-item">
    <Avatar :name="comment.author?.name || 'Member'" :color="comment.author?.avatarColor" size="small" />
    <div class="comment-item__body">
      <strong>{{ comment.author?.name || 'Member' }}</strong>
      <p>{{ comment.text }}</p>
      <div v-if="comment.isMine" class="comment-item__actions">
        <button type="button" aria-label="Edit comment" @click="emit('edit')">Edit</button>
        <button type="button" aria-label="Delete comment" @click="emit('delete')">Delete</button>
      </div>
    </div>
  </article>
</template>

<style scoped>
.comment-item { display: flex; gap: 0.65rem; padding: 0.75rem 0; border-bottom: 1px solid var(--color-decorative-border); }
.comment-item__body { min-width: 0; }
.comment-item__body strong { font-size: 0.875rem; }
.comment-item__body p { margin: 0.25rem 0 0; white-space: pre-wrap; overflow-wrap: anywhere; }
.comment-item__actions { display: flex; gap: 0.5rem; margin-top: 0.35rem; }
.comment-item__actions button { border: 0; padding: 0; color: var(--color-primary); background: transparent; cursor: pointer; font-size: 0.75rem; font-weight: 700; }
.comment-item__actions button:last-child { color: var(--color-error); }
</style>
