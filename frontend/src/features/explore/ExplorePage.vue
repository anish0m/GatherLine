<script setup lang="ts">
import { onMounted, ref } from 'vue'

import AppButton from '@/components/ui/AppButton.vue'
import AppInput from '@/components/ui/AppInput.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import MemberCard from '@/components/social/MemberCard.vue'
import PostCard from '@/components/social/PostCard.vue'
import { useSocialApi } from '@/services/apiContext'
import { ApiError } from '@/types/api'
import type { Page, Post, User } from '@/types/domain'
import SearchTabs from './components/SearchTabs.vue'

const api = useSocialApi()
const query = ref('')
const submittedQuery = ref('')
const activeTab = ref<'people' | 'posts'>('people')
const people = ref<User[]>([])
const posts = ref<Post[]>([])
const popularPosts = ref<Post[]>([])
const loading = ref(false)
const error = ref('')
const unavailable = ref(false)

async function search(): Promise<void> {
  submittedQuery.value = query.value.trim()
  if (!submittedQuery.value) {
    people.value = []
    posts.value = []
    return
  }
  loading.value = true
  error.value = ''
  unavailable.value = false
  try {
    const result: Page<User> | Page<Post> = activeTab.value === 'people'
      ? await api.searchPeople(submittedQuery.value, 0, 20)
      : await api.searchPosts(submittedQuery.value, 0, 20)
    if (activeTab.value === 'people') people.value = result.content as User[]
    else posts.value = result.content as Post[]
  } catch (searchError) {
    if ((searchError instanceof ApiError && searchError.status === 501) || api.mode === 'connected') unavailable.value = true
    else error.value = 'Search failed. Please try again.'
  } finally { loading.value = false }
}

async function selectTab(tab: 'people' | 'posts'): Promise<void> {
  activeTab.value = tab
  if (submittedQuery.value) await search()
}

async function follow(user: User): Promise<void> {
  try { await api.follow(user.id); user.followedByMe = true } catch { error.value = 'We could not follow that member.' }
}

onMounted(async () => {
  try { popularPosts.value = await api.getPopularPosts() } catch { /* connected mode may not expose discovery previews */ }
})
</script>

<template>
  <section class="explore" aria-labelledby="explore-title">
    <header><p class="explore__eyebrow">Find your people</p><h1 id="explore-title">Explore</h1><p>Search members and ideas across Gatherline.</p></header>
    <form class="explore__search" @submit.prevent="search"><AppInput v-model="query" label="Search" placeholder="Search people or posts" /><AppButton type="submit">Search</AppButton></form>
    <SearchTabs :active="activeTab" @change="selectTab" />
    <div v-if="loading" class="explore__results"><AppSkeleton v-for="item in 3" :key="item" height="80px" /></div>
    <ErrorState v-else-if="error" :message="error"><AppButton variant="ghost" @click="search">Try again</AppButton></ErrorState>
    <div v-else-if="unavailable" class="explore__notice" role="status">Search is unavailable in connected mode until a verified search endpoint is added.</div>
    <EmptyState v-else-if="submittedQuery && ((activeTab === 'people' && people.length === 0) || (activeTab === 'posts' && posts.length === 0))" title="No results" message="Try a different search term." />
    <div v-else-if="submittedQuery" class="explore__results">
      <template v-if="activeTab === 'people'">
        <MemberCard v-for="member in people" :key="member.id" :user="member" @follow="follow(member)" />
      </template>
      <PostCard v-for="post in posts" v-else :key="post.id" :post="post" />
    </div>
    <div v-else class="explore__before-search"><h2>Popular right now</h2><PostCard v-for="post in popularPosts" :key="post.id" :post="post" /><EmptyState v-if="popularPosts.length === 0" title="Start exploring" message="Search for a member or topic to get started." /></div>
  </section>
</template>

<style scoped>
.explore { display: grid; gap: 1.25rem; max-width: 46rem; margin: 0 auto; }
.explore header h1 { margin: 0; font-size: clamp(2rem, 5vw, 2.75rem); }
.explore header p:last-child { margin: 0.5rem 0 0; color: var(--color-muted); }
.explore__eyebrow { margin: 0 0 0.35rem; color: var(--color-primary); font-size: 0.8125rem; font-weight: 800; letter-spacing: 0.08em; text-transform: uppercase; }
.explore__search { display: grid; gap: 0.75rem; grid-template-columns: minmax(0, 1fr) auto; align-items: end; }
.explore__results, .explore__before-search { display: grid; gap: 0.75rem; }
.explore__before-search h2 { margin: 0; font-size: 1.2rem; }
.explore__notice { border: 1px solid var(--color-decorative-border); border-radius: var(--radius-control); padding: 1rem; color: var(--color-muted); background: var(--color-raised-surface); }
</style>
