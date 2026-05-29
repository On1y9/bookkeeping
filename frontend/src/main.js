import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import axios from 'axios'
import './style.css'
import App from './App.vue'
import router from './router'

// Axios 拦截器：每次请求自动带上 token
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.mount('#app')
