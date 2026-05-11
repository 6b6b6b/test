import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/products/list',
    children: [
      {
        path: 'products/list',
        name: 'ProductList',
        component: () => import('@/views/product/ProductList.vue')
      },
      {
        path: 'products/create',
        name: 'ProductCreate',
        component: () => import('@/views/product/ProductForm.vue')
      },
      {
        path: 'products/:id/edit',
        name: 'ProductEdit',
        component: () => import('@/views/product/ProductForm.vue'),
        props: true
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/product/CategoryManage.vue')
      },
      {
        path: 'promotions/list',
        name: 'PromotionList',
        component: () => import('@/views/promotion/PromotionList.vue')
      },
      {
        path: 'promotions/create',
        name: 'PromotionCreate',
        component: () => import('@/views/promotion/PromotionForm.vue')
      },
      {
        path: 'promotions/:id/edit',
        name: 'PromotionEdit',
        component: () => import('@/views/promotion/PromotionForm.vue'),
        props: true
      },
      {
        path: 'coupons',
        name: 'CouponList',
        component: () => import('@/views/promotion/CouponList.vue')
      },
      {
        path: 'coupons/create',
        name: 'CouponCreate',
        component: () => import('@/views/promotion/CouponForm.vue')
      },
      {
        path: 'coupons/:id/edit',
        name: 'CouponEdit',
        component: () => import('@/views/promotion/CouponForm.vue'),
        props: true
      },
      {
        path: 'packages/list',
        name: 'PackageList',
        component: () => import('@/views/package/PackageList.vue')
      },
      {
        path: 'packages/create',
        name: 'PackageCreate',
        component: () => import('@/views/package/PackageForm.vue')
      },
      {
        path: 'packages/:id/edit',
        name: 'PackageEdit',
        component: () => import('@/views/package/PackageForm.vue'),
        props: true
      },
      {
        path: 'revenue/dashboard',
        name: 'RevenueDashboard',
        component: () => import('@/views/revenue/RevenueDashboard.vue')
      },
      {
        path: 'revenue/records',
        name: 'RevenueRecords',
        component: () => import('@/views/revenue/RevenueRecords.vue')
      },
      {
        path: 'revenue/summary',
        name: 'RevenueSummary',
        component: () => import('@/views/revenue/RevenueSummary.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (!to.meta.noAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
