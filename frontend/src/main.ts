import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import { router } from './router'
import { SOCIAL_API_KEY } from './services/apiContext'
import { createSocialApi } from './services/serviceFactory'
import './styles/global.css'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.provide(SOCIAL_API_KEY, createSocialApi())
app.mount('#app')
