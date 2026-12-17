// @vitest-environment happy-dom

import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { describe, expect, it } from 'vitest'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { createAppRouter } from '@/router'
import { useSessionStore } from '@/stores/sessionStore'
import SettingsPage from '../SettingsPage.vue'

describe('SettingsPage', () => {
  it('shows owner-only account details and appearance controls', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo', email: 'demo@gatherline.test' })
    const wrapper = mount(SettingsPage, {
      global: { plugins: [pinia, createAppRouter()], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: true } },
    })

    await flushPromises()

    expect(wrapper.text()).toContain('demo@gatherline.test')
    expect(wrapper.text()).toContain('Appearance')
    expect(wrapper.find('select[aria-label="Choose color theme"]').exists()).toBe(true)
    expect(wrapper.text()).toContain('Password changes are unavailable')
  })

  it('changes the theme and signs out without persisting credentials', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo', email: 'demo@gatherline.test' })
    const router = createAppRouter()
    await router.push('/settings')
    const wrapper = mount(SettingsPage, {
      global: { plugins: [pinia, router], provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() }, stubs: { RouterLink: true } },
    })

    await flushPromises()
    await wrapper.get('select[aria-label="Choose color theme"]').setValue('dark')
    await wrapper.get('[aria-label="Sign out"]').trigger('click')
    await flushPromises()

    expect(localStorage.getItem('gatherline-theme')).toBe('dark')
    expect(localStorage.getItem('gatherline-credentials')).toBeNull()
    expect(useSessionStore().isAuthenticated).toBe(false)
    expect(router.currentRoute.value.name).toBe('login')
  })
})
