<script setup lang="ts">
import type { User } from '@/types/domain'
import Avatar from './Avatar.vue'

defineProps<{ user: User; loading?: boolean }>()
const emit = defineEmits<{ follow: [] }>()
</script>

<template>
  <article class="member-card">
    <Avatar :name="user.name" :color="user.avatarColor" />
    <div class="member-card__identity">
      <RouterLink :to="`/u/${user.id}`">{{ user.name }}</RouterLink>
      <span>@{{ user.username }}</span>
    </div>
    <button v-if="user.followedByMe !== undefined" type="button" class="member-card__follow" :disabled="loading" @click="emit('follow')">
      {{ user.followedByMe ? 'Following' : 'Follow' }}
    </button>
  </article>
</template>

<style scoped>
.member-card { display: flex; align-items: center; gap: 0.7rem; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 0.8rem; background: var(--color-surface); }
.member-card__identity { display: grid; min-width: 0; gap: 0.15rem; }
.member-card__identity a { overflow: hidden; color: var(--color-text); font-weight: 700; text-overflow: ellipsis; text-decoration: none; }
.member-card__identity a:hover { color: var(--color-primary); }
.member-card__identity span { color: var(--color-muted); font-size: 0.8125rem; }
.member-card__follow { min-height: 40px; margin-left: auto; border: 1px solid var(--color-control-border); border-radius: var(--radius-control); padding: 0.45rem 0.7rem; color: var(--color-primary); background: transparent; cursor: pointer; font-weight: 700; }
</style>
