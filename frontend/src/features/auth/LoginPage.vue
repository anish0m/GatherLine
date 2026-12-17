<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import AppButton from '@/components/ui/AppButton.vue'
import { useSocialApi } from '@/services/apiContext'
import { ApiError } from '@/types/api'
import { useSessionStore } from '@/stores/sessionStore'
import AuthFormField from './components/AuthFormField.vue'
import { validateLogin, type AuthFieldErrors } from './authValidation'

const api = useSocialApi()
const session = useSessionStore()
const router = useRouter()
const route = useRoute()
const identifier = ref('')
const password = ref('')
const errors = ref<AuthFieldErrors>({})
const submitError = ref('')
const isSubmitting = ref(false)
const modeLabel = computed(() => api.mode === 'demo' ? 'Demo mode' : 'Connected mode')

async function submit(): Promise<void> {
  errors.value = validateLogin({ identifier: identifier.value, password: password.value })
  submitError.value = ''
  if (Object.keys(errors.value).length > 0) return

  isSubmitting.value = true
  try {
    const user = await api.authenticate({ username: identifier.value.trim(), password: password.value })
    session.setAuthenticatedUser(user)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/home'
    await router.push(redirect)
  } catch (error) {
    submitError.value = error instanceof ApiError && error.status === 501
      ? error.message
      : 'We could not sign you in with those credentials.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <section class="auth-page" aria-labelledby="login-title">
    <div class="auth-page__intro">
      <p class="auth-page__eyebrow">A thoughtful community space</p>
      <h1 id="login-title">Sign in</h1>
      <p>Return to the conversations and people that matter to you.</p>
    </div>
    <form class="auth-page__form" @submit.prevent="submit">
      <p class="auth-page__mode">{{ modeLabel }}</p>
      <AuthFormField id="identifier" v-model="identifier" label="Username or email" autocomplete="username" :error="errors.identifier" />
      <AuthFormField id="password" v-model="password" label="Password" type="password" autocomplete="current-password" :error="errors.password" />
      <p v-if="submitError" class="auth-page__error" role="alert">{{ submitError }}</p>
      <AppButton type="submit" :loading="isSubmitting">Sign in</AppButton>
      <p class="auth-page__switch">New to Gatherline? <RouterLink to="/register">Create an account</RouterLink></p>
    </form>
  </section>
</template>

<style scoped>
.auth-page { width: min(100%, 30rem); margin: 0 auto; }
.auth-page__intro { margin-bottom: 1.5rem; }
.auth-page__eyebrow { margin: 0 0 0.5rem; color: var(--color-primary); font-size: 0.8125rem; font-weight: 800; letter-spacing: 0.08em; text-transform: uppercase; }
.auth-page h1 { margin: 0; font-size: clamp(2rem, 6vw, 3rem); }
.auth-page__intro > p:last-child { margin: 0.75rem 0 0; color: var(--color-muted); }
.auth-page__form { display: grid; gap: 1rem; border: 1px solid var(--color-decorative-border); border-radius: 22px; padding: clamp(1.25rem, 4vw, 2rem); background: color-mix(in srgb, var(--color-surface) 94%, transparent); box-shadow: var(--shadow-card); }
.auth-page__mode { margin: 0; color: var(--color-muted); font-size: 0.8125rem; font-weight: 700; }
.auth-page__error { margin: 0; color: var(--color-error); font-size: 0.875rem; }
.auth-page__switch { margin: 0; color: var(--color-muted); text-align: center; font-size: 0.875rem; }
.auth-page__switch a { color: var(--color-primary); font-weight: 700; }
</style>
