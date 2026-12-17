import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import type { Theme } from '@/types/domain'

const STORAGE_KEY = 'gatherline-theme'

export function resolveTheme(preference: Theme, systemIsDark: boolean): Exclude<Theme, 'system'> {
  return preference === 'system' ? (systemIsDark ? 'dark' : 'light') : preference
}

export const useThemeStore = defineStore('theme', () => {
  const preference = ref<Theme>('system')
  const systemIsDark = ref(false)
  const initialized = ref(false)
  const resolvedTheme = computed(() => resolveTheme(preference.value, systemIsDark.value))

  function initialize(): void {
    if (initialized.value) return
    initialized.value = true
    preference.value = readPreference()
    systemIsDark.value = getSystemIsDark()
    applyTheme()
    getSystemMediaQuery()?.addEventListener('change', handleSystemThemeChange)
  }

  function setPreference(nextPreference: Theme): void {
    preference.value = nextPreference
    try {
      localStorage.setItem(STORAGE_KEY, nextPreference)
    } catch {
      // Storage may be unavailable in private browsing or restricted contexts.
    }
    applyTheme()
  }

  function applyTheme(): void {
    if (typeof document === 'undefined') return
    const theme = resolvedTheme.value
    document.documentElement.dataset.theme = theme
    document.documentElement.style.colorScheme = theme
    const themeColor = document.querySelector<HTMLMetaElement>('meta[name="theme-color"]')
    themeColor?.setAttribute('content', theme === 'dark' ? '#151225' : '#5748B5')
  }

  function handleSystemThemeChange(event: MediaQueryListEvent): void {
    systemIsDark.value = event.matches
    if (preference.value === 'system') applyTheme()
  }

  return { preference, resolvedTheme, initialize, setPreference }
})

function readPreference(): Theme {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved === 'light' || saved === 'dark' || saved === 'system') return saved
  } catch {
    // Fall back to the system setting when storage is unavailable.
  }
  return 'system'
}

function getSystemMediaQuery(): MediaQueryList | undefined {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') return undefined
  return window.matchMedia('(prefers-color-scheme: dark)')
}

function getSystemIsDark(): boolean {
  return getSystemMediaQuery()?.matches ?? false
}
