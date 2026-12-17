import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

import { useThemeStore } from '../themeStore'

describe('themeStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    const storage = new Map<string, string>()
    Object.defineProperty(globalThis, 'localStorage', {
      configurable: true,
      value: {
        getItem: (key: string) => storage.get(key) ?? null,
        setItem: (key: string, value: string) => storage.set(key, value),
        clear: () => storage.clear(),
      },
    })
    const root = { dataset: {} as Record<string, string>, style: { colorScheme: '' } }
    Object.defineProperty(globalThis, 'document', {
      configurable: true,
      value: {
        documentElement: root,
        querySelector: () => ({ setAttribute: () => undefined }),
      },
    })
    Object.defineProperty(globalThis, 'window', {
      configurable: true,
      value: { matchMedia: () => ({ matches: false, addEventListener: () => undefined }) },
    })
  })

  it('persists an explicit dark preference and applies the dark document theme', () => {
    const store = useThemeStore()

    store.initialize()
    store.setPreference('dark')

    expect(store.preference).toBe('dark')
    expect(store.resolvedTheme).toBe('dark')
    expect(localStorage.getItem('gatherline-theme')).toBe('dark')
    expect(document.documentElement.dataset.theme).toBe('dark')
    expect(document.documentElement.style.colorScheme).toBe('dark')
  })

  it('resolves system preference without replacing the system setting', () => {
    const store = useThemeStore()

    store.initialize()
    store.setPreference('system')

    expect(store.preference).toBe('system')
    expect(localStorage.getItem('gatherline-theme')).toBe('system')
    expect(['light', 'dark']).toContain(store.resolvedTheme)
  })
})
