import { ApiError, type BasicCredentials, type RegistrationInput, type SocialApi } from '@/types/api'
import type { Comment, Page, Post, ProfileSummary, User } from '@/types/domain'

const now = '2026-12-17T00:00:00Z'

export function createDemoAdapter(): SocialApi {
  let nextUserId = 4
  let nextPostId = 3
  let nextCommentId = 2
  let currentUserId = 1

  const users: User[] = [
    { id: 1, name: 'Demo Member', username: 'demo', email: 'demo@gatherline.test', avatarColor: '#A5A8FF' },
    { id: 2, name: 'Alex Rivera', username: 'alex', email: 'alex@gatherline.test', avatarColor: '#B6B3FF' },
    { id: 3, name: 'Sana Chowdhury', username: 'sana', email: 'sana@gatherline.test', avatarColor: '#CAC7FF' },
  ]
  const posts: Post[] = [
    { id: 1, authorId: 2, author: users[1], text: 'Welcome to Gatherline.', createdAt: now, likeCount: 2, commentCount: 1 },
    { id: 2, authorId: 1, author: users[0], text: 'Share an idea with the community.', createdAt: now, likeCount: 1, commentCount: 0, isMine: true },
  ]
  const comments: Comment[] = [
    { id: 1, postId: 1, authorId: 1, author: users[0], text: 'Glad to be here.', createdAt: now, isMine: true },
  ]
  const follows = new Set(['1:2'])
  const likes = new Set(['1:1', '2:1', '1:2'])
  let credentials: BasicCredentials | null = null
  const passwords = new Map<string, string>([['demo', 'demo1234'], ['alex', 'alex1234']])

  const findUser = (id: number): User => {
    const user = users.find((item) => item.id === id)
    if (!user) throw new ApiError(404, 'User not found')
    return user
  }

  const findPost = (id: number): Post => {
    const post = posts.find((item) => item.id === id)
    if (!post) throw new ApiError(404, 'Post not found')
    return post
  }

  const findComment = (id: number): Comment => {
    const comment = comments.find((item) => item.id === id)
    if (!comment) throw new ApiError(404, 'Comment not found')
    return comment
  }

  const assertOwner = (ownerId: number, message: string) => {
    if (ownerId !== currentUserId) throw new ApiError(403, message)
  }

  const currentUser = () => findUser(currentUserId)

  const decoratePost = (post: Post): Post => ({
    ...post,
    author: findUser(post.authorId),
    likeCount: [...likes].filter((key) => key.endsWith(`:${post.id}`)).length,
    commentCount: comments.filter((comment) => comment.postId === post.id).length,
    likedByMe: likes.has(`${currentUserId}:${post.id}`),
    isMine: post.authorId === currentUserId,
  })

  const page = <T>(content: T[], pageNumber: number, size: number, totalElements = content.length): Page<T> => ({
    content,
    page: pageNumber,
    size,
    totalElements,
    totalPages: totalElements === 0 ? 0 : Math.ceil(totalElements / size),
  })

  return {
    mode: 'demo',
    setCredentials(value: BasicCredentials | null) {
      credentials = value
      if (value) {
        const matchingUser = users.find((user) => user.username === value.username)
        if (matchingUser) currentUserId = matchingUser.id
      }
    },
    async authenticate(value: BasicCredentials) {
      const user = users.find((item) => item.username === value.username || item.email === value.username)
      if (!user || passwords.get(user.username) !== value.password) throw new ApiError(401, 'Invalid credentials')
      currentUserId = user.id
      credentials = value
      return user
    },
    async register(input: RegistrationInput) {
      if (users.some((user) => user.email === input.email || user.username === input.username)) {
        throw new ApiError(409, 'Email or username is already registered')
      }
      const user: User = { id: nextUserId++, name: input.name, email: input.email, username: input.username }
      users.push(user)
      currentUserId = user.id
      credentials = { username: input.username, password: input.password }
      passwords.set(user.username, input.password)
      return user
    },
    async getUser(id: number) {
      const user = findUser(id)
      return { ...user, email: user.id === currentUserId ? user.email : undefined, followedByMe: user.id !== currentUserId && follows.has(`${currentUserId}:${user.id}`) }
    },
    async getPost(id: number) {
      return decoratePost(findPost(id))
    },
    async createPost(text: string) {
      const author = currentUser()
      const post: Post = { id: nextPostId++, authorId: author.id, author, text, createdAt: new Date().toISOString(), likeCount: 0, commentCount: 0, isMine: true }
      posts.push(post)
      return post
    },
    async updatePost(id: number, text: string) {
      const post = findPost(id)
      assertOwner(post.authorId, 'Only the post owner can modify this post')
      post.text = text
      post.updatedAt = new Date().toISOString()
      return post
    },
    async deletePost(id: number) {
      const post = findPost(id)
      assertOwner(post.authorId, 'Only the post owner can modify this post')
      posts.splice(posts.indexOf(post), 1)
      for (const comment of [...comments]) if (comment.postId === id) comments.splice(comments.indexOf(comment), 1)
      for (const like of [...likes]) if (like.endsWith(`:${id}`)) likes.delete(like)
    },
    async follow(userId: number) {
      findUser(userId)
      if (userId === currentUserId) throw new ApiError(400, 'A user cannot follow themselves')
      const key = `${currentUserId}:${userId}`
      if (follows.has(key)) throw new ApiError(409, 'Follow relationship already exists')
      follows.add(key)
    },
    async unfollow(userId: number) {
      const key = `${currentUserId}:${userId}`
      if (!follows.delete(key)) throw new ApiError(404, 'Follow relationship not found')
    },
    async like(postId: number) {
      const post = findPost(postId)
      const key = `${currentUserId}:${postId}`
      if (likes.has(key)) throw new ApiError(409, 'Like already exists')
      likes.add(key)
      post.likeCount = (post.likeCount ?? 0) + 1
    },
    async unlike(postId: number) {
      const post = findPost(postId)
      const key = `${currentUserId}:${postId}`
      if (!likes.delete(key)) throw new ApiError(404, 'Like not found')
      post.likeCount = Math.max(0, (post.likeCount ?? 0) - 1)
    },
    async getLikeCount(postId: number) {
      findPost(postId)
      return [...likes].filter((key) => key.endsWith(`:${postId}`)).length
    },
    async createComment(postId: number, text: string) {
      findPost(postId)
      const comment: Comment = { id: nextCommentId++, postId, authorId: currentUserId, author: currentUser(), text, createdAt: new Date().toISOString(), isMine: true }
      comments.push(comment)
      return comment
    },
    async listComments(postId: number) {
      findPost(postId)
      return comments.filter((comment) => comment.postId === postId)
    },
    async updateComment(id: number, text: string) {
      const comment = findComment(id)
      assertOwner(comment.authorId, 'Only the comment owner can modify this comment')
      comment.text = text
      return comment
    },
    async deleteComment(id: number) {
      const comment = findComment(id)
      assertOwner(comment.authorId, 'Only the comment owner can modify this comment')
      comments.splice(comments.indexOf(comment), 1)
    },
    async getFeed(pageNumber: number, size: number) {
      const followedIds = [...follows].filter((key) => key.startsWith(`${currentUserId}:`)).map((key) => Number(key.split(':')[1]))
      const matching = posts.filter((post) => followedIds.includes(post.authorId)).sort(sortPosts).map(decoratePost)
      return page(matching.slice(pageNumber * size, (pageNumber + 1) * size), pageNumber, size, matching.length)
    },
    async getDiscoverPosts(pageNumber: number, size: number) {
      const matching = [...posts].sort(sortPosts).map(decoratePost)
      return page(matching.slice(pageNumber * size, (pageNumber + 1) * size), pageNumber, size, matching.length)
    },
    async getSuggestedMembers() {
      return users
        .filter((user) => user.id !== currentUserId && !follows.has(`${currentUserId}:${user.id}`))
        .map((user) => ({ ...user, followedByMe: false }))
    },
    async searchPeople(query: string, pageNumber: number, size: number) {
      const normalized = query.trim().toLowerCase()
      const matching = users
        .filter((user) => `${user.name} ${user.username}`.toLowerCase().includes(normalized))
        .map((user) => ({ ...user, email: user.id === currentUserId ? user.email : undefined, followedByMe: user.id !== currentUserId && follows.has(`${currentUserId}:${user.id}`) }))
      return page(matching.slice(pageNumber * size, (pageNumber + 1) * size), pageNumber, size, matching.length)
    },
    async searchPosts(query: string, pageNumber: number, size: number) {
      const normalized = query.trim().toLowerCase()
      const matching = posts.filter((post) => `${post.text} ${findUser(post.authorId).name} ${findUser(post.authorId).username}`.toLowerCase().includes(normalized)).sort(sortPosts).map(decoratePost)
      return page(matching.slice(pageNumber * size, (pageNumber + 1) * size), pageNumber, size, matching.length)
    },
    async getUserPosts(userId: number, pageNumber: number, size: number) {
      findUser(userId)
      const matching = posts.filter((post) => post.authorId === userId).sort(sortPosts).map(decoratePost)
      return page(matching.slice(pageNumber * size, (pageNumber + 1) * size), pageNumber, size, matching.length)
    },
    async getSummary(userId: number): Promise<ProfileSummary> {
      findUser(userId)
      return {
        totalPosts: posts.filter((post) => post.authorId === userId).length,
        totalFollowers: [...follows].filter((key) => key.endsWith(`:${userId}`)).length,
        totalFollowing: [...follows].filter((key) => key.startsWith(`${userId}:`)).length,
        totalLikesReceived: posts.filter((post) => post.authorId === userId).reduce((total, post) => total + [...likes].filter((key) => key.endsWith(`:${post.id}`)).length, 0),
      }
    },
    async getPopularPosts() {
      return [...posts].map(decoratePost).sort((left, right) => {
        const countDifference = (right.likeCount ?? 0) - (left.likeCount ?? 0)
        return countDifference || right.id - left.id
      }).slice(0, 5)
    },
  }
}

function sortPosts(left: Post, right: Post): number {
  return right.createdAt.localeCompare(left.createdAt) || right.id - left.id
}
