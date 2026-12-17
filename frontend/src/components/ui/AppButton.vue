<script setup lang="ts">
withDefaults(defineProps<{
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger'
  type?: 'button' | 'submit' | 'reset'
  loading?: boolean
  disabled?: boolean
}>(), {
  variant: 'primary',
  type: 'button',
  loading: false,
  disabled: false,
})
</script>

<template>
  <button
    class="app-button"
    :class="`app-button--${variant}`"
    :type="type"
    :disabled="disabled || loading"
    :aria-busy="loading"
  >
    <span v-if="loading" class="app-button__spinner" aria-hidden="true"></span>
    <span><slot /></span>
  </button>
</template>

<style scoped>
.app-button {
  display: inline-flex;
  min-height: 44px;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  border: 1px solid transparent;
  border-radius: var(--radius-control);
  padding: 0.625rem 1rem;
  cursor: pointer;
  font-weight: 700;
  transition: background-color var(--motion-fast) ease, border-color var(--motion-fast) ease, color var(--motion-fast) ease;
}

.app-button--primary { color: var(--color-on-primary); background: var(--color-primary); }
.app-button--primary:hover:not(:disabled) { background: var(--color-primary-hover); }
.app-button--secondary { color: var(--color-primary); background: var(--color-primary-tint); }
.app-button--secondary:hover:not(:disabled) { background: var(--color-raised-surface); }
.app-button--ghost { color: var(--color-primary); background: transparent; border-color: var(--color-control-border); }
.app-button--ghost:hover:not(:disabled) { background: var(--color-primary-tint); }
.app-button--danger { color: var(--color-on-primary); background: var(--color-error); }
.app-button--danger:hover:not(:disabled) { filter: brightness(0.9); }

.app-button__spinner {
  width: 1rem;
  height: 1rem;
  border: 2px solid currentColor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: spin 700ms linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }
</style>
