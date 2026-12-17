<script setup lang="ts">
import { ref, watch } from 'vue'

import AppButton from '@/components/ui/AppButton.vue'
import AppModal from '@/components/ui/AppModal.vue'
import AppTextarea from '@/components/ui/AppTextarea.vue'

const props = withDefaults(defineProps<{
  open: boolean
  initialText?: string
  editing?: boolean
  submitting?: boolean
  error?: string
}>(), { initialText: '', editing: false, submitting: false })

const emit = defineEmits<{ close: []; submit: [text: string] }>()
const text = ref(props.initialText)

watch(() => props.initialText, (value) => { if (!props.submitting) text.value = value })
</script>

<template>
  <AppModal :open="open" :title="editing ? 'Edit post' : 'Create a post'" @close="emit('close')">
    <form class="composer" @submit.prevent="emit('submit', text)">
      <AppTextarea v-model="text" label="Post text" placeholder="What is on your mind?" :disabled="submitting" required />
      <p v-if="error" class="composer__error" role="alert">{{ error }}</p>
      <div class="composer__actions">
        <AppButton type="button" variant="ghost" :disabled="submitting" @click="emit('close')">Cancel</AppButton>
        <AppButton type="submit" :loading="submitting">{{ editing ? 'Save changes' : 'Publish' }}</AppButton>
      </div>
    </form>
  </AppModal>
</template>

<style scoped>
.composer { display: grid; gap: 1rem; }
.composer__error { margin: 0; color: var(--color-error); font-size: 0.875rem; }
.composer__actions { display: flex; justify-content: flex-end; gap: 0.5rem; }
</style>
