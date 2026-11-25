<template>
  <!-- 我的申领页面 - 用户提交和查看自己的申领记录 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <!-- 物品名称搜索 -->
      <el-input
        v-model="queryParams.supplyName"
        placeholder="请输入物品名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <!-- 状态筛选下拉框 -->
      <el-select
        v-model="queryParams.status"
        placeholder="请选择状态"
        clearable
        style="width: 200px"
      >
        <el-option label="待审批" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
        <el-option label="已发放" :value="3" />
        <el-option label="已撤销" :value="4" />
      </el-select>
      <!-- 搜索和重置按钮 -->
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格卡片 -->
    <div class="table-card">
      <!-- 表格头部：标题和新增按钮 -->
      <div class="table-header">
        <span class="table-title">我的申领列表</span>
        <el-button type="primary" @click="handleAdd">新增申领</el-button>
      </div>

      <!-- 申领记录表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="supplyName" label="物品名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="applyCount" label="申领数量" min-width="100" align="center" />
        <el-table-column prop="applyReason" label="申领理由" min-width="150" show-overflow-tooltip />
        <!-- 状态列：根据不同状态显示不同颜色标签 -->
        <el-table-column prop="status" label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审批</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 2" type="danger">已驳回</el-tag>
            <el-tag v-else-if="row.status === 3" type="info">已发放</el-tag>
            <el-tag v-else-if="row.status === 4" type="info">已撤销</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveUserName" label="审批人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="approveRemark" label="审批备注" min-width="150" show-overflow-tooltip />
        <!-- 创建时间列：使用formatTime格式化 -->
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列：仅待审批状态可删除 -->
        <el-table-column label="操作" min-width="100" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="handleDelete(row)"
            >删除</el-button>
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
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 新增申领对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="新增申领"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 物品选择下拉框 -->
        <el-form-item label="选择物品" prop="supplyId">
          <el-select
            v-model="formData.supplyId"
            placeholder="请选择物品"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in supplyList"
              :key="item.id"
              :label="item.supplyName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <!-- 申领数量输入 -->
        <el-form-item label="申领数量" prop="applyCount">
          <el-input-number v-model="formData.applyCount" :min="1" style="width: 100%" />
        </el-form-item>
        <!-- 申领理由文本域 -->
        <el-form-item label="申领理由" prop="applyReason">
          <el-input
            v-model="formData.applyReason"
            type="textarea"
            :rows="3"
            placeholder="请输入申领理由"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 我的申领页面
 * 功能：用户提交办公用品申领申请，查看自己的申领记录，删除待审批的申领
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyApplyPage, addApply, deleteApply, getAllSupplies } from '../../api/index.js'
import { formatTime } from '../../utils/date.js'

/* ==================== 当前登录用户 ==================== */
const loginUser = ref({})

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  supplyName: '',
  status: ''
})

/* ==================== 表格数据 ==================== */
const tableData = ref([])       // 表格数据列表
const total = ref(0)            // 数据总条数
const loading = ref(false)      // 表格加载状态

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)   // 对话框显示状态
const submitLoading = ref(false)   // 提交按钮加载状态
const formRef = ref(null)          // 表单引用

/* ==================== 表单数据 ==================== */
const formData = reactive({
  supplyId: '',       // 物品ID
  applyCount: 1,     // 申领数量
  applyReason: ''    // 申领理由
})

/* ==================== 表单校验规则 ==================== */
const formRules = {
  supplyId: [{ required: true, message: '请选择物品', trigger: 'change' }],
  applyCount: [{ required: true, message: '请输入申领数量', trigger: 'blur' }],
  applyReason: [{ required: true, message: '请输入申领理由', trigger: 'blur' }]
}

/* ==================== 物品列表（下拉框数据源） ==================== */
const supplyList = ref([])

/**
 * 加载物品列表，用于新增申领时选择物品
 */
const loadSupplyList = async () => {
  try {
    const res = await getAllSupplies()
    supplyList.value = res.data || []
  } catch (err) {
    console.error('加载物品列表失败', err)
  }
}

/**
 * 加载我的申领列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams, userId: loginUser.value.id }
    const res = await getMyApplyPage(params)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载申领列表失败', err)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击事件，重置页码后重新加载
 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  queryParams.supplyName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

/**
 * 每页条数变化事件
 */
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  loadData()
}

/**
 * 当前页码变化事件
 */
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadData()
}

/**
 * 打开新增申领对话框
 */
const handleAdd = () => {
  dialogVisible.value = true
}

/**
 * 重置表单数据（对话框关闭时调用）
 */
const resetForm = () => {
  formData.supplyId = ''
  formData.applyCount = 1
  formData.applyReason = ''
  formRef.value?.resetFields()
}

/**
 * 提交新增申领表单
 */
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    await addApply(formData)
    ElMessage.success('申领提交成功')
    dialogVisible.value = false
    loadData()
  } catch (err) {
    if (err !== false) {
      console.error('提交申领失败', err)
    }
  } finally {
    submitLoading.value = false
  }
}

/**
 * 删除申领记录（仅待审批状态可删除）
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该申领记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteApply(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      console.error('删除失败', err)
    }
  }).catch(() => {})
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    loginUser.value = JSON.parse(userStr)
  }
  loadData()
  loadSupplyList()
})
</script>

<style scoped>
/* 页面容器 */
.page-container { padding: 0; }
/* 搜索栏样式 */
.search-bar { background: #fff; padding: 18px 20px; border-radius: 8px; margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
/* 表格卡片容器 */
.table-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
/* 表格头部：标题与操作按钮 */
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
/* 表格标题样式：左侧蓝色竖线 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件容器 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
