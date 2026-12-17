// @vitest-environment happy-dom

import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { describe, expect, it } from 'vitest'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { useSessionStore } from '@/stores/sessionStore'
import HomePage from '../HomePage.vue'

describe('HomePage', () => {
  it('loads the following feed and keeps the discover tab separate', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const wrapper = mount(HomePage, {
      global: {
        plugins: [pinia],
        provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() },
        stubs: { RouterLink: true },
      },
    })

    await flushPromises()

    expect(wrapper.get('h1').text()).toBe('Home')
    expect(wrapper.text()).toContain('Welcome to Gatherline.')
    expect(wrapper.text()).toContain('Popular')
    expect(wrapper.text()).toContain('Suggested people')
  })

  it('shows an empty state when the following feed has no followed posts', async () => {
    const api = createDemoAdapter()
    await api.unfollow(2)
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const wrapper = mount(HomePage, {
      global: { plugins: [pinia], provide: { [SOCIAL_API_KEY as symbol]: api }, stubs: { RouterLink: true } },
    })

    await flushPromises()

    expect(wrapper.text()).toContain('Your following feed is empty')
  })
})
