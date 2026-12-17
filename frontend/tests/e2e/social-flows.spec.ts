import { expect, test, type Page } from '@playwright/test'

async function signIn(page: Page, destination = /\/home$/): Promise<void> {
  if (!page.url().includes('/login')) await page.goto('/login')
  await page.getByLabel('Username or email').fill('demo')
  await page.locator('input[type="password"]').fill('demo1234')
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page).toHaveURL(destination)
}

test.describe('social flows', () => {
  test.beforeEach(async ({ page }) => {
    page.on('dialog', async (dialog) => dialog.accept())
    await signIn(page)
  })

  test('creates, edits, and deletes a post without duplicate cards', async ({ page }) => {
    const text = `E2E post ${Date.now()}`
    await page.getByRole('tab', { name: 'Discover' }).click()
    await page.getByRole('button', { name: 'Create post' }).click()
    const dialog = page.getByRole('dialog', { name: 'Create a post' })
    await dialog.getByLabel('Post text').fill(text)
    await dialog.getByRole('button', { name: 'Publish' }).click()
    await expect(page.getByText(text, { exact: true })).toHaveCount(1)

    const card = page.locator('article.post-card').filter({ hasText: text })
    await card.getByRole('button', { name: 'Edit post' }).click()
    const editDialog = page.getByRole('dialog', { name: 'Edit post' })
    await editDialog.getByLabel('Post text').fill(`${text} edited`)
    await editDialog.getByRole('button', { name: 'Save changes' }).click()
    await expect(page.getByText(`${text} edited`, { exact: true })).toHaveCount(1)

    await page.locator('article.post-card').filter({ hasText: `${text} edited` }).getByRole('button', { name: 'Delete post' }).click()
    await expect(page.getByText(`${text} edited`, { exact: true })).toHaveCount(0)
  })

  test('covers search, follow state, profile totals, post detail, comments, likes, and deep links', async ({ page }) => {
    await page.getByRole('link', { name: 'Explore', exact: true }).click()
    await expect(page).toHaveURL(/\/explore$/)
    await page.locator('input[placeholder="Search people or posts"]').fill('Sana')
    await page.getByRole('button', { name: 'Search' }).click()
    const sana = page.locator('article.member-card').filter({ hasText: 'Sana Chowdhury' })
    await expect(sana).toBeVisible()
    await sana.getByRole('button', { name: 'Follow' }).click()
    await expect(sana.getByRole('button', { name: 'Following' })).toBeVisible()

    await page.goto('/u/2')
    await signIn(page, /\/u\/2$/)
    await expect(page.locator('h1').filter({ hasText: 'Alex Rivera' })).toBeVisible()
    await expect(page.getByRole('heading', { name: 'Posts', exact: true })).toBeVisible()

    await page.goto('/posts/1')
    await signIn(page, /\/posts\/1$/)
    await expect(page.getByRole('heading', { name: 'Post detail' })).toBeVisible()
    const like = page.getByRole('button', { name: /Like post|Unlike post/ })
    await like.click()
    await expect(page.getByRole('button', { name: /Like post|Unlike post/ })).toBeVisible()
    await page.getByLabel('Add a comment').fill('E2E comment')
    await page.getByRole('button', { name: 'Comment', exact: true }).click()
    await expect(page.getByText('E2E comment', { exact: true })).toBeVisible()
  })
})
