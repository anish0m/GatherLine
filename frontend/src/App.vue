<script setup lang="ts">
const appName = 'Gatherline'
</script>

<template>
  <main class="app-shell">
    <p class="eyebrow">Community, thoughtfully connected</p>
    <h1>{{ appName }}</h1>
    <p class="status">Frontend scaffold ready.</p>
  </main>
</template>

<style>
:root {
  color: #211b38;
  background: #f7f6fc;
  font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  font-synthesis: none;
  text-rendering: optimizeLegibility;
}

* {
  box-sizing: border-box;
}

body {
  min-width: 320px;
  min-height: 100vh;
  margin: 0;
}

button,
input,
textarea {
  font: inherit;
}

.app-shell {
  display: grid;
  min-height: 100vh;
  place-content: center;
  padding: 2rem;
  text-align: center;
}

.eyebrow {
  margin: 0 0 0.75rem;
  color: #5748b5;
  font-size: 0.875rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

h1 {
  margin: 0;
  color: #5748b5;
  font-size: clamp(2.5rem, 8vw, 4.5rem);
  line-height: 1;
}

.status {
  margin: 1rem 0 0;
  color: #625a77;
}
</style>
