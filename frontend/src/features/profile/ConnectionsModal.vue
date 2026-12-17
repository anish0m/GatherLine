<script setup lang="ts">
import AppButton from '@/components/ui/AppButton.vue'
import AppModal from '@/components/ui/AppModal.vue'
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import MemberCard from '@/components/social/MemberCard.vue'
import type { User } from '@/types/domain'

withDefaults(defineProps<{
  open: boolean
  title: string
  members?: User[]
  loading?: boolean
  error?: string
  page?: number
  totalPages?: number
}>(), { members: () => [], loading: false, page: 0, totalPages: 0 })

const emit = defineEmits<{ close: []; retry: []; page: [page: number]; follow: [user: User] }>()
</script>

<template>
  <AppModal :open="open" :title="title" @close="emit('close')">
    <div v-if="loading" class="connections__loading"><AppSkeleton v-for="item in 3" :key="item" height="58px" /></div>
    <ErrorState v-else-if="error" :message="error"><AppButton variant="ghost" @click="emit('retry')">Try again</AppButton></ErrorState>
    <EmptyState v-else-if="members.length === 0" title="No connections yet" message="This list is empty right now." />
    <div v-else class="connections__list"><MemberCard v-for="member in members" :key="member.id" :user="member" @follow="emit('follow', member)" /></div>
    <div v-if="!loading && !error && totalPages > 1" class="connections__pagination">
      <AppButton variant="ghost" :disabled="page <= 0" @click="emit('page', page - 1)">Previous</AppButton>
      <span>Page {{ page + 1 }} of {{ totalPages }}</span>
      <AppButton variant="ghost" :disabled="page >= totalPages - 1" @click="emit('page', page + 1)">Next</AppButton>
    </div>
  </AppModal>
</template>

<style scoped>
.connections__loading, .connections__list { display: grid; gap: 0.65rem; }
.connections__pagination { display: flex; align-items: center; justify-content: space-between; gap: 0.5rem; margin-top: 1rem; color: var(--color-muted); font-size: 0.8125rem; }
</style>
