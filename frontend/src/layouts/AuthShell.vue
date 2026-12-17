<script setup lang="ts">
import ThemeControl from '@/components/navigation/ThemeControl.vue'
</script>

<template>
  <div class="auth-shell">
    <header class="auth-shell__header">
      <RouterLink class="auth-shell__brand" to="/login"><img src="/gatherline-logo.png" alt="" aria-hidden="true" />Gatherline</RouterLink>
      <ThemeControl compact />
    </header>
    <main class="auth-shell__main">
      <div class="auth-shell__frame">
        <div class="auth-shell__form"><RouterView /></div>
        <aside class="auth-shell__art" aria-hidden="true">
          <span class="auth-shell__orb auth-shell__orb--large"></span>
          <span class="auth-shell__orb auth-shell__orb--small"></span>
          <div class="auth-shell__welcome"><span>Welcome back</span><strong>Find your people.</strong><p>Share ideas, follow conversations, and stay connected.</p><p>Make connections that feel meaningful.</p></div>
        </aside>
      </div>
    </main>
  </div>
</template>

<style scoped>
.auth-shell { min-height: 100vh; color: var(--color-text); background: radial-gradient(circle at 15% 0%, rgb(169 155 255 / 20%), transparent 28rem), radial-gradient(circle at 90% 100%, rgb(255 150 125 / 12%), transparent 26rem), var(--color-canvas); }
.auth-shell__header { display: flex; align-items: center; justify-content: space-between; max-width: 82rem; margin: 0 auto; padding: 1.35rem clamp(1rem, 4vw, 3rem); }
.auth-shell__brand { display: inline-flex; align-items: center; gap: 0.55rem; color: var(--color-text); font-size: 1.1rem; font-weight: 850; letter-spacing: -0.04em; text-decoration: none; }
.auth-shell__brand img { width: 2rem; height: 2rem; border-radius: 0.6rem; object-fit: cover; box-shadow: 0 4px 12px rgb(35 39 75 / 18%); }
.auth-shell__main { display: grid; min-height: calc(100vh - 5rem); align-items: center; padding: 2rem 1.5rem 4rem; }
.auth-shell__frame { display: grid; width: min(100%, 58rem); min-height: 34rem; margin: 0 auto; overflow: hidden; border: 1px solid var(--color-decorative-border); border-radius: 4px; background: var(--color-surface); box-shadow: 0 24px 55px rgb(35 39 75 / 14%); }
.auth-shell__form { display: grid; align-items: center; padding: clamp(1.5rem, 5vw, 4rem); }
.auth-shell__art { position: relative; display: none; overflow: hidden; background: linear-gradient(145deg, var(--color-primary) 0%, #8250d2 54%, #a64fc0 100%); }
.auth-shell__art::before, .auth-shell__art::after { position: absolute; border-radius: 50%; content: ''; }
.auth-shell__art::before { top: -5rem; right: -5rem; width: 17rem; height: 17rem; background: rgb(255 255 255 / 13%); box-shadow: -5rem 4rem 0 rgb(255 255 255 / 10%); }
.auth-shell__art::after { right: -1.5rem; bottom: 5rem; width: 2rem; height: 2rem; background: rgb(255 150 125 / 80%); box-shadow: 0 0 24px rgb(255 150 125 / 45%); }
.auth-shell__orb { position: absolute; display: block; border-radius: 50%; }
.auth-shell__orb--large { top: 0; left: -5rem; width: 15rem; height: 15rem; background: rgb(255 150 125 / 52%); }
.auth-shell__orb--small { right: 1.5rem; bottom: 1.5rem; width: 3rem; height: 3rem; background: rgb(255 150 125 / 70%); }
.auth-shell__welcome { position: absolute; bottom: 3.5rem; left: 3rem; display: grid; max-width: 19rem; color: #fff; font-size: 1.1rem; line-height: 1.1; }
.auth-shell__welcome span { margin-bottom: 0.75rem; font-size: 1rem; font-weight: 750; }
.auth-shell__welcome strong { font-size: clamp(2rem, 3vw, 2.65rem); letter-spacing: -0.06em; }
.auth-shell__welcome p { margin: 1rem 0 0; color: rgb(255 255 255 / 82%); font-size: 1rem; line-height: 1.5; }
.auth-shell__welcome p + p { margin-top: 0.55rem; }
@media (min-width: 720px) { .auth-shell__frame { grid-template-columns: minmax(0, 1.05fr) minmax(18rem, 0.95fr); } .auth-shell__art { display: block; } }
</style>
