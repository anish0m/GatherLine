<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import AppButton from '@/components/ui/AppButton.vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import ErrorState from '@/components/ui/ErrorState.vue'
import AppSkeleton from '@/components/ui/AppSkeleton.vue'
import PostCard from '@/components/social/PostCard.vue'
import { useSocialApi } from '@/services/apiContext'
import { ApiError } from '@/types/api'
import type { Comment, Post } from '@/types/domain'
import CommentComposer from './components/CommentComposer.vue'
import CommentList from './components/CommentList.vue'

const api = useSocialApi()
const route = useRoute()
const router = useRouter()
const post = ref<Post | null>(null)
const comments = ref<Comment[]>([])
const loading = ref(true)
const loadingComments = ref(false)
const error = ref('')
const commentError = ref('')
const commentSubmitting = ref(false)
const notFound = ref(false)

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  notFound.value = false
  const postId = Number(route.params.id)
  try {
    post.value = await api.getPost(postId)
    await loadComments(postId)
  } catch (loadError) {
    if (loadError instanceof ApiError && loadError.status === 404) notFound.value = true
    else error.value = loadError instanceof ApiError && loadError.status === 501 ? loadError.message : 'We could not load this post.'
  } finally {
    loading.value = false
  }
}

async function loadComments(postId: number): Promise<void> {
  loadingComments.value = true
  commentError.value = ''
  try { comments.value = await api.listComments(postId) } catch { commentError.value = 'Comments are unavailable right now.' } finally { loadingComments.value = false }
}

async function toggleLike(): Promise<void> {
  if (!post.value) return
  try {
    if (post.value.likedByMe) await api.unlike(post.value.id)
    else await api.like(post.value.id)
    post.value.likedByMe = !post.value.likedByMe
    post.value.likeCount = await api.getLikeCount(post.value.id)
  } catch { error.value = 'We could not update that like. Please try again.' }
}

async function addComment(text: string): Promise<void> {
  if (!post.value) return
  commentSubmitting.value = true
  commentError.value = ''
  try {
    const comment = await api.createComment(post.value.id, text)
    comments.value = [...comments.value, comment]
    post.value.commentCount = comments.value.length
  } catch { commentError.value = 'We could not add your comment. Your draft is still here.' } finally { commentSubmitting.value = false }
}

async function editComment(comment: Comment): Promise<void> {
  const text = window.prompt('Edit comment', comment.text)
  if (!text || text === comment.text) return
  try { await api.updateComment(comment.id, text); comment.text = text } catch { commentError.value = 'We could not update that comment.' }
}

async function deleteComment(comment: Comment): Promise<void> {
  if (!window.confirm('Delete this comment?')) return
  try {
    await api.deleteComment(comment.id)
    comments.value = comments.value.filter((item) => item.id !== comment.id)
    if (post.value) post.value.commentCount = comments.value.length
  } catch { commentError.value = 'We could not delete that comment.' }
}

function copyLink(): void {
  void navigator.clipboard?.writeText(window.location.href)
}

onMounted(load)
</script>

<template>
  <section class="post-detail" aria-labelledby="post-detail-title">
    <div v-if="loading" class="post-detail__loading"><AppSkeleton height="220px" /></div>
    <ErrorState v-else-if="notFound" title="Post unavailable" message="This post may have been deleted or is no longer available."><AppButton variant="ghost" @click="router.push('/home')">Back to Home</AppButton></ErrorState>
    <ErrorState v-else-if="error" :message="error"><AppButton variant="ghost" @click="load">Try again</AppButton></ErrorState>
    <template v-else-if="post">
      <header class="post-detail__header"><AppButton variant="ghost" @click="router.back()">Back</AppButton><h1 id="post-detail-title">Post detail</h1></header>
      <PostCard :post="post" @like="toggleLike" @comment="undefined" @copy-link="copyLink" />
      <section class="post-detail__comments" aria-labelledby="comments-title">
        <h2 id="comments-title">Comments</h2>
        <CommentComposer :submitting="commentSubmitting" :error="commentError" @submit="addComment" />
        <AppSkeleton v-if="loadingComments" height="120px" />
        <CommentList v-else :comments="comments" @edit="editComment" @delete="deleteComment" />
      </section>
    </template>
  </section>
</template>

<style scoped>
.post-detail { display: grid; gap: 1rem; max-width: 44rem; margin: 0 auto; }
.post-detail__header { display: flex; align-items: center; gap: 1rem; }
.post-detail__header h1 { margin: 0; font-size: 1.5rem; }
.post-detail__comments { display: grid; gap: 1rem; border-top: 1px solid var(--color-decorative-border); padding-top: 1.25rem; }
.post-detail__comments h2 { margin: 0; font-size: 1.25rem; }
</style>
