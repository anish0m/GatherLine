<script setup lang="ts">
import AppButton from '@/components/ui/AppButton.vue'
import Avatar from '@/components/social/Avatar.vue'
import ProfileStat from '@/components/social/ProfileStat.vue'
import type { ProfileSummary, User } from '@/types/domain'

defineProps<{ user: User; summary: ProfileSummary; isOwn: boolean; following?: boolean; followLoading?: boolean }>()
const emit = defineEmits<{ follow: []; connections: [kind: 'followers' | 'following']; edit: [] }>()
</script>

<template>
  <header class="profile-header">
    <div class="profile-header__identity"><Avatar :name="user.name" :color="user.avatarColor" size="large" /><div><p class="profile-header__eyebrow">Gatherline member</p><h1>{{ user.name }}</h1><p>@{{ user.username }}</p></div></div>
    <div class="profile-header__actions"><AppButton v-if="isOwn" variant="ghost" @click="emit('edit')">Edit profile</AppButton><AppButton v-else :aria-label="following ? 'Unfollow member' : 'Follow member'" :variant="following ? 'secondary' : 'primary'" :loading="followLoading" @click="emit('follow')">{{ following ? 'Following' : 'Follow' }}</AppButton></div>
    <div class="profile-header__stats"><ProfileStat label="Posts" :value="summary.totalPosts" /><button type="button" aria-label="View followers" @click="emit('connections', 'followers')"><ProfileStat label="Followers" :value="summary.totalFollowers" /></button><button type="button" aria-label="View following" @click="emit('connections', 'following')"><ProfileStat label="Following" :value="summary.totalFollowing" /></button><ProfileStat label="Likes received" :value="summary.totalLikesReceived" /></div>
  </header>
</template>

<style scoped>
.profile-header { display: grid; gap: 1.25rem; border-bottom: 1px solid var(--color-decorative-border); padding-bottom: 1.25rem; }
.profile-header__identity { display: flex; align-items: center; gap: 1rem; }
.profile-header__eyebrow { margin: 0 0 0.3rem; color: var(--color-primary); font-size: 0.75rem; font-weight: 800; letter-spacing: 0.08em; text-transform: uppercase; }
.profile-header h1 { margin: 0; font-size: clamp(1.75rem, 5vw, 2.5rem); }
.profile-header__identity p:last-child { margin: 0.25rem 0 0; color: var(--color-muted); }
.profile-header__actions { display: flex; justify-content: flex-start; }
.profile-header__stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 0.35rem; }
.profile-header__stats button { border: 0; border-radius: var(--radius-control); padding: 0.5rem 0.2rem; background: transparent; cursor: pointer; }
.profile-header__stats button:hover { background: var(--color-primary-tint); }
@media (min-width: 640px) { .profile-header { grid-template-columns: 1fr auto; align-items: center; } .profile-header__stats { grid-column: 1 / -1; max-width: 34rem; } }
</style>
