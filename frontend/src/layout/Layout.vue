<template>
  <!-- 主布局容器 -->
  <el-container class="layout-container">
    <!-- 左侧菜单栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <!-- 系统Logo -->
      <div class="logo-area">
        <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 40 40'%3E%3Crect width='40' height='40' rx='8' fill='%231890ff'/%3E%3Cpath d='M10 28V14l10-6 10 6v14l-10 6z' fill='none' stroke='white' stroke-width='2'/%3E%3Cpath d='M15 22h10M15 18h10' stroke='white' stroke-width='1.5' stroke-linecap='round'/%3E%3C/svg%3E" class="logo-img" alt="logo" />
        <span v-show="!isCollapse" class="logo-text">办公用品管理</span>
      </div>

      <!-- 导航菜单 -->
      <el-scrollbar class="menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          @select="handleMenuSelect"
        >
          <!-- 首页 -->
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>

          <!-- 根据菜单权限动态渲染 -->
          <template v-for="menu in filteredMenuList" :key="menu.id">
            <!-- 有子菜单的情况 -->
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="'sub-' + menu.id">
              <template #title>
                <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="getIcon(child.icon)" /></el-icon>
                <template #title>{{ child.menuName }}</template>
              </el-menu-item>
            </el-sub-menu>

            <!-- 没有子菜单的情况 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <template #title>{{ menu.menuName }}</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container class="main-container">
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 折叠按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title && $route.path !== '/dashboard'">
              {{ $route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 当前时间显示 -->
          <span class="current-time">{{ currentTime }}</span>
          <!-- 用户信息下拉 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ loginUser.realName || loginUser.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="pwdDialogVisible" title="修改密码" width="420px" :close-on-click-modal="false">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
/**
 * Layout 主布局组件
 * 包含侧边栏菜单、顶部导航栏和主内容区域
 */
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled, Fold, Expand, UserFilled, ArrowDown,
  User, Lock, SwitchButton, Setting, Menu as MenuIcon,
  OfficeBuilding, Grid, ShoppingCart, Document, DocumentChecked,
  List, ShoppingCartFull, RefreshRight, Notification, DataAnalysis,
  Goods, Box, Files, FolderOpened, Management, Stamp, EditPen, View,
  Bell, Notebook, DocumentAdd, RefreshLeft
} from '@element-plus/icons-vue'
import { getUserMenuTree } from '../api/index.js'
import { logout, changePwd } from '../api/index.js'
import { formatTime } from '../utils/date.js'

const route = useRoute()
const router = useRouter()

// 菜单折叠状态
const isCollapse = ref(false)
// 菜单数据
const menuList = ref([])
// 当前登录用户
const loginUser = ref({})
// 当前时间
const currentTime = ref('')
let timeTimer = null

// 修改密码
const pwdDialogVisible = ref(false)
const pwdFormRef = ref(null)
const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码校验规则
const validateConfirmPass = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPass, trigger: 'blur' }
  ]
}

const filteredMenuList = computed(() => {
  return menuList.value.filter(m => m.path !== '/dashboard')
})

const activeMenu = computed(() => route.path)

// 用户头像
const userAvatar = computed(() => {
  if (loginUser.value.avatar) {
    return loginUser.value.avatar
  }
  return ''
})

// 图标映射
const iconMap = {
  'Setting': Setting,
  'User': User,
  'Menu': MenuIcon,
  'OfficeBuilding': OfficeBuilding,
  'Grid': Grid,
  'ShoppingCart': ShoppingCart,
  'Document': Document,
  'DocumentChecked': DocumentChecked,
  'List': List,
  'ShoppingCartFull': ShoppingCartFull,
  'RefreshRight': RefreshRight,
  'Notification': Notification,
  'DataAnalysis': DataAnalysis,
  'Goods': Goods,
  'Box': Box,
  'Files': Files,
  'FolderOpened': FolderOpened,
  'Management': Management,
  'Stamp': Stamp,
  'EditPen': EditPen,
  'View': View,
  'Lock': Lock,
  'HomeFilled': HomeFilled,
  'Bell': Bell,
  'Notebook': Notebook,
  'DocumentAdd': DocumentAdd,
  'RefreshLeft': RefreshLeft
}

/** 获取图标组件 */
function getIcon(iconName) {
  return iconMap[iconName] || Document
}

/** 菜单选中时手动导航 */
function handleMenuSelect(index) {
  if (index && !index.startsWith('sub-') && index !== route.path) {
    router.push(index)
  }
}

/** 切换菜单折叠 */
function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

/** 加载用户菜单 */
async function loadMenus() {
  try {
    const res = await getUserMenuTree()
    if (res.code === 200) {
      menuList.value = res.data || []
    }
  } catch (e) {
    console.error('加载菜单失败:', e)
  }
}

/** 更新当前时间 */
function updateTime() {
  currentTime.value = formatTime(new Date())
}

/** 处理下拉菜单命令 */
function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'password':
      pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
      pwdDialogVisible.value = true
      break
    case 'logout':
      handleLogout()
      break
  }
}

/** 提交密码修改 */
async function submitPassword() {
  try {
    await pwdFormRef.value.validate()
    const res = await changePwd({
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      pwdDialogVisible.value = false
      sessionStorage.removeItem('loginUser')
      router.push('/login')
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  } catch (e) {
    if (e !== false) {
      console.error('修改密码失败:', e)
    }
  }
}

/** 退出登录 */
async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await logout()
    sessionStorage.removeItem('loginUser')
    router.push('/login')
    ElMessage.success('已退出登录')
  } catch (e) {
    // 用户取消操作
  }
}

function onUserInfoUpdated(e) {
  loginUser.value = e.detail
}

onMounted(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    loginUser.value = JSON.parse(userStr)
  }
  loadMenus()
  updateTime()
  timeTimer = setInterval(updateTime, 1000)
  window.addEventListener('userInfoUpdated', onUserInfoUpdated)
})

onBeforeUnmount(() => {
  if (timeTimer) {
    clearInterval(timeTimer)
  }
  window.removeEventListener('userInfoUpdated', onUserInfoUpdated)
})
</script>

<style scoped>
/* 主布局容器 */
.layout-container {
  height: 100vh;
  overflow: hidden;
}

/* 左侧边栏 */
.layout-aside {
  background-color: #304156;
  transition: width 0.28s ease;
  overflow: hidden;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
}

/* Logo区域 */
.logo-area {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 12px;
  background-color: #263445;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  flex-shrink: 0;
}
.logo-img {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
}
.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  margin-left: 10px;
  white-space: nowrap;
  letter-spacing: 1px;
}

/* 菜单滚动区 */
.menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* 菜单样式覆盖 */
.layout-aside :deep(.el-menu) {
  border-right: none;
}
.layout-aside :deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
}
.layout-aside :deep(.el-menu-item:hover),
.layout-aside :deep(.el-sub-menu__title:hover) {
  background-color: #263445 !important;
}
.layout-aside :deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: #fff !important;
  border-right: 3px solid #409EFF;
}

/* 右侧主容器 */
.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #f0f2f5;
}

/* 顶部导航 */
.layout-header {
  height: 56px !important;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}
.collapse-btn:hover {
  color: #1890ff;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.current-time {
  color: #909399;
  font-size: 13px;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.2s;
}
.user-info:hover {
  background-color: #f5f7fa;
}
.user-avatar {
  background-color: #1890ff;
}
.user-name {
  margin-left: 8px;
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.dropdown-icon {
  margin-left: 4px;
  font-size: 12px;
  color: #909399;
}

/* 主内容区 */
.layout-main {
  padding: 16px;
  overflow-y: auto;
  background-color: #f0f2f5;
}

</style>
