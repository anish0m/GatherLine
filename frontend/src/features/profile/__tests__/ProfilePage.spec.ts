// @vitest-environment happy-dom

import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { useSessionStore } from '@/stores/sessionStore'
import ProfilePage from '../ProfilePage.vue'

describe('ProfilePage', () => {
  it('renders public profile identity, summary totals, posts, and follow action', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/u/:id', component: ProfilePage }] })
    await router.push('/u/2')
    await router.isReady()
    const wrapper = mount(ProfilePage, {
      global: { plugins: [pinia, router], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: true } },
    })

    await flushPromises()

    expect(wrapper.text()).toContain('Alex Rivera')
    expect(wrapper.text()).toContain('Posts')
    expect(wrapper.text()).toContain('Followers')
    expect(wrapper.text()).toContain('Welcome to Gatherline.')
    expect(wrapper.find('[aria-label="Unfollow member"]').exists()).toBe(true)
  })

  it('does not expose another member email and reports unavailable connections', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/u/:id', component: ProfilePage }] })
    await router.push('/u/2')
    await router.isReady()
    const wrapper = mount(ProfilePage, {
      global: { plugins: [pinia, router], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: true } },
    })

    await flushPromises()
    await wrapper.get('[aria-label="View followers"]').trigger('click')

    expect(wrapper.text()).not.toContain('alex@gatherline.test')
    expect(document.body.textContent).toContain('Connection lists are unavailable')
  })
})
