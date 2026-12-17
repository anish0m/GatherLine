<script setup lang="ts">
import { ref } from 'vue'

import AppButton from '@/components/ui/AppButton.vue'
import AppTextarea from '@/components/ui/AppTextarea.vue'

withDefaults(defineProps<{ submitting?: boolean; error?: string }>(), { submitting: false })
const emit = defineEmits<{ submit: [text: string] }>()
const text = ref('')
</script>

<template>
  <form class="comment-composer" @submit.prevent="emit('submit', text)">
    <AppTextarea v-model="text" label="Add a comment" placeholder="Share a thoughtful response" :disabled="submitting" :rows="3" required />
    <p v-if="error" class="comment-composer__error" role="alert">{{ error }}</p>
    <AppButton type="submit" :loading="submitting">Comment</AppButton>
  </form>
</template>

<style scoped>
.comment-composer { display: grid; gap: 0.75rem; }
.comment-composer__error { margin: 0; color: var(--color-error); font-size: 0.875rem; }
.comment-composer > .app-button { justify-self: end; }
</style>
