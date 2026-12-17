import { describe, expect, it } from 'vitest'

import { createSocialApi } from '../serviceFactory'

describe('createSocialApi', () => {
  it('selects the explicit demo adapter and keeps demo mutations coherent', async () => {
    const api = createSocialApi({ mode: 'demo', baseUrl: 'http://127.0.0.1:8080' })

    expect(api.mode).toBe('demo')

    const post = await api.createPost('A post from the demo account')
    const popularPosts = await api.getPopularPosts()

    expect(popularPosts.some((item) => item.id === post.id)).toBe(true)
  })

  it('does not silently replace a failed connected adapter with demo data', async () => {
    const api = createSocialApi({
      mode: 'connected',
      baseUrl: 'http://127.0.0.1:8080',
      fetchImpl: async () => {
        throw new Error('backend unavailable')
      },
    })

    expect(api.mode).toBe('connected')
    await expect(api.getUser(1)).rejects.toThrow('backend unavailable')
  })
})
