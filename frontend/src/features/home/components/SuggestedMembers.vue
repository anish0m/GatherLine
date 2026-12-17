<script setup lang="ts">
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import MemberCard from '@/components/social/MemberCard.vue'
import type { User } from '@/types/domain'

withDefaults(defineProps<{ members?: User[]; loading?: boolean; error?: string }>(), { members: () => [], loading: false })
const emit = defineEmits<{ follow: [user: User] }>()
</script>

<template>
  <aside class="suggestions" aria-labelledby="suggestions-title">
    <h2 id="suggestions-title">Suggested people</h2>
    <div v-if="loading" class="suggestions__list"><AppSkeleton v-for="item in 2" :key="item" height="58px" /></div>
    <ErrorState v-else-if="error" :message="error" />
    <EmptyState v-else-if="members.length === 0" title="No suggestions" message="You are all caught up." />
    <div v-else class="suggestions__list"><MemberCard v-for="member in members" :key="member.id" :user="member" @follow="emit('follow', member)" /></div>
  </aside>
</template>

<style scoped>
.suggestions { display: grid; gap: 0.75rem; }
.suggestions h2 { margin: 0; font-size: 1.1rem; }
.suggestions__list { display: grid; gap: 0.6rem; }
</style>
