<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧：头像区 -->
      <el-col :span="8">
        <div class="profile-card avatar-card">
          <div class="avatar-wrapper">
            <el-avatar :size="120" :src="avatarUrl" class="big-avatar">
              <el-icon :size="50"><UserFilled /></el-icon>
            </el-avatar>
            <el-upload
              class="avatar-upload-btn"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-button size="small" type="primary">更换头像</el-button>
            </el-upload>
          </div>
          <div class="user-meta">
            <h3>{{ profileForm.realName || profileForm.username }}</h3>
            <p>{{ roleName }}</p>
            <p v-if="profileForm.deptName">{{ profileForm.deptName }}</p>
          </div>
        </div>
      </el-col>

      <!-- 右侧：信息表单 -->
      <el-col :span="16">
        <div class="profile-card">
          <div class="card-title">个人信息</div>
          <el-form ref="formRef" :model="profileForm" :rules="formRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="用户名">
              <el-input :model-value="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="11" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { updateUser } from '../api/index.js'

const formRef = ref(null)
const saving = ref(false)
const loginUser = ref({})

const profileForm = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  deptName: ''
})

const formRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

const roleName = computed(() => {
  const roles = loginUser.value.roles || []
  return roles.map(r => r.roleName).join('、') || '普通员工'
})

const avatarUrl = computed(() => profileForm.avatar || '')

function loadUserInfo() {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    const user = JSON.parse(userStr)
    loginUser.value = user
    profileForm.id = user.id
    profileForm.username = user.username
    profileForm.realName = user.realName || ''
    profileForm.phone = user.phone || ''
    profileForm.email = user.email || ''
    profileForm.avatar = user.avatar || ''
    profileForm.deptName = user.deptName || ''
  }
}

function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

async function handleAvatarSuccess(response) {
  if (response.code === 200) {
    profileForm.avatar = response.data
    await saveProfile()
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

async function handleSave() {
  try {
    await formRef.value.validate()
    await saveProfile()
  } catch (e) {
    // validation failed
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const res = await updateUser({
      id: profileForm.id,
      realName: profileForm.realName,
      phone: profileForm.phone,
      email: profileForm.email,
      avatar: profileForm.avatar
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      syncSessionStorage()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    console.error('保存个人信息失败:', e)
  } finally {
    saving.value = false
  }
}

function syncSessionStorage() {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    const user = JSON.parse(userStr)
    user.realName = profileForm.realName
    user.phone = profileForm.phone
    user.email = profileForm.email
    user.avatar = profileForm.avatar
    sessionStorage.setItem('loginUser', JSON.stringify(user))
    window.dispatchEvent(new CustomEvent('userInfoUpdated', { detail: user }))
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  padding: 0;
}
.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}
.avatar-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 24px;
}
.avatar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}
.big-avatar {
  background-color: #1890ff;
  border: 3px solid #e6f0ff;
}
.avatar-upload-btn {
  display: inline-block;
}
.user-meta {
  text-align: center;
  margin-top: 16px;
}
.user-meta h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px;
}
.user-meta p {
  font-size: 13px;
  color: #909399;
  margin: 0 0 4px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  padding-left: 10px;
  border-left: 3px solid #1890ff;
  margin-bottom: 24px;
}
</style>
