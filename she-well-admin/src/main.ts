import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'
import App from './App.vue'
import SheIcon from './components/SheIcon.vue'
import router from './router'
import './styles/global.scss'

import './styles/warm-apricot.css'

const app = createApp(App)
app.component('SheIcon', SheIcon)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
