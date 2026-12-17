import type { AppMode, Comment, Page, Post, ProfileSummary, User } from './domain'

export interface RegistrationInput {
  name: string
  email: string
  username: string
  password: string
}

export interface BasicCredentials {
  username: string
  password: string
}

export interface HttpRequestOptions {
  method?: 'GET' | 'POST' | 'PATCH' | 'DELETE'
  body?: unknown
  credentials?: BasicCredentials
}

export class ApiError extends Error {
  readonly status: number
  readonly payload: unknown

  constructor(status: number, message: string, payload?: unknown) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.payload = payload
  }
}

export interface SocialApi {
  readonly mode: AppMode
  setCredentials(credentials: BasicCredentials | null): void
  authenticate(credentials: BasicCredentials): Promise<User>
  register(input: RegistrationInput): Promise<User>
  getUser(id: number): Promise<User>
  getPost(id: number): Promise<Post>
  getDiscoverPosts(page: number, size: number): Promise<Page<Post>>
  getSuggestedMembers(): Promise<User[]>
  searchPeople(query: string, page: number, size: number): Promise<Page<User>>
  searchPosts(query: string, page: number, size: number): Promise<Page<Post>>
  getUserPosts(userId: number, page: number, size: number): Promise<Page<Post>>
  createPost(text: string): Promise<Post>
  updatePost(id: number, text: string): Promise<Post>
  deletePost(id: number): Promise<void>
  follow(userId: number): Promise<void>
  unfollow(userId: number): Promise<void>
  like(postId: number): Promise<void>
  unlike(postId: number): Promise<void>
  getLikeCount(postId: number): Promise<number>
  createComment(postId: number, text: string): Promise<Comment>
  listComments(postId: number): Promise<Comment[]>
  updateComment(id: number, text: string): Promise<Comment>
  deleteComment(id: number): Promise<void>
  getFeed(page: number, size: number): Promise<Page<Post>>
  getSummary(userId: number): Promise<ProfileSummary>
  getPopularPosts(): Promise<Post[]>
}
