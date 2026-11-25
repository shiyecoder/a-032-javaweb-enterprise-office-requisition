<template>
  <div class="login-page">
    <div class="login-card">
      <h2 class="login-title">企业办公用品申领管理系统</h2>
      <p class="login-sub">请登录您的账号</p>

      <el-form ref="formRef" :model="formData" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="formData.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            clearable
          />
        </el-form-item>

        <div class="remember-row">
          <el-checkbox v-model="rememberMe">记住账号</el-checkbox>
        </div>

        <el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <p class="to-register">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </p>

      <div class="quick-fill">
        <span class="quick-label">快速填入：</span>
        <button
          v-for="acc in testAccounts"
          :key="acc.username"
          class="quick-btn"
          @click="fillAccount(acc)"
        >{{ acc.label }}</button>
      </div>
    </div>
    <p class="page-footer">毕业设计作品 &copy; 2025</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api/index.js'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const formData = ref({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const testAccounts = [
  { label: '管理员', username: 'admin', password: '123456' },
  { label: '部门经理', username: 'manager_xz', password: '123456' },
  { label: '仓库管理', username: 'warehouse', password: '123456' },
  { label: '普通员工', username: 'emp_zhang', password: '123456' }
]

function fillAccount(acc) {
  formData.value.username = acc.username
  formData.value.password = acc.password
}

async function handleLogin() {
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await login(formData.value)
    if (res.code === 200) {
      sessionStorage.setItem('loginUser', JSON.stringify(res.data))
      if (rememberMe.value) {
        localStorage.setItem('rememberedUser', formData.value.username)
      } else {
        localStorage.removeItem('rememberedUser')
      }
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.msg || '登录失败')
    }
  } catch (e) {
    if (e !== false) {
      console.error('登录失败:', e)
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const remembered = localStorage.getItem('rememberedUser')
  if (remembered) {
    formData.value.username = remembered
    rememberMe.value = true
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  padding: 20px;
}

.login-card {
  width: 400px;
  max-width: 100%;
  background: #fff;
  border-radius: 8px;
  padding: 40px 36px 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.login-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  text-align: center;
  margin: 0 0 6px;
}

.login-sub {
  font-size: 13px;
  color: #909399;
  text-align: center;
  margin: 0 0 28px;
}

.login-card :deep(.el-input__wrapper) {
  border-radius: 6px;
}

.remember-row {
  margin-bottom: 18px;
}

.submit-btn {
  width: 100%;
  border-radius: 6px;
  font-size: 15px;
  letter-spacing: 6px;
}

.to-register {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin: 14px 0 0;
}
.to-register a {
  color: #409eff;
  text-decoration: none;
}
.to-register a:hover {
  text-decoration: underline;
}

.quick-fill {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.quick-label {
  font-size: 12px;
  color: #b0b0b0;
}
.quick-btn {
  font-size: 12px;
  color: #606266;
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 3px 10px;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}
.quick-btn:hover {
  background: #ecf5ff;
  border-color: #b3d8ff;
  color: #409eff;
}

.page-footer {
  margin-top: 32px;
  font-size: 12px;
  color: #c0c4cc;
}
</style>
