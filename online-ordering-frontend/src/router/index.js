/**
 * 路由配置
 * 定义系统所有页面的路由映射关系
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  /* ========== 登录注册 ========== */
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/login/Register.vue')
  },

  /* ========== 管理员后台 ========== */
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'users', name: 'AdminUsers', component: () => import('../views/admin/Users.vue') },
      { path: 'merchants', name: 'AdminMerchants', component: () => import('../views/admin/Merchants.vue') },
      { path: 'orders', name: 'AdminOrders', component: () => import('../views/admin/Orders.vue') },
      { path: 'dishes', name: 'AdminDishes', component: () => import('../views/admin/Dishes.vue') },
      { path: 'reviews', name: 'AdminReviews', component: () => import('../views/admin/Reviews.vue') },
      { path: 'complaints', name: 'AdminComplaints', component: () => import('../views/admin/Complaints.vue') },
      { path: 'announcements', name: 'AdminAnnouncements', component: () => import('../views/admin/Announcements.vue') },
      { path: 'roles', name: 'AdminRoles', component: () => import('../views/admin/Roles.vue') },
      { path: 'menus', name: 'AdminMenus', component: () => import('../views/admin/Menus.vue') },
      { path: 'role-menus', name: 'AdminRoleMenus', component: () => import('../views/admin/RoleMenus.vue') },
      { path: 'profile', name: 'AdminProfile', component: () => import('../views/admin/Profile.vue') }
    ]
  },

  /* ========== 商家后台 ========== */
  {
    path: '/merchant',
    component: () => import('../views/merchant/MerchantLayout.vue'),
    redirect: '/merchant/dashboard',
    children: [
      { path: 'dashboard', name: 'MerchantDashboard', component: () => import('../views/merchant/Dashboard.vue') },
      { path: 'store', name: 'MerchantStore', component: () => import('../views/merchant/Store.vue') },
      { path: 'categories', name: 'MerchantCategories', component: () => import('../views/merchant/Categories.vue') },
      { path: 'dishes', name: 'MerchantDishes', component: () => import('../views/merchant/Dishes.vue') },
      { path: 'orders', name: 'MerchantOrders', component: () => import('../views/merchant/Orders.vue') },
      { path: 'reviews', name: 'MerchantReviews', component: () => import('../views/merchant/Reviews.vue') },
      { path: 'profile', name: 'MerchantProfile', component: () => import('../views/merchant/Profile.vue') }
    ]
  },

  /* ========== 用户前台 ========== */
  {
    path: '/user',
    component: () => import('../views/user/UserLayout.vue'),
    redirect: '/user/home',
    children: [
      { path: 'home', name: 'UserHome', component: () => import('../views/user/Home.vue') },
      { path: 'merchant/:id', name: 'UserMerchantDetail', component: () => import('../views/user/MerchantDetail.vue') },
      { path: 'cart', name: 'UserCart', component: () => import('../views/user/Cart.vue') },
      { path: 'orders', name: 'UserOrders', component: () => import('../views/user/Orders.vue') },
      { path: 'addresses', name: 'UserAddresses', component: () => import('../views/user/Addresses.vue') },
      { path: 'favorites', name: 'UserFavorites', component: () => import('../views/user/Favorites.vue') },
      { path: 'reviews', name: 'UserReviews', component: () => import('../views/user/Reviews.vue') },
      { path: 'complaints', name: 'UserComplaints', component: () => import('../views/user/Complaints.vue') },
      { path: 'profile', name: 'UserProfile', component: () => import('../views/user/Profile.vue') }
    ]
  },

  /* ========== 默认重定向 ========== */
  { path: '/', redirect: '/login' },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫
 * 未登录用户只能访问登录和注册页面
 */
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
