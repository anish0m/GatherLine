export interface LoginInput {
  identifier: string
  password: string
}

export interface RegistrationValidationInput {
  name: string
  username: string
  email: string
  password: string
}

export interface AuthFieldErrors {
  name?: string
  username?: string
  email?: string
  identifier?: string
  password?: string
}

export function validateLogin(input: LoginInput): AuthFieldErrors {
  const errors: AuthFieldErrors = {}
  if (!input.identifier.trim()) errors.identifier = 'Enter your username or email.'
  if (!input.password) errors.password = 'Enter your password.'
  return errors
}

export function validateRegistration(input: RegistrationValidationInput): AuthFieldErrors {
  const errors: AuthFieldErrors = {}
  if (!input.name.trim()) errors.name = 'Enter your name.'
  if (!input.username.trim()) errors.username = 'Enter a username.'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(input.email)) errors.email = 'Enter a valid email address.'
  if (input.password.length < 8) errors.password = 'Use at least 8 characters for your password.'
  return errors
}
