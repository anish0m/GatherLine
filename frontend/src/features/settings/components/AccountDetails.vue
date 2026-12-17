<script setup lang="ts">
import type { User } from '@/types/domain'

defineProps<{ user: User | null }>()
</script>

<template>
  <section class="settings-card" aria-labelledby="account-title">
    <div class="settings-card__heading"><h2 id="account-title">Account details</h2><p>These details are visible only to you.</p></div>
    <dl v-if="user" class="account-details">
      <div><dt>Name</dt><dd>{{ user.name }}</dd></div>
      <div><dt>Username</dt><dd>@{{ user.username }}</dd></div>
      <div v-if="user.email"><dt>Email</dt><dd>{{ user.email }}</dd></div>
    </dl>
    <p v-else class="account-details__empty">Account details are unavailable.</p>
  </section>
</template>

<style scoped>
.settings-card { display: grid; gap: 1rem; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); padding: 1.1rem 1.25rem; background: var(--color-surface); }
.settings-card h2 { margin: 0; font-size: 1.1rem; }
.settings-card p { margin: 0.35rem 0 0; color: var(--color-muted); font-size: 0.875rem; }
.account-details { display: grid; gap: 0.7rem; margin: 0; }
.account-details > div { display: flex; justify-content: space-between; gap: 1rem; border-top: 1px solid var(--color-decorative-border); padding-top: 0.7rem; }
.account-details dt { color: var(--color-muted); }
.account-details dd { margin: 0; color: var(--color-text); font-weight: 700; text-align: right; overflow-wrap: anywhere; }
.account-details__empty { margin: 0; color: var(--color-muted); }
</style>
