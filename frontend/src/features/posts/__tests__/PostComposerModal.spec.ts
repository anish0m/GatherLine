// @vitest-environment happy-dom

import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'

import PostComposerModal from '../PostComposerModal.vue'

describe('PostComposerModal', () => {
  it('emits the draft and preserves it when a recoverable error is shown', async () => {
    const wrapper = mount(PostComposerModal, {
      props: { open: true, initialText: 'Keep this draft' },
      global: { stubs: { AppModal: { template: '<div><slot /></div>' } } },
    })

    const textarea = wrapper.get('textarea')
    expect((textarea.element as HTMLTextAreaElement).value).toBe('Keep this draft')

    await textarea.setValue('Updated draft')
    await wrapper.get('form').trigger('submit')
    await wrapper.setProps({ error: 'Network unavailable' })

    expect(wrapper.emitted('submit')?.[0]).toEqual(['Updated draft'])
    expect((wrapper.get('textarea').element as HTMLTextAreaElement).value).toBe('Updated draft')
    expect(wrapper.text()).toContain('Network unavailable')
  })
})
