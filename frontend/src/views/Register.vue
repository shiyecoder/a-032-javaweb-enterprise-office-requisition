<template>
  <div class="register-page">
    <div class="register-card">
      <h2 class="register-title">创建账号</h2>
      <p class="register-sub">填写以下信息完成注册</p>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        @keyup.enter="handleRegister"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="3-20位字母或数字"
            :prefix-icon="User"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input
            v-model="formData.realName"
            placeholder="请输入真实姓名"
            :prefix-icon="UserFilled"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item label="所属部门" prop="deptId">
          <el-select
            v-model="formData.deptId"
            placeholder="请选择"
            size="large"
            style="width: 100%"
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>

        <div class="pwd-row">
          <el-form-item label="密码" prop="password" class="pwd-col">
            <el-input
              v-model="formData.password"
              type="password"
              placeholder="至少6位"
              :prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword" class="pwd-col">
            <el-input
              v-model="formData.confirmPassword"
              type="password"
              placeholder="再次输入"
              :prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
        </div>

        <el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            size="large"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <p class="to-login">
        已有账号？<router-link to="/login">返回登录</router-link>
      </p>
    </div>
    <p class="page-footer">毕业设计作品 &copy; 2025</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Lock } from '@element-plus/icons-vue'
import { register, getDeptList } from '../api/index.js'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const deptList = ref([])

const formData = ref({
  username: '',
  realName: '',
  // 与后端 SysUser 实体字段保持一致，避免 Jackson 未知字段错误
  deptId: null,
  password: '',
  confirmPassword: ''
})

const validateConfirmPass = (rule, value, callback) => {
  if (value !== formData.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度为3-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  departmentId: [
    { required: true, message: '请选择所属部门', trigger: 'change' }
  ],
  deptId: [
    { required: true, message: '请选择所属部门', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPass, trigger: 'blur' }
  ]
}

async function loadDepts() {
  try {
    // /api/department/list 返回的是分页结果 PageResult，需要从 rows/list 中取出数据
    // 同时传一个较大的 pageSize 保证一次性拿到所有部门
    const res = await getDeptList({ pageNum: 1, pageSize: 1000 })
    if (res.code === 200) {
      const data = res.data
      // 兼容多种返回结构：分页对象 / 数组 / null
      if (Array.isArray(data)) {
        deptList.value = data
      } else if (data && (data.rows || data.list)) {
        deptList.value = data.rows || data.list || []
      } else {
        deptList.value = []
      }
    }
  } catch (e) {
    console.error('加载部门失败:', e)
  }
}

async function handleRegister() {
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await register({
      username: formData.value.username,
      realName: formData.value.realName,
      // 后端 SysUser 实体使用 deptId，不能传 departmentId（否则 Jackson 会报未知字段错误）
      deptId: formData.value.deptId,
      password: formData.value.password
    })
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.msg || '注册失败')
    }
  } catch (e) {
    if (e !== false) {
      console.error('注册失败:', e)
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDepts()
})
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  padding: 20px;
}

.register-card {
  width: 460px;
  max-width: 100%;
  background: #fff;
  border-radius: 8px;
  padding: 36px 36px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.register-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  text-align: center;
  margin: 0 0 6px;
}

.register-sub {
  font-size: 13px;
  color: #909399;
  text-align: center;
  margin: 0 0 24px;
}

.register-card :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
  padding-bottom: 4px;
  font-size: 13px;
}

.register-card :deep(.el-input__wrapper) {
  border-radius: 6px;
}

.pwd-row {
  display: flex;
  gap: 16px;
}
.pwd-col {
  flex: 1;
  min-width: 0;
}

.submit-btn {
  width: 100%;
  border-radius: 6px;
  font-size: 15px;
  letter-spacing: 6px;
  margin-top: 4px;
}

.to-login {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin: 14px 0 0;
}
.to-login a {
  color: #409eff;
  text-decoration: none;
}
.to-login a:hover {
  text-decoration: underline;
}

.page-footer {
  margin-top: 32px;
  font-size: 12px;
  color: #c0c4cc;
}

@media (max-width: 500px) {
  .register-card {
    padding: 28px 20px 24px;
  }
  .pwd-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
