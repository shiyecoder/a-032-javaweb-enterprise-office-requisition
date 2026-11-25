<template>
  <!-- 申领记录页面 - 查看所有申领记录（只读） -->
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
      <!-- 表格头部：仅标题，无新增按钮（只读页面） -->
      <div class="table-header">
        <span class="table-title">申领记录列表</span>
      </div>

      <!-- 申领记录表格（只读，无操作列） -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="userName" label="申请人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="deptName" label="所属部门" min-width="120" show-overflow-tooltip />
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
  </div>
</template>

<script setup>
/**
 * 申领记录页面
 * 功能：查看系统中所有的申领记录，支持按申请人、物品名称、状态筛选
 * 本页面为只读页面，不包含任何修改操作
 */
import { ref, reactive, onMounted } from 'vue'
import { getApplyPage } from '../../api/index.js'
import { formatTime } from '../../utils/date.js'

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  supplyName: '',
  status: ''
})

/* ==================== 表格数据 ==================== */
const tableData = ref([])       // 表格数据列表
const total = ref(0)            // 数据总条数
const loading = ref(false)      // 表格加载状态

/**
 * 加载申领记录列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getApplyPage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载申领记录失败', err)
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
  queryParams.userName = ''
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

/* ==================== 页面初始化 ==================== */
onMounted(() => {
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
