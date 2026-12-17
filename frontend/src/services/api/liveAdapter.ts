import { ApiError, type BasicCredentials, type RegistrationInput, type SocialApi } from '@/types/api'
import type { Comment, Page, Post, ProfileSummary, User } from '@/types/domain'

import { HttpClient, type FetchLike } from './httpClient'

interface LiveAdapterOptions {
  baseUrl: string
  fetchImpl?: FetchLike
}

export function createLiveAdapter(options: LiveAdapterOptions): SocialApi {
  const client = new HttpClient(options)

  return {
    mode: 'connected',
    setCredentials(credentials: BasicCredentials | null) {
      client.setCredentials(credentials)
    },
    async authenticate(credentials: BasicCredentials) {
      client.setCredentials(credentials)
      throw new ApiError(501, 'Connected browser authentication requires a backend session endpoint.')
    },
    register(input: RegistrationInput) {
      return client.request<User>('/users', { method: 'POST', body: input })
    },
    getUser(id: number) {
      return client.request<User>(`/users/${id}`)
    },
    async getPost() {
      throw new ApiError(501, 'Connected post detail requires a verified GET /posts/{id} endpoint.')
    },
    async getDiscoverPosts() {
      throw new ApiError(501, 'Connected discovery requires a verified public post-list endpoint.')
    },
    async getSuggestedMembers() {
      throw new ApiError(501, 'Connected suggestions require a verified member-discovery endpoint.')
    },
    async searchPeople() {
      throw new ApiError(501, 'Connected people search requires a verified member-search endpoint.')
    },
    async searchPosts() {
      throw new ApiError(501, 'Connected post search requires a verified public post-search endpoint.')
    },
    async getUserPosts() {
      throw new ApiError(501, 'Connected profile history requires a verified member-posts endpoint.')
    },
    createPost(text: string) {
      return client.request<Post>('/posts', { method: 'POST', body: { text } })
    },
    updatePost(id: number, text: string) {
      return client.request<Post>(`/posts/${id}`, { method: 'PATCH', body: { text } })
    },
    async deletePost(id: number) {
      await client.request<void>(`/posts/${id}`, { method: 'DELETE' })
    },
    async follow(userId: number) {
      await client.request<void>(`/users/${userId}/follow`, { method: 'POST' })
    },
    async unfollow(userId: number) {
      await client.request<void>(`/users/${userId}/follow`, { method: 'DELETE' })
    },
    async like(postId: number) {
      await client.request<void>(`/posts/${postId}/likes`, { method: 'POST' })
    },
    async unlike(postId: number) {
      await client.request<void>(`/posts/${postId}/likes`, { method: 'DELETE' })
    },
    async getLikeCount(postId: number) {
      const response = await client.request<{ totalLikes: number }>(`/posts/${postId}/likes`)
      return response.totalLikes
    },
    createComment(postId: number, text: string) {
      return client.request<Comment>(`/posts/${postId}/comments`, { method: 'POST', body: { text } })
    },
    listComments(postId: number) {
      return client.request<Comment[]>(`/posts/${postId}/comments`)
    },
    updateComment(id: number, text: string) {
      return client.request<Comment>(`/comments/${id}`, { method: 'PATCH', body: { text } })
    },
    async deleteComment(id: number) {
      await client.request<void>(`/comments/${id}`, { method: 'DELETE' })
    },
    getFeed(page: number, size: number) {
      return client.request<Page<Post>>(`/feed?page=${page}&size=${size}`)
    },
    getSummary(userId: number) {
      return client.request<ProfileSummary>(`/users/${userId}/summary`)
    },
    getPopularPosts() {
      return client.request<Post[]>('/posts/popular')
    },
  }
}
