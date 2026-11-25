import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由配置
 * 定义系统所有页面的路由映射
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('../views/system/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('../views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('../views/system/MenuManage.vue'),
        meta: { title: '菜单管理' }
      },
      // 部门管理
      {
        path: 'department',
        name: 'Department',
        component: () => import('../views/Department.vue'),
        meta: { title: '部门管理' }
      },
      // 用品分类
      {
        path: 'category',
        name: 'Category',
        component: () => import('../views/Category.vue'),
        meta: { title: '用品分类' }
      },
      // 办公用品
      {
        path: 'supply',
        name: 'Supply',
        component: () => import('../views/Supply.vue'),
        meta: { title: '办公用品' }
      },
      // 申领管理
      {
        path: 'apply/mine',
        name: 'ApplyMine',
        component: () => import('../views/apply/ApplyMine.vue'),
        meta: { title: '我的申领' }
      },
      {
        path: 'apply/approve',
        name: 'ApplyApprove',
        component: () => import('../views/apply/ApplyApprove.vue'),
        meta: { title: '申领审批' }
      },
      {
        path: 'apply/record',
        name: 'ApplyRecord',
        component: () => import('../views/apply/ApplyRecord.vue'),
        meta: { title: '申领记录' }
      },
      // 采购管理
      {
        path: 'purchase/apply',
        name: 'PurchaseApply',
        component: () => import('../views/purchase/PurchaseApply.vue'),
        meta: { title: '采购申请' }
      },
      {
        path: 'purchase/approve',
        name: 'PurchaseApprove',
        component: () => import('../views/purchase/PurchaseApprove.vue'),
        meta: { title: '采购审批' }
      },
      // 归还管理
      {
        path: 'return',
        name: 'Return',
        component: () => import('../views/Return.vue'),
        meta: { title: '归还管理' }
      },
      // 公告管理
      {
        path: 'announcement',
        name: 'Announcement',
        component: () => import('../views/Announcement.vue'),
        meta: { title: '公告管理' }
      },
      // 个人信息
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：检查登录状态
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '企业办公用品申领管理系统'

  // 不需要登录的页面
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }

  // 检查是否已登录
  const userStr = sessionStorage.getItem('loginUser')
  if (!userStr) {
    next('/login')
    return
  }

  next()
})

export default router
