import { inject, type InjectionKey } from 'vue'

import type { SocialApi } from '@/types/api'

export const SOCIAL_API_KEY: InjectionKey<SocialApi> = Symbol('social-api')

export function useSocialApi(): SocialApi {
  const api = inject(SOCIAL_API_KEY)
  if (!api) throw new Error('SocialApi has not been provided')
  return api
}
