<script setup lang="ts">
import { computed } from 'vue'

let idSeed = 0
const props = withDefaults(defineProps<{
  modelValue: string
  label: string
  id?: string
  placeholder?: string
  error?: string
  help?: string
  required?: boolean
  disabled?: boolean
  rows?: number
}>(), { required: false, disabled: false, rows: 5 })

const emit = defineEmits<{ 'update:modelValue': [value: string] }>()
const textareaId = props.id ?? `textarea-${++idSeed}`
const messageId = computed(() => props.error || props.help ? `${textareaId}-message` : undefined)
</script>

<template>
  <label class="field" :for="textareaId">
    <span class="field__label">{{ label }}<span v-if="required" aria-hidden="true"> *</span></span>
    <textarea
      :id="textareaId"
      class="field__control"
      :class="{ 'field__control--error': error }"
      :value="modelValue"
      :placeholder="placeholder"
      :required="required"
      :disabled="disabled"
      :rows="rows"
      :aria-invalid="Boolean(error)"
      :aria-describedby="messageId"
      @input="emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
    ></textarea>
    <span v-if="error || help" :id="messageId" class="field__message" :class="{ 'field__message--error': error }">
      {{ error || help }}
    </span>
  </label>
</template>

<style scoped>
.field { display: grid; gap: 0.45rem; color: var(--color-text); }
.field__label { font-size: 0.875rem; font-weight: 700; }
.field__control { width: 100%; resize: vertical; border: 1px solid var(--color-control-border); border-radius: var(--radius-control); padding: 0.75rem; color: var(--color-text); background: var(--color-surface); }
.field__control::placeholder { color: var(--color-muted); }
.field__control--error { border-color: var(--color-error); }
.field__message { color: var(--color-muted); font-size: 0.8125rem; }
.field__message--error { color: var(--color-error); }
</style>
