import { createMemoryHistory, createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

import { useSessionStore } from '@/stores/sessionStore'
import AppShell from '@/layouts/AppShell.vue'
import AuthShell from '@/layouts/AuthShell.vue'
import RoutePlaceholder from '@/pages/RoutePlaceholder.vue'
import LoginPage from '@/features/auth/LoginPage.vue'
import RegisterPage from '@/features/auth/RegisterPage.vue'
import HomePage from '@/features/home/HomePage.vue'
import PostDetailPage from '@/features/posts/PostDetailPage.vue'
import ExplorePage from '@/features/explore/ExplorePage.vue'
import ProfilePage from '@/features/profile/ProfilePage.vue'
import SettingsPage from '@/features/settings/SettingsPage.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/home',
  },
  {
    path: '/login',
    component: AuthShell,
    children: [{ path: '', name: 'login', component: LoginPage, meta: { label: 'Sign in' } }],
  },
  {
    path: '/register',
    component: AuthShell,
    children: [{ path: '', name: 'register', component: RegisterPage, meta: { label: 'Create your account' } }],
  },
  {
    path: '/home',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [{ path: '', name: 'home', component: HomePage, meta: { label: 'Home' } }],
  },
  {
    path: '/explore',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [{ path: '', name: 'explore', component: ExplorePage, meta: { label: 'Explore' } }],
  },
  {
    path: '/u/:id',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [{ path: '', name: 'profile', component: ProfilePage, meta: { label: 'Profile' } }],
  },
  {
    path: '/posts/:id',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [{ path: '', name: 'post-detail', component: PostDetailPage, meta: { label: 'Post detail' } }],
  },
  {
    path: '/settings',
    component: AppShell,
    meta: { requiresAuth: true },
    children: [{ path: '', name: 'settings', component: SettingsPage, meta: { label: 'Settings' } }],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: RoutePlaceholder,
    meta: { label: 'Page not found' },
  },
]

export function createAppRouter() {
  const history = typeof window === 'undefined' ? createMemoryHistory() : createWebHistory()
  const router = createRouter({ history, routes })

  router.beforeEach((to) => {
    const session = useSessionStore()
    if (to.meta.requiresAuth && !session.isAuthenticated) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    if ((to.name === 'login' || to.name === 'register') && session.isAuthenticated) {
      return { name: 'home' }
    }
    return true
  })

  return router
}

export const router = createAppRouter()
