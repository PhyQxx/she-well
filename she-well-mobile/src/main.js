import { createSSRApp } from 'vue'
import App from './App.vue'
import SheIcon from './components/SheIcon.vue'
import { createPinia } from 'pinia'

export function createApp() {
  const app = createSSRApp(App)
  app.component('SheIcon', SheIcon)
  app.use(createPinia())
  return { app }
}
