// @vitest-environment happy-dom

import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'

import PostCard from '../PostCard.vue'
import type { Post } from '@/types/domain'

const ownedPost: Post = {
  id: 7,
  authorId: 3,
  author: { id: 3, name: 'Mina Rahman', username: 'mina', avatarColor: '#A5A8FF' },
  text: 'A long-form idea worth discussing.',
  createdAt: '2026-12-17T08:00:00Z',
  likeCount: 4,
  commentCount: 2,
  likedByMe: false,
  isMine: true,
}

describe('PostCard', () => {
  it('renders server content, engagement counts, and owner actions', () => {
    const wrapper = mount(PostCard, { props: { post: ownedPost } })

    expect(wrapper.text()).toContain('Mina Rahman')
    expect(wrapper.text()).toContain('@mina')
    expect(wrapper.text()).toContain('A long-form idea worth discussing.')
    expect(wrapper.text()).toContain('4')
    expect(wrapper.text()).toContain('2')
    expect(wrapper.find('[aria-label="Like post"]').exists()).toBe(true)
    expect(wrapper.find('[aria-label="Edit post"]').exists()).toBe(true)
    expect(wrapper.find('[aria-label="Delete post"]').exists()).toBe(true)
  })

  it('does not invent viewer actions or author details when optional fields are absent', () => {
    const wrapper = mount(PostCard, {
      props: {
        post: { id: 8, authorId: 99, text: 'Server text only', createdAt: '2026-12-17T08:00:00Z' },
      },
    })

    expect(wrapper.text()).toContain('Member')
    expect(wrapper.text()).toContain('Server text only')
    expect(wrapper.find('[aria-label="Edit post"]').exists()).toBe(false)
    expect(wrapper.find('[aria-label="Delete post"]').exists()).toBe(false)
  })
})
