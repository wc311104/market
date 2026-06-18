import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('./views/Login.vue') },
  { path: '/register', component: () => import('./views/Register.vue') },
  {
    path: '/',
    component: () => import('./views/Layout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('./views/Dashboard.vue'), meta: { title: '经营概览' } },
      { path: 'products', component: () => import('./views/ProductManage.vue'), meta: { title: '商品管理' } },
      { path: 'orders', component: () => import('./views/OrderManage.vue'), meta: { title: '订单发货' } },
      { path: 'aftersales', component: () => import('./views/AfterSaleManage.vue'), meta: { title: '售后处理' } },
      { path: 'reviews', component: () => import('./views/ReviewManage.vue'), meta: { title: '评价管理' } },
      { path: 'service', component: () => import('./views/ServiceChat.vue'), meta: { title: '在线客服' } },
      { path: 'profile', component: () => import('./views/Profile.vue'), meta: { title: '店铺信息' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('merchant_token')
  if (!token && !['/login', '/register'].includes(to.path)) {
    next('/login')
  } else if (token && ['/login', '/register'].includes(to.path)) {
    next('/dashboard')
  } else {
    document.title = `${to.meta.title || '商家端'} - AI智能商城`
    next()
  }
})

export default router
