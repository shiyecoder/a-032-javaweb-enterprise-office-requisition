<template>
  <!-- 公告管理页面 -->
  <div class="page-container">
    <!-- 搜索栏：公告标题搜索 -->
    <div class="search-bar">
      <el-input v-model="queryParams.title" placeholder="请输入公告标题" clearable style="width: 220px"
        @keyup.enter="handleSearch" />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">公告列表</span>
        <el-button v-if="canManage" type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
      </div>

      <!-- 公告数据表格，列宽自适应 -->
      <el-table :data="tableData" stripe :header-cell-style="{ background: '#f5f7fa' }" v-loading="loading">
        <el-table-column prop="title" label="公告标题" show-overflow-tooltip />
        <!-- 内容列：超长文本使用 tooltip 展示 -->
        <el-table-column prop="content" label="公告内容" show-overflow-tooltip />
        <!-- 发布人（关联字段） -->
        <el-table-column prop="createUserName" label="发布人" show-overflow-tooltip />
        <!-- 状态列：使用 tag 标签区分草稿/已发布 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else type="success">已发布</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column v-if="canManage" label="操作" width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handlePublish(row)">发布</el-button>
            <el-button v-else type="warning" link @click="handleUnpublish(row)">撤回</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-box">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 公告标题 -->
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入公告标题" />
        </el-form-item>
        <!-- 公告内容：多行文本框 -->
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="formData.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
        <!-- 状态：单选按钮 -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 公告管理页面
 * 功能：公告的增删改查、发布/撤回、分页查询
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAnnouncementPage, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '../api/index.js'
import { formatTime } from '../utils/date.js'

const canManage = computed(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (!userStr) return false
  const user = JSON.parse(userStr)
  const roles = user.roles || []
  return roles.some(r => ['admin'].includes(r.roleKey))
})

/* ====== 查询参数 ====== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '' // 公告标题搜索关键字
})

/* ====== 表格相关状态 ====== */
const tableData = ref([])   // 表格数据列表
const total = ref(0)        // 数据总条数
const loading = ref(false)  // 加载状态

/* ====== 弹窗相关状态 ====== */
const dialogVisible = ref(false) // 弹窗显示控制
const dialogTitle = ref('')      // 弹窗标题
const formRef = ref(null)        // 表单引用

/* ====== 表单数据模型 ====== */
const formData = reactive({
  id: null,
  title: '',
  content: '',
  status: 0
})

/* ====== 表单校验规则 ====== */
const formRules = reactive({
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
})

/**
 * 加载公告分页数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAnnouncementPage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载公告数据失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮事件，重置到第一页
 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件并重新加载
 */
const handleReset = () => {
  queryParams.title = ''
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  formData.id = null
  formData.title = ''
  formData.content = ''
  formData.status = 0
}

/**
 * 打开新增公告弹窗
 */
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增公告'
  dialogVisible.value = true
}

/**
 * 打开编辑公告弹窗，回填数据
 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  dialogTitle.value = '编辑公告'
  dialogVisible.value = true
}

/**
 * 发布公告：将状态更新为已发布（status=1）
 */
const handlePublish = (row) => {
  ElMessageBox.confirm('确定要发布该公告吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    await updateAnnouncement({ ...row, status: 1 })
    ElMessage.success('公告已发布')
    loadData()
  }).catch(() => {})
}

/**
 * 撤回公告：将状态更新为草稿（status=0）
 */
const handleUnpublish = (row) => {
  ElMessageBox.confirm('确定要撤回该公告吗？撤回后将变为草稿状态。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await updateAnnouncement({ ...row, status: 0 })
    ElMessage.success('公告已撤回')
    loadData()
  }).catch(() => {})
}

/**
 * 删除公告
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该公告吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteAnnouncement(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/**
 * 提交表单（新增或编辑）
 */
const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateAnnouncement({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addAnnouncement({ ...formData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交公告数据失败:', error)
  }
}

/* ====== 页面初始化加载 ====== */
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面容器 */
.page-container { padding: 0; }
/* 搜索栏样式 */
.search-bar { background: #fff; padding: 18px 20px; border-radius: 8px; margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
/* 表格卡片区域 */
.table-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
/* 表格头部布局 */
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
/* 表格标题，蓝色左边框 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件右对齐 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
