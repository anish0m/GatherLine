import { describe, expect, it } from 'vitest'

import { validateLogin, validateRegistration } from '../authValidation'

describe('auth validation', () => {
  it('requires a login identifier and password', () => {
    expect(validateLogin({ identifier: '', password: '' })).toEqual({
      identifier: 'Enter your username or email.',
      password: 'Enter your password.',
    })
  })

  it('requires valid registration fields', () => {
    expect(validateRegistration({ name: '', username: '', email: 'invalid', password: 'short' })).toEqual({
      name: 'Enter your name.',
      username: 'Enter a username.',
      email: 'Enter a valid email address.',
      password: 'Use at least 8 characters for your password.',
    })
  })

  it('returns no errors for valid credentials', () => {
    expect(validateLogin({ identifier: 'demo', password: 'demo1234' })).toEqual({})
    expect(validateRegistration({ name: 'Demo', username: 'demo2', email: 'demo2@example.com', password: 'demo1234' })).toEqual({})
  })
})
