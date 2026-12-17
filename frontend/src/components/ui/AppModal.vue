<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = withDefaults(defineProps<{
  open: boolean
  title: string
  closeOnBackdrop?: boolean
}>(), { closeOnBackdrop: true })

const emit = defineEmits<{ close: [] }>()
const dialog = ref<HTMLElement | null>(null)
let previouslyFocused: HTMLElement | null = null

function focusDialog(): void {
  nextTick(() => {
    const focusable = dialog.value?.querySelector<HTMLElement>('button, [href], input, textarea, select, [tabindex]:not([tabindex="-1"])')
    focusable?.focus()
  })
}

function handleKeydown(event: KeyboardEvent): void {
  if (!props.open) return
  if (event.key === 'Escape') emit('close')
}

function handleBackdropClick(event: MouseEvent): void {
  if (props.closeOnBackdrop && event.target === event.currentTarget) emit('close')
}

watch(() => props.open, (open) => {
  if (open) {
    previouslyFocused = document.activeElement as HTMLElement | null
    focusDialog()
  } else {
    previouslyFocused?.focus()
    previouslyFocused = null
  }
})

onMounted(() => document.addEventListener('keydown', handleKeydown))
onBeforeUnmount(() => document.removeEventListener('keydown', handleKeydown))
</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="modal-scrim" role="presentation" @mousedown="handleBackdropClick">
      <section ref="dialog" class="modal" role="dialog" aria-modal="true" :aria-label="title">
        <header class="modal__header">
          <h2>{{ title }}</h2>
          <button class="modal__close" type="button" aria-label="Close dialog" @click="emit('close')">×</button>
        </header>
        <div class="modal__body"><slot /></div>
        <footer v-if="$slots.footer" class="modal__footer"><slot name="footer" /></footer>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.modal-scrim { position: fixed; z-index: 20; inset: 0; display: grid; place-items: center; padding: 1rem; background: var(--color-scrim); }
.modal { width: min(100%, 36rem); max-height: min(90vh, 44rem); overflow: auto; border: 1px solid var(--color-decorative-border); border-radius: var(--radius-card); color: var(--color-text); background: var(--color-surface); box-shadow: var(--shadow-card); }
.modal__header, .modal__footer { display: flex; align-items: center; justify-content: space-between; gap: 1rem; padding: 1rem 1.25rem; border-bottom: 1px solid var(--color-decorative-border); }
.modal__header h2 { margin: 0; font-size: 1.25rem; }
.modal__close { width: 44px; height: 44px; border: 0; border-radius: 50%; color: var(--color-muted); background: transparent; cursor: pointer; font-size: 1.5rem; }
.modal__close:hover { color: var(--color-text); background: var(--color-primary-tint); }
.modal__body { padding: 1.25rem; }
.modal__footer { justify-content: flex-end; border-top: 1px solid var(--color-decorative-border); border-bottom: 0; }
</style>
