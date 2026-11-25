<template>
  <!-- 采购审批页面 - 管理员审批/拒绝采购申请 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <!-- 申请人姓名搜索 -->
      <el-input
        v-model="queryParams.userName"
        placeholder="请输入申请人姓名"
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
        <el-option label="已入库" :value="3" />
      </el-select>
      <!-- 搜索和重置按钮 -->
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格卡片 -->
    <div class="table-card">
      <!-- 表格头部：仅标题，无新增按钮（审批页面） -->
      <div class="table-header">
        <span class="table-title">采购审批列表</span>
      </div>

      <!-- 采购审批记录表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="userName" label="申请人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="supplyName" label="物品名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="purchaseCount" label="采购数量" min-width="100" align="center" />
        <!-- 单价列：保留两位小数 -->
        <el-table-column prop="purchasePrice" label="单价（元）" min-width="110" align="center">
          <template #default="{ row }">
            {{ row.purchasePrice != null ? Number(row.purchasePrice).toFixed(2) : '--' }}
          </template>
        </el-table-column>
        <!-- 总价列 -->
        <el-table-column prop="totalAmount" label="总价（元）" min-width="110" align="center">
          <template #default="{ row }">
            {{ row.totalAmount != null ? Number(row.totalAmount).toFixed(2) : '--' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="采购理由" min-width="150" show-overflow-tooltip />
        <!-- 状态列：不同状态对应不同颜色标签 -->
        <el-table-column prop="status" label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审批</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 2" type="danger">已驳回</el-tag>
            <el-tag v-else-if="row.status === 3" type="info">已入库</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" align="center">
          <template #default="{ row }">
            <!-- 自己提交的采购不能自审自入库 -->
            <template v-if="row.userId === loginUser.id">
              <el-tag type="info" size="small">不能处理自己的采购</el-tag>
            </template>
            <template v-else>
              <template v-if="row.status === 0">
                <el-button type="success" link @click="handleApprove(row)">通过</el-button>
                <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
              </template>
              <el-button v-if="row.status === 1" type="primary" link @click="handleStorage(row)">确认入库</el-button>
            </template>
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

    <!-- 审批备注对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" label-width="90px">
        <!-- 审批备注文本域 -->
        <el-form-item label="审批备注">
          <el-input
            v-model="formData.approveRemark"
            type="textarea"
            :rows="3"
            placeholder="请输入审批备注（可选）"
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
 * 采购审批页面
 * 功能：管理员查看所有采购申请，进行通过/拒绝审批操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPurchasePage, approvePurchase, storagePurchase } from '../../api/index.js'
import { formatTime } from '../../utils/date.js'

/* ==================== 当前登录用户 ==================== */
const loginUser = ref({})

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  status: ''
})

/* ==================== 表格数据 ==================== */
const tableData = ref([])       // 表格数据列表
const total = ref(0)            // 数据总条数
const loading = ref(false)      // 表格加载状态

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)   // 对话框显示状态
const dialogTitle = ref('')        // 对话框标题
const submitLoading = ref(false)   // 提交按钮加载状态
const formRef = ref(null)          // 表单引用

/* ==================== 表单数据 ==================== */
const formData = reactive({
  id: '',              // 采购记录ID
  status: '',          // 审批状态：1=通过，2=拒绝
  approveRemark: ''    // 审批备注
})

/* ==================== 当前操作类型 ==================== */
const currentAction = ref('')   // 'approve' 或 'reject'

/**
 * 加载采购审批列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getPurchasePage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载采购审批列表失败', err)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击事件
 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  queryParams.userName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

/**
 * 每页条数变化
 */
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  loadData()
}

/**
 * 当前页码变化
 */
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadData()
}

/**
 * 打开通过审批对话框
 */
const handleApprove = (row) => {
  formData.id = row.id
  currentAction.value = 'approve'
  dialogTitle.value = '审批通过'
  dialogVisible.value = true
}

/**
 * 打开拒绝审批对话框
 */
const handleReject = (row) => {
  formData.id = row.id
  currentAction.value = 'reject'
  dialogTitle.value = '审批拒绝'
  dialogVisible.value = true
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  formData.id = ''
  formData.status = ''
  formData.approveRemark = ''
  currentAction.value = ''
}

/**
 * 提交审批操作（通过或拒绝）
 */
const handleSubmit = async () => {
  try {
    submitLoading.value = true
    // 根据操作类型设置对应状态值
    const status = currentAction.value === 'approve' ? 1 : 2
    await approvePurchase({
      id: formData.id,
      status,
      approveRemark: formData.approveRemark
    })
    ElMessage.success(currentAction.value === 'approve' ? '审批通过成功' : '已拒绝该采购申请')
    dialogVisible.value = false
    loadData()
  } catch (err) {
    console.error('审批操作失败', err)
  } finally {
    submitLoading.value = false
  }
}

const handleStorage = (row) => {
  ElMessageBox.confirm(
    `确定将「${row.supplyName}」(${row.purchaseCount}件) 确认入库吗？入库后库存将自动增加。`,
    '确认入库',
    { confirmButtonText: '确认入库', cancelButtonText: '取消', type: 'info' }
  ).then(async () => {
    try {
      const res = await storagePurchase(row.id)
      if (res.code === 200) {
        ElMessage.success('入库成功，库存已更新')
        loadData()
      } else {
        ElMessage.error(res.msg || '入库失败')
      }
    } catch (err) {
      console.error('入库操作失败', err)
    }
  }).catch(() => {})
}

onMounted(() => {
  // 读取会话存储中的登录用户信息，用于自审拦截
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    loginUser.value = JSON.parse(userStr)
  }
  loadData()
})
</script>

<style scoped>
/* 页面容器 */
.page-container { padding: 0; }
/* 搜索栏样式 */
.search-bar { background: #fff; padding: 18px 20px; border-radius: 8px; margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
/* 表格卡片容器 */
.table-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
/* 表格头部 */
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
/* 表格标题样式 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件容器 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
