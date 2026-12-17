export type Theme = 'light' | 'dark' | 'system'

export type AppMode = 'demo' | 'connected'

export interface User {
  id: number
  name: string
  username: string
  email?: string
  bio?: string
  avatarColor?: string
  followedByMe?: boolean
}

export interface Post {
  id: number
  authorId: number
  author?: User
  text: string
  createdAt: string
  updatedAt?: string
  likeCount?: number
  commentCount?: number
  likedByMe?: boolean
  isMine?: boolean
}

export interface Comment {
  id: number
  postId: number
  authorId: number
  author?: User
  text: string
  createdAt?: string
  isMine?: boolean
}

export interface ProfileSummary {
  totalPosts: number
  totalFollowers: number
  totalFollowing: number
  totalLikesReceived: number
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}
