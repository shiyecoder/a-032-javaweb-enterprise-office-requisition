<template>
  <!-- 用户管理页面 -->
  <div class="page-container">
    <!-- 搜索栏区域 -->
    <div class="search-bar">
      <!-- 用户名搜索 -->
      <el-input
        v-model="queryParams.username"
        placeholder="请输入用户名"
        clearable
        style="width: 180px"
        @keyup.enter="handleSearch"
      />
      <!-- 真实姓名搜索 -->
      <el-input
        v-model="queryParams.realName"
        placeholder="请输入姓名"
        clearable
        style="width: 180px"
        @keyup.enter="handleSearch"
      />
      <!-- 部门下拉选择 -->
      <el-select
        v-model="queryParams.deptId"
        placeholder="请选择部门"
        clearable
        style="width: 200px"
      >
        <el-option
          v-for="dept in deptList"
          :key="dept.id"
          :label="dept.deptName"
          :value="dept.id"
        />
      </el-select>
      <!-- 状态下拉选择 -->
      <el-select
        v-model="queryParams.status"
        placeholder="请选择状态"
        clearable
        style="width: 200px"
      >
        <el-option label="正常" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <!-- 搜索按钮 -->
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <!-- 重置按钮 -->
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- 表格卡片区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">用户列表</span>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
      </div>

      <!-- 用户数据表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <!-- 用户名列 -->
        <el-table-column prop="username" label="用户名" show-overflow-tooltip />
        <!-- 真实姓名列 -->
        <el-table-column prop="realName" label="姓名" show-overflow-tooltip />
        <!-- 头像列 -->
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
            <el-avatar
              v-if="row.avatar"
              :src="row.avatar"
              :size="36"
            />
            <el-avatar v-else :size="36">
              {{ (row.realName || row.username || '').charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <!-- 部门名称列 -->
        <el-table-column prop="deptName" label="所属部门" show-overflow-tooltip />
        <!-- 角色名称列 -->
        <el-table-column prop="roleName" label="角色" show-overflow-tooltip />
        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
        <!-- 邮箱列 -->
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <!-- 状态列：通过标签区分正常/禁用 -->
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 编辑按钮 -->
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 重置密码按钮 -->
            <el-button type="warning" link size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <!-- 切换状态按钮 -->
            <el-button
              :type="row.status === 1 ? 'danger' : 'success'"
              link
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <!-- 删除按钮 -->
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-box">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="600px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="90px"
        style="padding: 10px 20px 0"
      >
        <!-- 用户名 -->
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <!-- 真实姓名 -->
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <!-- 密码：仅新增时显示 -->
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <!-- 手机号 -->
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <!-- 邮箱 -->
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <!-- 所属部门下拉 -->
        <el-form-item label="所属部门" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择部门" style="width: 100%">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <!-- 角色下拉 -->
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <!-- 头像上传组件 -->
        <el-form-item label="头像" prop="avatar">
          <el-upload
            class="avatar-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            :headers="uploadHeaders"
          >
            <!-- 已上传头像预览 -->
            <img
              v-if="form.avatar"
              :src="form.avatar"
              class="avatar-preview"
            />
            <!-- 未上传时显示加号图标 -->
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg/png 格式，大小不超过 2MB</div>
        </el-form-item>
        <!-- 状态单选 -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 用户管理页面
 * 功能：用户列表展示、搜索、新增、编辑、删除、重置密码、启用/禁用
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatTime } from '../../utils/date.js'
import {
  getUserList,
  addUser,
  updateUser,
  deleteUser,
  resetPassword,
  getAllDepts,
  getAllRoles
} from '../../api/index.js'

/* ===================== 响应式数据定义 ===================== */

/** 表格数据 */
const tableData = ref([])
/** 数据总条数 */
const total = ref(0)
/** 表格加载状态 */
const loading = ref(false)
/** 提交按钮加载状态 */
const submitLoading = ref(false)
/** 弹窗是否可见 */
const dialogVisible = ref(false)
/** 是否为编辑模式 */
const isEdit = ref(false)
/** 部门列表（用于下拉选择） */
const deptList = ref([])
/** 角色列表（用于下拉选择） */
const roleList = ref([])
/** 表单引用 */
const formRef = ref(null)

/** 查询参数：用于分页和条件搜索 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  realName: '',
  deptId: undefined,
  status: undefined
})

/** 用户表单数据 */
const form = reactive({
  id: undefined,
  username: '',
  realName: '',
  password: '',
  phone: '',
  email: '',
  deptId: undefined,
  roleId: undefined,
  avatar: '',
  status: 1
})

/** 文件上传请求头（携带token） */
const uploadHeaders = { token: sessionStorage.getItem('token') || '' }

/** 表单校验规则 */
const formRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为2-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  deptId: [
    { required: true, message: '请选择所属部门', trigger: 'change' }
  ],
  roleId: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
})

/* ===================== 生命周期 ===================== */

/** 页面初始化：加载用户列表、部门列表、角色列表 */
onMounted(() => {
  loadData()
  loadDeptList()
  loadRoleList()
})

/* ===================== 数据加载方法 ===================== */

/** 加载用户列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    // 后端返回分页数据: { list, total } 或 { records, total }
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('获取用户列表失败:', err)
  } finally {
    loading.value = false
  }
}

/** 加载部门下拉列表 */
async function loadDeptList() {
  try {
    const res = await getAllDepts()
    deptList.value = res.data || []
  } catch (err) {
    console.error('获取部门列表失败:', err)
  }
}

/** 加载角色下拉列表 */
async function loadRoleList() {
  try {
    const res = await getAllRoles()
    roleList.value = res.data || []
  } catch (err) {
    console.error('获取角色列表失败:', err)
  }
}

/* ===================== 搜索与重置 ===================== */

/** 搜索：重置页码后加载数据 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件并重新加载 */
function handleReset() {
  queryParams.username = ''
  queryParams.realName = ''
  queryParams.deptId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

/* ===================== 新增 / 编辑操作 ===================== */

/** 打开新增用户弹窗 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 打开编辑用户弹窗，回填表单数据 */
function handleEdit(row) {
  isEdit.value = true
  // 后端返回 roleIds 列表，这里取第一个作为单选 roleId
  const firstRoleId = (row.roleIds && row.roleIds.length > 0) ? row.roleIds[0] : (row.roleId || undefined)
  // 将行数据回填到表单
  Object.assign(form, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    password: '',
    phone: row.phone || '',
    email: row.email || '',
    deptId: row.deptId,
    roleId: firstRoleId,
    avatar: row.avatar || '',
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
async function handleSubmit() {
  // 先进行表单校验
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    // 后端 SysUser 实体使用 roleIds (List<Long>)，需要将单选 roleId 转换为数组
    // 避免 Jackson 遇到未知字段 roleId 报 400 错误
    const { roleId, ...rest } = form
    const payload = { ...rest, roleIds: roleId ? [roleId] : [] }
    if (isEdit.value) {
      // 编辑模式：密码为空不提交，避免覆盖
      delete payload.password
      await updateUser(payload)
      ElMessage.success('修改成功')
    } else {
      // 新增模式：调用新增接口
      await addUser(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData() // 刷新列表
  } catch (err) {
    console.error('操作失败:', err)
  } finally {
    submitLoading.value = false
  }
}

/** 弹窗关闭时重置表单 */
function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: undefined,
    username: '',
    realName: '',
    password: '',
    phone: '',
    email: '',
    deptId: undefined,
    roleId: undefined,
    avatar: '',
    status: 1
  })
}

/* ===================== 重置密码 ===================== */

/** 重置用户密码 */
function handleResetPwd(row) {
  ElMessageBox.confirm(
    `确定要重置用户 "${row.realName || row.username}" 的密码吗？`,
    '提示',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await resetPassword(row.id)
      ElMessage.success('密码重置成功，新密码为 123456')
    } catch (err) {
      console.error('重置密码失败:', err)
    }
  }).catch(() => {})
}

/* ===================== 启用/禁用状态切换 ===================== */

/** 切换用户启用/禁用状态 */
function handleToggleStatus(row) {
  const action = row.status === 1 ? '停用' : '启用'
  ElMessageBox.confirm(
    `确定要${action}用户 "${row.realName || row.username}" 吗？`,
    '提示',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      // 切换状态：0 -> 1 或 1 -> 0
      await updateUser({ id: row.id, status: row.status === 1 ? 0 : 1 })
      ElMessage.success(`${action}成功`)
      loadData() // 刷新列表
    } catch (err) {
      console.error('切换状态失败:', err)
    }
  }).catch(() => {})
}

/* ===================== 删除操作 ===================== */

/** 删除用户 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.realName || row.username}" 吗？删除后不可恢复！`,
    '警告',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      loadData() // 刷新列表
    } catch (err) {
      console.error('删除用户失败:', err)
    }
  }).catch(() => {})
}

/* ===================== 头像上传相关 ===================== */

/** 头像上传成功回调：将服务端返回的文件名写入表单 */
function handleAvatarSuccess(response) {
  if (response.code === 200) {
    form.avatar = response.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

/** 头像上传前校验：格式和大小 */
function beforeAvatarUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('头像只能是 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
  }
  return isImage && isLt2M
}
</script>

<style scoped>
/* ===================== 页面容器 ===================== */
.page-container {
  padding: 0;
}

/* ===================== 搜索栏样式 ===================== */
.search-bar {
  background: #fff;
  padding: 18px 20px;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

/* ===================== 表格卡片样式 ===================== */
.table-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

/* 表格头部：标题与操作按钮 */
.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

/* 表格标题：左边竖线装饰 */
.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  padding-left: 10px;
  border-left: 3px solid #1890ff;
}

/* ===================== 分页容器 ===================== */
.pagination-box {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ===================== 头像上传样式 ===================== */
.avatar-uploader {
  display: inline-block;
}

/* 上传区域边框样式 */
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}

/* 加号图标样式 */
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

/* 头像预览图片 */
.avatar-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  display: block;
}

/* 上传提示文字 */
.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 6px;
}
</style>
