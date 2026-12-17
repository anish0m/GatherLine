<script setup lang="ts">
import { computed, ref } from 'vue'

const props = withDefaults(defineProps<{
  modelValue: string
  label: string
  id: string
  type?: 'text' | 'email' | 'password'
  autocomplete?: string
  placeholder?: string
  error?: string
  required?: boolean
}>(), { type: 'text', required: true })

const emit = defineEmits<{ 'update:modelValue': [value: string] }>()
const revealed = ref(false)
const inputType = computed(() => props.type === 'password' && revealed.value ? 'text' : props.type)
</script>

<template>
  <label class="auth-field" :for="id">
    <span class="auth-field__label">{{ label }}<span aria-hidden="true"> *</span></span>
    <span class="auth-field__control-wrap">
      <input
        :id="id"
        class="auth-field__control"
        :class="{ 'auth-field__control--error': error }"
        :type="inputType"
        :autocomplete="autocomplete"
        :placeholder="placeholder"
        :value="modelValue"
        :required="required"
        :aria-invalid="Boolean(error)"
        :aria-describedby="error ? `${id}-error` : undefined"
        @input="emit('update:modelValue', ($event.target as HTMLInputElement).value)"
      />
      <button v-if="type === 'password'" class="auth-field__reveal" type="button" :aria-label="revealed ? 'Hide password' : 'Show password'" @click="revealed = !revealed">
        {{ revealed ? 'Hide' : 'Show' }}
      </button>
    </span>
    <span v-if="error" :id="`${id}-error`" class="auth-field__error">{{ error }}</span>
  </label>
</template>

<style scoped>
.auth-field { display: grid; gap: 0.45rem; color: var(--color-text); }
.auth-field__label { font-size: 0.875rem; font-weight: 700; }
.auth-field__control-wrap { position: relative; display: block; }
.auth-field__control { width: 100%; min-height: 46px; border: 1px solid var(--color-control-border); border-radius: var(--radius-control); padding: 0.7rem 0.8rem; color: var(--color-text); background: var(--color-surface); }
.auth-field__control[type='password'] { padding-right: 4.5rem; }
.auth-field__control::placeholder { color: var(--color-muted); }
.auth-field__control--error { border-color: var(--color-error); }
.auth-field__reveal { position: absolute; top: 2px; right: 2px; min-height: 42px; border: 0; border-radius: 7px; padding: 0 0.7rem; color: var(--color-primary); background: transparent; cursor: pointer; font-weight: 700; }
.auth-field__reveal:hover { background: var(--color-primary-tint); }
.auth-field__error { color: var(--color-error); font-size: 0.8125rem; }
</style>
