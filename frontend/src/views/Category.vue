<template>
  <!-- 用品分类管理页面 -->
  <div class="page-container">
    <!-- 搜索栏：分类名称搜索 -->
    <div class="search-bar">
      <el-input v-model="queryParams.categoryName" placeholder="请输入分类名称" clearable style="width: 220px"
        @keyup.enter="handleSearch" />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">用品分类列表</span>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
      </div>

      <!-- 分类数据表格，列宽自适应 -->
      <el-table :data="tableData" stripe :header-cell-style="{ background: '#f5f7fa' }" v-loading="loading">
        <el-table-column prop="categoryName" label="分类名称" show-overflow-tooltip />
        <el-table-column prop="remark" label="描述" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" />
        <!-- 状态列：使用 tag 标签区分正常/停用 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 分类名称 -->
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <!-- 描述 -->
        <el-form-item label="描述" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
        <!-- 排序号 -->
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="9999" controls-position="right" />
        </el-form-item>
        <!-- 状态：单选按钮 -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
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
 * 用品分类管理页面
 * 功能：分类的增删改查、分页查询
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryPage, addCategory, updateCategory, deleteCategory } from '../api/index.js'
import { formatTime } from '../utils/date.js'

/* ====== 查询参数 ====== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  categoryName: '' // 分类名称搜索关键字
})

/* ====== 表格相关状态 ====== */
const tableData = ref([])   // 表格数据列表
const total = ref(0)        // 数据总条数
const loading = ref(false)  // 表格加载状态

/* ====== 弹窗相关状态 ====== */
const dialogVisible = ref(false) // 弹窗是否可见
const dialogTitle = ref('')      // 弹窗标题（新增/编辑）
const formRef = ref(null)        // 表单DOM引用

/* ====== 表单数据模型 ====== */
const formData = reactive({
  id: null,
  categoryName: '',
  remark: '',
  sortOrder: 0,
  status: 1
})

/* ====== 表单校验规则 ====== */
const formRules = reactive({
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
})

/**
 * 加载分类分页数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategoryPage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载分类数据失败:', error)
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
 * 重置搜索条件并刷新数据
 */
const handleReset = () => {
  queryParams.categoryName = ''
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置表单为初始状态
 */
const resetForm = () => {
  formData.id = null
  formData.categoryName = ''
  formData.remark = ''
  formData.sortOrder = 0
  formData.status = 1
}

/**
 * 打开新增弹窗
 */
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增分类'
  dialogVisible.value = true
}

/**
 * 打开编辑弹窗，回填已有数据
 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  dialogTitle.value = '编辑分类'
  dialogVisible.value = true
}

/**
 * 删除分类记录
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该分类吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/**
 * 提交表单数据（新增或修改）
 */
const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateCategory({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addCategory({ ...formData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交分类数据失败:', error)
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
/* 表格标题样式，蓝色左边框 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件，右对齐 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
