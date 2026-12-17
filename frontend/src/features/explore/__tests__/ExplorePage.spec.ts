// @vitest-environment happy-dom

import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { describe, expect, it } from 'vitest'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { useSessionStore } from '@/stores/sessionStore'
import ExplorePage from '../ExplorePage.vue'

describe('ExplorePage', () => {
  it('searches people and renders matching member results', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const wrapper = mount(ExplorePage, {
      global: { plugins: [pinia], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: { template: '<a><slot /></a>' } } },
    })

    await wrapper.get('input').setValue('sana')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(wrapper.text()).toContain('Sana Chowdhury')
    expect(wrapper.text()).toContain('@sana')
  })

  it('reports unavailable connected search instead of filtering loaded content', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })
    const wrapper = mount(ExplorePage, {
      global: { plugins: [pinia], provide: { [SOCIAL_API_KEY as symbol]: { mode: 'connected', searchPeople: async () => { throw new Error('unsupported') } } as never }, stubs: { RouterLink: true } },
    })

    await wrapper.get('input').setValue('sana')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(wrapper.text()).toContain('Search is unavailable in connected mode')
  })
})
