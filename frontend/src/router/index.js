import { createRouter, createWebHashHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import BillView from '../views/BillView.vue'
import TodoView from '../views/TodoView.vue'
import CollectView from '../views/CollectView.vue'
import ExpiringView from '../views/ExpiringView.vue'
import CategoryView from '../views/CategoryView.vue'
import HealthView from '../views/HealthView.vue'
import ProfileView from '../views/ProfileView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'

const router = createRouter({
  // 哈希模式：纯静态托管也能直接访问/刷新任意页面（无需服务器 SPA fallback）
  history: createWebHashHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView
    },
    {
      path: '/',
      name: 'home',
      component: HomeView,
      meta: { requiresAuth: true }
    },
    {
      path: '/bill',
      name: 'bill',
      component: BillView,
      meta: { requiresAuth: true }
    },
    {
      path: '/todo',
      name: 'todo',
      component: TodoView,
      meta: { requiresAuth: true }
    },
    {
      path: '/collect',
      name: 'collect',
      component: CollectView,
      meta: { requiresAuth: true }
    },
    {
      path: '/expiring',
      name: 'expiring',
      component: ExpiringView,
      meta: { requiresAuth: true }
    },
    {
      path: '/category',
      name: 'category',
      component: CategoryView,
      meta: { requiresAuth: true }
    },
    {
      path: '/health',
      name: 'health',
      component: HealthView,
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
      meta: { requiresAuth: true }
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = localStorage.getItem('user')
  
  if (to.meta.requiresAuth && !token) {
    localStorage.setItem('redirectPath', to.path)
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token && user) {
    const redirectPath = localStorage.getItem('redirectPath') || '/'
    localStorage.removeItem('redirectPath')
    next(redirectPath)
  } else {
    next()
  }
})

export default router
