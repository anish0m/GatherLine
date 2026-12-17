import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

import { useSessionStore } from '@/stores/sessionStore'
import { createAppRouter } from '../index'

describe('application router', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('redirects protected routes to login and preserves the intended path', async () => {
    const router = createAppRouter()

    await router.push('/home')

    expect(router.currentRoute.value.name).toBe('login')
    expect(router.currentRoute.value.query.redirect).toBe('/home')
  })

  it('allows authenticated navigation to protected routes', async () => {
    const router = createAppRouter()
    useSessionStore().setAuthenticatedUser({ id: 1, name: 'Demo Member', username: 'demo' })

    await router.push('/home')

    expect(router.currentRoute.value.name).toBe('home')
  })

  it('resolves unknown client paths to the not-found route', async () => {
    const router = createAppRouter()

    await router.push('/does-not-exist')

    expect(router.currentRoute.value.name).toBe('not-found')
  })
})
