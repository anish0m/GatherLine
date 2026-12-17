// @vitest-environment happy-dom

import { describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { flushPromises, mount } from '@vue/test-utils'

import { createDemoAdapter } from '@/services/demo/demoAdapter'
import { SOCIAL_API_KEY } from '@/services/apiContext'
import { createAppRouter } from '@/router'
import { useSessionStore } from '@/stores/sessionStore'
import LoginPage from '../LoginPage.vue'
import RegisterPage from '../RegisterPage.vue'

describe('authentication pages', () => {
  it('shows generic validation feedback on an empty login submission', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    const wrapper = mount(LoginPage, {
      global: {
        plugins: [pinia, createAppRouter()],
        provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() },
        stubs: { RouterLink: true },
      },
    })

    await wrapper.get('form').trigger('submit')

    expect(wrapper.text()).toContain('Enter your username or email.')
    expect(wrapper.text()).toContain('Enter your password.')
  })

  it('renders registration fields and demo mode guidance', () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    const wrapper = mount(RegisterPage, {
      global: {
        plugins: [pinia, createAppRouter()],
        provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() },
        stubs: { RouterLink: true },
      },
    })

    expect(wrapper.get('h1').text()).toBe('Create your account')
    expect(wrapper.text()).toContain('Demo mode')
    expect(wrapper.get('input#name').attributes('required')).toBeDefined()
    expect(wrapper.get('input#email').attributes('required')).toBeDefined()
  })

  it('shows a duplicate registration conflict', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    const api = createDemoAdapter()
    await api.register({ name: 'Existing', username: 'existing', email: 'existing@example.com', password: 'password123' })
    const wrapper = mount(RegisterPage, {
      global: {
        plugins: [pinia, createAppRouter()],
        provide: { [SOCIAL_API_KEY as symbol]: api },
        stubs: { RouterLink: true },
      },
    })

    await wrapper.get('#name').setValue('Another member')
    await wrapper.get('#username').setValue('existing')
    await wrapper.get('#email').setValue('another@example.com')
    await wrapper.get('#password').setValue('password123')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(wrapper.text()).toContain('That email or username is already registered.')
  })

  it('registers a demo member and establishes the session', async () => {
    const pinia = createPinia()
    setActivePinia(pinia)
    const wrapper = mount(RegisterPage, {
      global: {
        plugins: [pinia, createAppRouter()],
        provide: { [SOCIAL_API_KEY as symbol]: createDemoAdapter() },
        stubs: { RouterLink: true },
      },
    })

    await wrapper.get('#name').setValue('New Member')
    await wrapper.get('#username').setValue('newmember')
    await wrapper.get('#email').setValue('newmember@example.com')
    await wrapper.get('#password').setValue('password123')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(useSessionStore().currentUser?.username).toBe('newmember')
  })
})
