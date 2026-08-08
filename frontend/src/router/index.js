import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/home/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/product',
    name: 'product',
    component: () => import('@/views/product/ProductList.vue'),
    meta: { title: '商品' }
  },
  {
    path: '/category/:id',
    name: 'category',
    component: () => import('@/views/product/ProductList.vue'),
    meta: { title: '分类商品' }
  },
  {
    path: '/product/:id',
    name: 'productDetail',
    component: () => import('@/views/product/ProductDetail.vue'),
    meta: { title: '商品详情' }
  },
  {
    path: '/ai',
    name: 'ai',
    component: () => import('@/views/ai/AiGuide.vue'),
    meta: { title: 'AI导购' }
  },
  {
    path: '/user',
    name: 'user',
    component: () => import('@/views/user/UserCenter.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/cart',
    name: 'cart',
    component: () => import('@/views/cart/Cart.vue'),
    meta: { title: '购物车', requiresAuth: true }
  },
  {
    path: '/checkout',
    name: 'checkout',
    component: () => import('@/views/order/Checkout.vue'),
    meta: { title: '订单确认', requiresAuth: true }
  },
  {
    path: '/pay/success',
    name: 'paySuccess',
    component: () => import('@/views/order/PaySuccess.vue'),
    meta: { title: '支付成功', requiresAuth: true }
  },
  {
    path: '/order',
    name: 'orderList',
    component: () => import('@/views/order/OrderList.vue'),
    meta: { title: '我的订单', requiresAuth: true }
  },
  {
    path: '/order/:orderNo',
    name: 'orderDetail',
    component: () => import('@/views/order/OrderDetail.vue'),
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', hideLayout: true, guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', hideLayout: true, guestOnly: true }
  },
  {
    path: '/admin/login',
    name: 'adminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '管理登录', hideLayout: true }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAdmin: true },
    children: [
      { path: 'dashboard', name: 'adminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '数据统计' } },
      { path: 'product', name: 'adminProduct', component: () => import('@/views/admin/ProductAdmin.vue'), meta: { title: '商品管理' } },
      { path: 'category', name: 'adminCategory', component: () => import('@/views/admin/CategoryAdmin.vue'), meta: { title: '分类管理' } },
      { path: 'brand', name: 'adminBrand', component: () => import('@/views/admin/BrandAdmin.vue'), meta: { title: '品牌管理' } },
      { path: 'order', name: 'adminOrder', component: () => import('@/views/admin/OrderAdmin.vue'), meta: { title: '订单管理' } },
      { path: 'user', name: 'adminUser', component: () => import('@/views/admin/UserAdmin.vue'), meta: { title: '用户管理' } },
      { path: 'prompt', name: 'adminPrompt', component: () => import('@/views/admin/PromptAdmin.vue'), meta: { title: 'AI Prompt' } },
      { path: 'model', name: 'adminModel', component: () => import('@/views/admin/ModelAdmin.vue'), meta: { title: 'AI Model' } },
      { path: 'notice', name: 'adminNotice', component: () => import('@/views/admin/NoticeAdmin.vue'), meta: { title: '公告管理' } },
      { path: 'banner', name: 'adminBanner', component: () => import('@/views/admin/BannerAdmin.vue'), meta: { title: 'Banner' } },
      { path: 'permission', name: 'adminPermission', component: () => import('@/views/admin/PermissionAdmin.vue'), meta: { title: '权限管理' } },
      { path: 'admin-user', name: 'adminAdminUser', component: () => import('@/views/admin/AdminUserAdmin.vue'), meta: { title: '管理员' } },
      { path: 'log', name: 'adminLog', component: () => import('@/views/admin/LogAdmin.vue'), meta: { title: '日志' } }
    ]
  },
  {
    path: '/404',
    name: 'notFound',
    component: () => import('@/views/error/NotFound.vue'),
    meta: { title: '404' }
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('@/views/error/Forbidden.vue'),
    meta: { title: '403' }
  },
  {
    path: '/500',
    name: 'serverError',
    component: () => import('@/views/error/ServerError.vue'),
    meta: { title: '500' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - smart-mall` : 'smart-mall 商城'
  const token = localStorage.getItem('token')
  const adminToken = localStorage.getItem('adminToken')
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.matched.some((record) => record.meta.requiresAdmin) && !adminToken) {
    return { path: '/admin/login' }
  }
  if (to.meta.guestOnly && token) {
    return { path: '/' }
  }
  return true
})

export default router
