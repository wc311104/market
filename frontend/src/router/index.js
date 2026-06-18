import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/modules/user'

const routes = [
  {
    path: '/',
    component: () => import('../views/front/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('../views/front/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'products',
        name: 'ProductList',
        component: () => import('../views/front/ProductList.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'product/:id',
        name: 'ProductDetail',
        component: () => import('../views/front/ProductDetail.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: 'cart',
        name: 'Cart',
        component: () => import('../views/front/Cart.vue'),
        meta: { title: '购物车', requiresAuth: true }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('../views/front/Order.vue'),
        meta: { title: '订单', requiresAuth: true }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('../views/front/UserCenter.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'ai',
        name: 'AI',
        component: () => import('../views/front/AiAssistant.vue'),
        meta: { title: 'AI助手', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },

  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'products',
        name: 'ProductManage',
        component: () => import('../views/admin/ProductManage.vue'),
        meta: { title: '商品管理' }
      },
      {
        path: 'merchants',
        name: 'MerchantManage',
        component: () => import('../views/admin/MerchantManage.vue'),
        meta: { title: '商家管理' }
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('../views/admin/CategoryManage.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('../views/admin/OrderManage.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'aftersales',
        name: 'AfterSaleManage',
        component: () => import('../views/admin/AfterSaleManage.vue'),
        meta: { title: '售后管理' }
      },
      {
        path: 'reviews',
        name: 'ReviewManage',
        component: () => import('../views/admin/ReviewManage.vue'),
        meta: { title: '评价管理' }
      },
      {
        path: 'coupons',
        name: 'CouponManage',
        component: () => import('../views/admin/CouponManage.vue'),
        meta: { title: '优惠券管理' }
      },
      {
        path: 'roles',
        name: 'RoleManage',
        component: () => import('../views/admin/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/admin/Statistics.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'logs',
        name: 'LogManage',
        component: () => import('../views/admin/LogManage.vue'),
        meta: { title: '操作日志' }
      },
      {
        path: 'settings',
        name: 'SettingsManage',
        component: () => import('../views/admin/SettingsManage.vue'),
        meta: { title: '系统设置' }
      },
      {
        path: 'customer-service',
        name: 'CustomerService',
        component: () => import('../views/admin/CustomerService.vue'),
        meta: { title: '在线客服' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - AI智能商城` : 'AI智能商城'

  const userStore = useUserStore()
  const token = userStore.token

  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
