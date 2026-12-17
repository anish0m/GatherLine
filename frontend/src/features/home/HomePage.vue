<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import AppButton from '@/components/ui/AppButton.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import PostCard from '@/components/social/PostCard.vue'
import PostComposerModal from '@/features/posts/PostComposerModal.vue'
import { useSocialApi } from '@/services/apiContext'
import { ApiError } from '@/types/api'
import type { Post, User } from '@/types/domain'
import FeedTabs from './components/FeedTabs.vue'
import PopularRail from './components/PopularRail.vue'
import SuggestedMembers from './components/SuggestedMembers.vue'

const api = useSocialApi()
const activeTab = ref<'following' | 'discover'>('following')
const posts = ref<Post[]>([])
const popularPosts = ref<Post[]>([])
const suggestedMembers = ref<User[]>([])
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')
const railError = ref('')
const suggestionError = ref('')
const page = ref(0)
const totalPages = ref(0)
const composerOpen = ref(false)
const editingPost = ref<Post | null>(null)
const composerError = ref('')
const composerSubmitting = ref(false)
const discoverUnavailable = ref(false)

const hasMore = computed(() => page.value + 1 < totalPages.value)

async function loadHome(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    await loadPosts(true)
  } catch {
    error.value = 'We could not load your feed. Please try again.'
  } finally {
    loading.value = false
  }

  try { popularPosts.value = await api.getPopularPosts() } catch { railError.value = 'Popular posts are unavailable right now.' }
  try { suggestedMembers.value = await api.getSuggestedMembers() } catch { suggestionError.value = 'Suggestions are unavailable in connected mode.' }
}

async function loadPosts(reset = false): Promise<void> {
  const nextPage = reset ? 0 : page.value + 1
  const result = activeTab.value === 'following'
    ? await api.getFeed(nextPage, 20)
    : await api.getDiscoverPosts(nextPage, 20)
  if (reset) posts.value = result.content
  else posts.value = [...posts.value, ...result.content.filter((post) => !posts.value.some((existing) => existing.id === post.id))]
  page.value = result.page
  totalPages.value = result.totalPages
  discoverUnavailable.value = false
}

async function selectTab(tab: 'following' | 'discover'): Promise<void> {
  if (tab === activeTab.value) return
  activeTab.value = tab
  discoverUnavailable.value = false
  try {
    await loadPosts(true)
  } catch (tabError) {
    if (tabError instanceof ApiError && tabError.status === 501) discoverUnavailable.value = true
    else error.value = 'We could not load this feed. Please try again.'
  }
}

async function loadMore(): Promise<void> {
  if (!hasMore.value || loadingMore.value) return
  loadingMore.value = true
  try { await loadPosts() } finally { loadingMore.value = false }
}

async function toggleLike(post: Post): Promise<void> {
  try {
    if (post.likedByMe) await api.unlike(post.id)
    else await api.like(post.id)
    const likeCount = await api.getLikeCount(post.id)
    post.likedByMe = !post.likedByMe
    post.likeCount = likeCount
  } catch {
    error.value = 'We could not update that like. Please try again.'
  }
}

function openCreate(): void { editingPost.value = null; composerError.value = ''; composerOpen.value = true }
function openEdit(post: Post): void { editingPost.value = post; composerError.value = ''; composerOpen.value = true }

async function savePost(text: string): Promise<void> {
  composerSubmitting.value = true
  composerError.value = ''
  try {
    if (editingPost.value) await api.updatePost(editingPost.value.id, text)
    else await api.createPost(text)
    composerOpen.value = false
    await loadPosts(true)
  } catch { composerError.value = 'We could not save your post. Your draft is still here.' } finally { composerSubmitting.value = false }
}

async function deletePost(post: Post): Promise<void> {
  if (!window.confirm('Delete this post?')) return
  try { await api.deletePost(post.id); posts.value = posts.value.filter((item) => item.id !== post.id) } catch { error.value = 'We could not delete that post.' }
}

async function followMember(member: User): Promise<void> {
  try { await api.follow(member.id); suggestedMembers.value = suggestedMembers.value.filter((item) => item.id !== member.id) } catch { suggestionError.value = 'We could not follow that member.' }
}

onMounted(loadHome)
</script>

<template>
  <section class="home" aria-labelledby="home-title">
    <header class="home__header"><div><p class="home__eyebrow">Your community</p><h1 id="home-title">Home</h1></div><AppButton @click="openCreate">Create post</AppButton></header>
    <FeedTabs :active="activeTab" @change="selectTab" />
    <div class="home__layout">
      <div class="home__feed">
        <div v-if="activeTab === 'discover' && discoverUnavailable" class="home__notice" role="status">Discover is not available in connected mode yet.</div>
        <div v-if="loading" class="home__list"><AppSkeleton v-for="item in 3" :key="item" height="170px" /></div>
        <ErrorState v-else-if="error" :message="error"><AppButton variant="ghost" @click="loadHome">Try again</AppButton></ErrorState>
        <EmptyState v-else-if="!discoverUnavailable && posts.length === 0" title="Your following feed is empty" message="Follow people in Explore to see their newest posts here."><RouterLink to="/explore">Explore members</RouterLink></EmptyState>
        <div v-else class="home__list">
          <PostCard v-for="post in posts" :key="post.id" :post="post" @like="toggleLike(post)" @comment="undefined" @edit="openEdit(post)" @delete="deletePost(post)" />
          <AppButton v-if="hasMore" variant="ghost" :loading="loadingMore" @click="loadMore">Load more</AppButton>
          <p v-else-if="posts.length" class="home__end">You are caught up.</p>
        </div>
      </div>
      <div class="home__rail"><PopularRail :posts="popularPosts" :loading="loading" :error="railError" /><SuggestedMembers :members="suggestedMembers" :loading="loading" :error="suggestionError" @follow="followMember" /></div>
    </div>
    <PostComposerModal :open="composerOpen" :editing="Boolean(editingPost)" :initial-text="editingPost?.text" :submitting="composerSubmitting" :error="composerError" @close="composerOpen = false" @submit="savePost" />
  </section>
</template>

<style scoped>
.home { display: grid; gap: 1.5rem; }
.home__header { display: flex; align-items: end; justify-content: space-between; gap: 1rem; }
.home__eyebrow { margin: 0 0 0.35rem; color: var(--color-primary); font-size: 0.8125rem; font-weight: 800; letter-spacing: 0.08em; text-transform: uppercase; }
.home h1 { margin: 0; font-size: clamp(2.25rem, 5vw, 3.25rem); letter-spacing: -0.06em; }
.home__layout { display: grid; gap: 1.5rem; }
.home__feed, .home__rail, .home__list { display: grid; gap: 0.9rem; align-content: start; }
.home__notice { border: 1px solid var(--color-decorative-border); border-radius: var(--radius-control); padding: 0.8rem; color: var(--color-muted); background: var(--color-raised-surface); }
.home__end { margin: 0; color: var(--color-muted); text-align: center; font-size: 0.875rem; }
.home__rail { display: none; }
@media (min-width: 768px) { .home__rail { display: grid; } .home__layout { grid-template-columns: minmax(0, 1fr) minmax(16rem, 20rem); } }
@media (min-width: 1024px) { .home__layout { grid-template-columns: minmax(0, 42rem) minmax(17rem, 22rem); } }
</style>
