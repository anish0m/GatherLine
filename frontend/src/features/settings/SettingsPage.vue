<script setup lang="ts">
import { useRouter } from 'vue-router'

import AppButton from '@/components/ui/AppButton.vue'
import { useSocialApi } from '@/services/apiContext'
import { useSessionStore } from '@/stores/sessionStore'
import AccountDetails from './components/AccountDetails.vue'
import AppearanceSettings from './components/AppearanceSettings.vue'

const router = useRouter()
const session = useSessionStore()
const api = useSocialApi()

function signOut(): void {
  session.signOut()
  api.setCredentials(null)
  void router.push('/login')
}
</script>

<template>
  <section class="settings-page" aria-labelledby="settings-title">
    <header><p class="settings-page__eyebrow">Your account</p><h1 id="settings-title">Settings</h1><p>Manage your identity and appearance.</p></header>
    <AccountDetails :user="session.currentUser" />
    <AppearanceSettings />
    <section class="settings-card" aria-labelledby="password-title">
      <h2 id="password-title">Password</h2>
      <p>Password changes are unavailable until a verified backend password endpoint exists.</p>
    </section>
    <section class="settings-card settings-card--danger" aria-labelledby="session-title">
      <div><h2 id="session-title">Session</h2><p>Sign out from this device.</p></div>
      <AppButton variant="danger" aria-label="Sign out" @click="signOut">Sign out</AppButton>
    </section>
  </section>
</template>

<style scoped>
.settings-page { display: grid; gap: 1rem; max-width: 46rem; margin: 0 auto; }
.settings-page header { margin-bottom: 0.5rem; }
.settings-page h1 { margin: 0; font-size: clamp(2rem, 5vw, 2.75rem); }
.settings-page header > p:last-child { margin: 0.5rem 0 0; color: var(--color-muted); }
.settings-page__eyebrow { margin: 0 0 0.35rem; color: var(--color-primary); font-size: 0.8125rem; font-weight: 800; letter-spacing: 0.08em; text-transform: uppercase; }
.settings-card { display: flex; align-items: center; justify-content: space-between; gap: 1rem; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 1.1rem 1.25rem; background: var(--color-surface); }
.settings-card h2 { margin: 0; font-size: 1.1rem; }
.settings-card p { margin: 0.35rem 0 0; color: var(--color-muted); font-size: 0.875rem; }
.settings-card--danger { border-color: color-mix(in srgb, var(--color-error) 40%, var(--color-decorative-border)); }
@media (max-width: 480px) { .settings-card { align-items: start; flex-direction: column; } }
</style>
