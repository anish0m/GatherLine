// @vitest-environment happy-dom

import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { useSessionStore } from '@/stores/sessionStore'
import PostDetailPage from '../PostDetailPage.vue'

describe('PostDetailPage', () => {
  it('loads a post, its comments, and authoritative like state', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/posts/:id', component: PostDetailPage }] })
    await router.push('/posts/1')
    await router.isReady()
    const wrapper = mount(PostDetailPage, {
      global: { plugins: [pinia, router], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: true } },
    })

    await flushPromises()

    expect(wrapper.text()).toContain('Welcome to Gatherline.')
    expect(wrapper.text()).toContain('Glad to be here.')
    expect(wrapper.find('[aria-label="Unlike post"]').exists()).toBe(true)
  })

  it('shows a not-found state for a deleted or unavailable post', async () => {
    const api = createDemoAdapter()
    api.setCredentials({ username: 'alex', password: 'alex1234' })
    await api.deletePost(1)
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/posts/:id', component: PostDetailPage }] })
    await router.push('/posts/1')
    await router.isReady()
    const wrapper = mount(PostDetailPage, {
      global: { plugins: [pinia, router], provide: { [SOCIAL_API_KEY as symbol]: api }, stubs: { RouterLink: true } },
    })

    await flushPromises()

    expect(wrapper.text()).toContain('Post unavailable')
  })
})
