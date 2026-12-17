import { expect, test, type Page } from '@playwright/test'

async function signIn(page: Page, destination = /\/home$/): Promise<void> {
  if (!page.url().includes('/login')) await page.goto('/login')
  await page.getByLabel('Username or email').fill('demo')
  await page.locator('input[type="password"]').fill('demo1234')
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page).toHaveURL(destination)
}

test.describe('theme, navigation, and responsive QA', () => {
  test('switches and persists themes without horizontal overflow', async ({ page }) => {
    await signIn(page)
    const theme = page.getByRole('button', { name: 'Switch to dark mode' })
    await theme.click()
    await expect(page.locator('html')).toHaveAttribute('data-theme', 'dark')
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true)

    await page.reload()
    await expect(page.locator('html')).toHaveAttribute('data-theme', 'dark')
    await expect(page.getByRole('button', { name: 'Switch to light mode' })).toBeVisible()
  })

  test('supports direct links, keyboard modal dismissal, settings logout, and harmless storage', async ({ page }) => {
    await signIn(page)
    await page.getByRole('button', { name: 'Create post' }).focus()
    await page.keyboard.press('Enter')
    await expect(page.getByRole('dialog', { name: 'Create a post' })).toBeVisible()
    await page.keyboard.press('Escape')
    await expect(page.getByRole('dialog', { name: 'Create a post' })).toHaveCount(0)

    await page.goto('/settings')
    await signIn(page, /\/settings$/)
    await expect(page.getByRole('heading', { name: 'Settings' })).toBeVisible()
    await expect(page.getByText('demo@gatherline.test')).toBeVisible()
    await page.getByRole('button', { name: 'Sign out' }).last().click()
    await expect(page).toHaveURL(/\/login$/)
    expect(await page.evaluate(() => Object.keys(localStorage).filter((key) => key.toLowerCase().includes('credential') || key.toLowerCase().includes('password')))).toEqual([])
  })
})
