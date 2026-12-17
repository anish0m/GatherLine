<script setup lang="ts">
import AppButton from '@/components/ui/AppButton.vue'
import AppModal from '@/components/ui/AppModal.vue'

withDefaults(defineProps<{ open: boolean; targetLabel: string; submitting?: boolean; error?: string }>(), { submitting: false })
const emit = defineEmits<{ close: []; confirm: [] }>()
</script>

<template>
  <AppModal :open="open" title="Delete permanently" @close="emit('close')">
    <p class="delete-copy">Delete this {{ targetLabel }}? This action cannot be undone.</p>
    <p v-if="error" class="delete-error" role="alert">{{ error }}</p>
    <template #footer>
      <AppButton variant="ghost" :disabled="submitting" @click="emit('close')">Cancel</AppButton>
      <AppButton variant="danger" :loading="submitting" @click="emit('confirm')">Delete</AppButton>
    </template>
  </AppModal>
</template>

<style scoped>
.delete-copy { margin: 0; color: var(--color-text); line-height: 1.5; }
.delete-error { color: var(--color-error); font-size: 0.875rem; }
</style>
