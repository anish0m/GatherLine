<script setup lang="ts">
import { computed } from 'vue'

import type { Post } from '@/types/domain'
import Avatar from './Avatar.vue'

const props = defineProps<{ post: Post }>()
const emit = defineEmits<{
  like: []
  comment: []
  edit: []
  delete: []
  'copy-link': []
}>()

const authorName = computed(() => props.post.author?.name || 'Member')
const username = computed(() => props.post.author?.username ? `@${props.post.author.username}` : '')
const likeLabel = computed(() => props.post.likedByMe ? 'Unlike post' : 'Like post')
const formattedTime = computed(() => new Date(props.post.createdAt).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' }))
</script>

<template>
  <article class="post-card" :aria-labelledby="`post-${post.id}-author`">
    <header class="post-card__header">
      <Avatar :name="authorName" :color="post.author?.avatarColor" />
      <div>
        <h2 :id="`post-${post.id}-author`">{{ authorName }}</h2>
        <p v-if="username" class="post-card__username">{{ username }}</p>
      </div>
      <span class="post-card__spacer"></span>
      <button type="button" class="post-card__icon" aria-label="Copy post link" @click="emit('copy-link')">↗</button>
    </header>
    <p class="post-card__text">{{ post.text }}</p>
    <time class="post-card__time" :datetime="post.createdAt">{{ formattedTime }}</time>
    <footer class="post-card__footer">
      <button type="button" class="post-card__action" :class="{ 'post-card__action--active': post.likedByMe }" :aria-label="likeLabel" @click="emit('like')">
        <span aria-hidden="true">♡</span><span v-if="post.likeCount !== undefined">{{ post.likeCount }}</span>
      </button>
      <button type="button" class="post-card__action" aria-label="View comments" @click="emit('comment')">
        <span aria-hidden="true">◌</span><span v-if="post.commentCount !== undefined">{{ post.commentCount }}</span>
      </button>
      <template v-if="post.isMine">
        <button type="button" class="post-card__action post-card__action--owner" aria-label="Edit post" @click="emit('edit')">Edit</button>
        <button type="button" class="post-card__action post-card__action--owner" aria-label="Delete post" @click="emit('delete')">Delete</button>
      </template>
    </footer>
  </article>
</template>

<style scoped>
.post-card { display: grid; gap: 0.8rem; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 1.15rem; color: var(--color-text); background: var(--color-surface); box-shadow: var(--shadow-soft); transition: transform var(--motion-fast) ease, box-shadow var(--motion-fast) ease; }
.post-card:hover { transform: translateY(-2px); box-shadow: var(--shadow-card); }
.post-card__header { display: flex; align-items: center; gap: 0.7rem; }
.post-card__header h2 { margin: 0; font-size: 1rem; letter-spacing: -0.02em; }
.post-card__username, .post-card__time { margin: 0.15rem 0 0; color: var(--color-muted); font-size: 0.8125rem; }
.post-card__spacer { flex: 1; }
.post-card__icon, .post-card__action { min-height: 40px; border: 0; border-radius: var(--radius-control); padding: 0.5rem 0.65rem; color: var(--color-muted); background: transparent; cursor: pointer; font: inherit; font-weight: 700; }
.post-card__icon:hover, .post-card__action:hover { color: var(--color-primary); background: var(--color-primary-tint); }
.post-card__text { margin: 0; white-space: pre-wrap; overflow-wrap: anywhere; line-height: 1.55; }
.post-card__footer { display: flex; flex-wrap: wrap; gap: 0.35rem; align-items: center; border-top: 1px solid var(--color-decorative-border); padding-top: 0.55rem; }
.post-card__action--active { color: var(--color-primary); }
.post-card__action--owner { margin-left: auto; color: var(--color-primary); }
.post-card__action--owner + .post-card__action--owner { margin-left: 0; color: var(--color-error); }
</style>
