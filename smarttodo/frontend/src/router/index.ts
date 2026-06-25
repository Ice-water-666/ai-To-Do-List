import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  { path: '/login',    name: 'Login',    component: () => import('@/views/auth/Login.vue'),    meta: { public: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/auth/Register.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/todo/list',
    children: [
      { path: 'todo/list',   name: 'TodoList',   component: () => import('@/views/todo/TodoList.vue') },
      { path: 'todo/edit/:id?', name: 'TodoEdit', component: () => import('@/views/todo/TodoEdit.vue') },
      { path: 'admin/dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { admin: true } },
      { path: 'admin/todos', name: 'AdminTodos', component: () => import('@/views/admin/AdminTodos.vue'), meta: { admin: true } },
      { path: 'admin/users', name: 'AdminUsers', component: () => import('@/views/admin/AdminUsers.vue'), meta: { admin: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/todo/list' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const store = useUserStore()
  if (to.meta.public) {
    return next()
  }
  if (!store.token) {
    return next('/login')
  }
  if (to.meta.admin && store.user?.role !== 'ADMIN') {
    return next('/todo/list')
  }
  next()
})

export default router
