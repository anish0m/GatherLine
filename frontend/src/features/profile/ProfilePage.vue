<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import AppButton from '@/components/ui/AppButton.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import ConnectionsModal from './ConnectionsModal.vue'
import ProfileHeader from './components/ProfileHeader.vue'
import ProfilePosts from './components/ProfilePosts.vue'
import PostComposerModal from '@/features/posts/PostComposerModal.vue'
import { useSocialApi } from '@/services/apiContext'
import { ApiError } from '@/types/api'
import { useSessionStore } from '@/stores/sessionStore'
import type { Page, Post, ProfileSummary, User } from '@/types/domain'

const api = useSocialApi()
const session = useSessionStore()
const route = useRoute()
const user = ref<User | null>(null)
const summary = ref<ProfileSummary>({ totalPosts: 0, totalFollowers: 0, totalFollowing: 0, totalLikesReceived: 0 })
const posts = ref<Post[]>([])
const loading = ref(true)
const error = ref('')
const followLoading = ref(false)
const connectionsOpen = ref(false)
const connectionsError = ref('')
const composerOpen = ref(false)
const editingPost = ref<Post | null>(null)
const composerError = ref('')
const composerSubmitting = ref(false)

const isOwn = computed(() => user.value?.id === session.currentUser?.id)

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  const userId = Number(route.params.id)
  try {
    const [loadedUser, loadedSummary, loadedPosts] = await Promise.all([api.getUser(userId), api.getSummary(userId), api.getUserPosts(userId, 0, 20)])
    user.value = loadedUser
    summary.value = loadedSummary
    posts.value = loadedPosts.content
  } catch (loadError) {
    error.value = loadError instanceof ApiError && loadError.status === 501 ? loadError.message : 'We could not load this profile.'
  } finally { loading.value = false }
}

async function toggleFollow(): Promise<void> {
  if (!user.value || isOwn.value) return
  followLoading.value = true
  try {
    if (user.value.followedByMe) { await api.unfollow(user.value.id); user.value.followedByMe = false; summary.value.totalFollowers = Math.max(0, summary.value.totalFollowers - 1) }
    else { await api.follow(user.value.id); user.value.followedByMe = true; summary.value.totalFollowers += 1 }
  } catch { error.value = 'We could not update this connection.' } finally { followLoading.value = false }
}

function openConnections(kind: 'followers' | 'following'): void {
  connectionsOpen.value = true
  connectionsError.value = 'Connection lists are unavailable until a verified followers/following endpoint is added.'
  void kind
}

function openEdit(post: Post): void { editingPost.value = post; composerError.value = ''; composerOpen.value = true }

async function savePost(text: string): Promise<void> {
  if (!editingPost.value) return
  composerSubmitting.value = true
  composerError.value = ''
  try { const updated = await api.updatePost(editingPost.value.id, text); posts.value = posts.value.map((post) => post.id === updated.id ? { ...post, ...updated } : post); composerOpen.value = false }
  catch { composerError.value = 'We could not save your post. Your draft is still here.' }
  finally { composerSubmitting.value = false }
}

async function toggleLike(post: Post): Promise<void> {
  try { if (post.likedByMe) await api.unlike(post.id); else await api.like(post.id); post.likedByMe = !post.likedByMe; post.likeCount = await api.getLikeCount(post.id) } catch { error.value = 'We could not update that like.' }
}

async function deletePost(post: Post): Promise<void> {
  if (!window.confirm('Delete this post?')) return
  try { await api.deletePost(post.id); posts.value = posts.value.filter((item) => item.id !== post.id); summary.value.totalPosts = Math.max(0, summary.value.totalPosts - 1) } catch { error.value = 'We could not delete that post.' }
}

onMounted(load)
</script>

<template>
  <section class="profile-page" aria-labelledby="profile-page-title">
    <div v-if="loading" class="profile-page__loading"><AppSkeleton height="170px" /><AppSkeleton height="220px" /></div>
    <ErrorState v-else-if="error" :message="error"><AppButton variant="ghost" @click="load">Try again</AppButton></ErrorState>
    <template v-else-if="user">
      <ProfileHeader :id="'profile-page-title'" :user="user" :summary="summary" :is-own="isOwn" :following="user.followedByMe" :follow-loading="followLoading" @follow="toggleFollow" @connections="openConnections" />
      <ProfilePosts :posts="posts" @like="toggleLike" @edit="openEdit" @delete="deletePost" />
      <ConnectionsModal :open="connectionsOpen" title="Connections" :error="connectionsError" @close="connectionsOpen = false" />
      <PostComposerModal :open="composerOpen" :editing="true" :initial-text="editingPost?.text" :submitting="composerSubmitting" :error="composerError" @close="composerOpen = false" @submit="savePost" />
    </template>
  </section>
</template>

<style scoped>
.profile-page { display: grid; gap: 1.25rem; max-width: 48rem; margin: 0 auto; }
.profile-page__loading { display: grid; gap: 1rem; }
</style>
