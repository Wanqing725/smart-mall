import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import './styles/index.css'
import './styles/variables.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import imgDirective from './directives/img'
import { useThemeStore } from './stores/theme'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.directive('img', imgDirective)

// 初始化主题（暗色模式）
useThemeStore()

// 全局错误处理
app.config.errorHandler = (error) => {
  console.error('[app error]', error)
}

app.mount('#app')
