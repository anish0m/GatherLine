import { expect, test } from '@playwright/test'

test.describe('authentication', () => {
  test('redirects protected routes and signs in with the demo account', async ({ page }) => {
    await page.goto('/settings')
    await expect(page).toHaveURL(/\/login\?redirect=\/?settings/)

    await page.getByLabel('Username or email').fill('demo')
    await page.locator('input[type="password"]').fill('demo1234')
    await page.getByRole('button', { name: 'Sign in' }).click()

    await expect(page).toHaveURL(/\/settings$/)
    await expect(page.getByRole('heading', { name: 'Settings' })).toBeVisible()
  })

  test('registers a demo account and routes to the signed-in home', async ({ page }) => {
    await page.goto('/register')
    await page.getByRole('textbox', { name: 'Name', exact: true }).fill('New Member')
    await page.getByLabel('Username').fill('new-member')
    await page.getByLabel('Email').fill('new-member@gatherline.test')
    await page.locator('input[type="password"]').fill('newpassword')
    await page.getByRole('button', { name: 'Create account' }).click()
    await expect(page).toHaveURL(/\/home$/)
  })
})
