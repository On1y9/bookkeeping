import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Home from '../views/Home.vue'
import Dashboard from '../views/Dashboard.vue'
import BillList from '../views/BillList.vue'
import Stats from '../views/Stats.vue'
import ReminderList from '../views/ReminderList.vue'
import AdminUsers from '../views/AdminUsers.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/home',
    component: Home,
    redirect: '/home/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: 'bills',
        name: 'BillList',
        component: BillList
      },
      {
        path: 'stats',
        name: 'Stats',
        component: Stats
      },
      {
        path: 'reminders',
        name: 'ReminderList',
        component: ReminderList
      },
      {
        path: 'admin',
        name: 'AdminUsers',
        component: AdminUsers,
        meta: { requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录时拦截，强制跳到登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.meta.requiresAdmin) {
    const role = localStorage.getItem('role')
    if (role !== 'admin') {
      next('/home/dashboard')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
