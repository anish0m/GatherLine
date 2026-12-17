import type { AppMode } from '@/types/domain'
import type { FetchLike } from './api/httpClient'
import type { SocialApi } from '@/types/api'

import { createLiveAdapter } from './api/liveAdapter'
import { createDemoAdapter } from './demo/demoAdapter'

interface ServiceFactoryOptions {
  mode?: AppMode
  baseUrl?: string
  fetchImpl?: FetchLike
}

export function createSocialApi(options: ServiceFactoryOptions = {}): SocialApi {
  const mode = options.mode ?? import.meta.env.VITE_APP_MODE ?? 'demo'
  const baseUrl = options.baseUrl ?? import.meta.env.VITE_API_BASE_URL ?? 'http://127.0.0.1:8080'

  if (mode === 'connected') {
    return createLiveAdapter({ baseUrl, fetchImpl: options.fetchImpl })
  }

  return createDemoAdapter()
}
