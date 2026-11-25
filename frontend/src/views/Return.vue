<template>
  <div class="page-container">
    <!-- ==================== 管理员/仓库视图：归还记录列表 ==================== -->
    <template v-if="isManager">
      <div class="search-bar">
        <el-input v-model="adminQuery.userName" placeholder="归还人" clearable style="width: 180px"
          @keyup.enter="loadReturnList" />
        <el-select v-model="adminQuery.status" placeholder="状态" clearable style="width: 200px">
          <el-option label="待确认" :value="0" />
          <el-option label="已确认" :value="1" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="adminSearchClick">搜索</el-button>
        <el-button :icon="Refresh" @click="adminResetClick">重置</el-button>
      </div>

      <div class="table-card">
        <div class="table-header">
          <span class="table-title">归还记录列表</span>
        </div>

        <el-table :data="returnList" stripe v-loading="adminLoading" :header-cell-style="{ background: '#f5f7fa' }">
          <el-table-column prop="userName" label="归还人" min-width="100" />
          <el-table-column prop="supplyName" label="用品名称" min-width="140" show-overflow-tooltip />
          <el-table-column prop="returnCount" label="归还数量" min-width="90" align="center" />
          <el-table-column prop="returnReason" label="归还原因" min-width="160" show-overflow-tooltip />
          <el-table-column label="状态" min-width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.status === 0" type="warning">待确认</el-tag>
              <el-tag v-else-if="row.status === 1" type="success">已确认</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template #default="{ row }">
              <!-- 自己提交的归还不能由自己确认（避免一人完成全流程） -->
              <el-tag v-if="row.status === 0 && row.userId === loginUser.id" type="info" size="small">不能确认自己的归还</el-tag>
              <el-button v-else-if="row.status === 0" type="success" link @click="handleConfirm(row)">确认归还</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-box">
          <el-pagination v-model:current-page="adminQuery.pageNum" v-model:page-size="adminQuery.pageSize"
            :page-sizes="[10, 20, 50]" :total="adminTotal" layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadReturnList" @current-change="loadReturnList" />
        </div>
      </div>
    </template>

    <!-- ==================== 普通员工视图：可归还用品 ==================== -->
    <template v-else>
      <div class="search-bar">
        <el-input v-model="queryParams.supplyName" placeholder="用品名称" clearable style="width: 200px"
          @keyup.enter="handleSearch" />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <div class="table-card">
        <div class="table-header">
          <span class="table-title">可归还用品列表</span>
        </div>

        <el-table :data="filteredData" stripe v-loading="loading" :header-cell-style="{ background: '#f5f7fa' }">
          <el-table-column prop="supplyName" label="用品名称" min-width="140" show-overflow-tooltip />
          <el-table-column prop="applyCount" label="申领数量" min-width="90" align="center" />
          <el-table-column prop="applyReason" label="申领理由" min-width="150" show-overflow-tooltip />
          <el-table-column label="发放时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.deliverTime || row.updateTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleReturn(row)">归还</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!loading && filteredData.length === 0" description="暂无可归还的用品" />
      </div>
    </template>

    <!-- 员工归还弹窗 -->
    <el-dialog v-model="returnDialogVisible" title="归还用品" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="90px">
        <el-form-item label="用品名称">
          <el-input :model-value="currentApply.supplyName" disabled />
        </el-form-item>
        <el-form-item label="申领数量">
          <el-input :model-value="currentApply.applyCount" disabled />
        </el-form-item>
        <el-form-item label="归还数量" prop="returnCount">
          <el-input-number v-model="formData.returnCount" :min="1" :max="currentApply.applyCount || 9999"
            style="width: 100%" />
        </el-form-item>
        <el-form-item label="归还原因" prop="returnReason">
          <el-input v-model="formData.returnReason" type="textarea" :rows="3" placeholder="请输入归还原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitReturn">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getDeliveredApplies, addReturn, getReturnPage, confirmReturn } from '../api/index.js'
import { formatTime } from '../utils/date.js'

const loginUser = ref({})

const isManager = computed(() => {
  const roles = loginUser.value.roles || []
  return roles.some(r => ['admin', 'warehouse'].includes(r.roleKey))
})

// ==================== 管理员视图 ====================
const returnList = ref([])
const adminTotal = ref(0)
const adminLoading = ref(false)
const adminQuery = reactive({ pageNum: 1, pageSize: 10, userName: '', status: null })

async function loadReturnList() {
  adminLoading.value = true
  try {
    const res = await getReturnPage(adminQuery)
    if (res.code === 200) {
      returnList.value = res.data.rows || res.data.list || []
      adminTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载归还记录失败:', e)
  } finally {
    adminLoading.value = false
  }
}

function adminSearchClick() {
  adminQuery.pageNum = 1
  loadReturnList()
}

function adminResetClick() {
  adminQuery.userName = ''
  adminQuery.status = null
  adminQuery.pageNum = 1
  loadReturnList()
}

function handleConfirm(row) {
  ElMessageBox.confirm(
    `确认「${row.userName}」归还的「${row.supplyName}」(${row.returnCount}件) 吗？确认后库存将自动增加。`,
    '确认归还',
    { confirmButtonText: '确认', cancelButtonText: '取消', type: 'info' }
  ).then(async () => {
    try {
      const res = await confirmReturn(row.id)
      if (res.code === 200) {
        ElMessage.success('归还确认成功，库存已更新')
        loadReturnList()
      } else {
        ElMessage.error(res.msg || '确认失败')
      }
    } catch (e) {
      console.error('确认归还失败:', e)
    }
  }).catch(() => {})
}

// ==================== 员工视图 ====================
const applyList = ref([])
const loading = ref(false)
const submitLoading = ref(false)
const queryParams = ref({ supplyName: '' })

const filteredData = computed(() => {
  const keyword = (queryParams.value.supplyName || '').trim().toLowerCase()
  if (!keyword) return applyList.value
  return applyList.value.filter(r => (r.supplyName || '').toLowerCase().includes(keyword))
})

const returnDialogVisible = ref(false)
const formRef = ref(null)
const currentApply = ref({})
const formData = ref({ returnCount: 1, returnReason: '' })
const rules = {
  returnCount: [{ required: true, message: '请输入归还数量', trigger: 'blur' }],
  returnReason: [{ required: true, message: '请输入归还原因', trigger: 'blur' }]
}

async function loadDelivered() {
  if (!loginUser.value.id) return
  loading.value = true
  try {
    const res = await getDeliveredApplies(loginUser.value.id)
    if (res.code === 200) {
      applyList.value = res.data || []
    }
  } catch (e) {
    console.error('加载已发放记录失败:', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {}
function handleReset() { queryParams.value.supplyName = '' }

function handleReturn(row) {
  currentApply.value = row
  formData.value = { returnCount: row.applyCount || 1, returnReason: '' }
  returnDialogVisible.value = true
}

async function submitReturn() {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    const res = await addReturn({
      supplyId: currentApply.value.supplyId,
      applyId: currentApply.value.id,
      returnCount: formData.value.returnCount,
      returnReason: formData.value.returnReason
    })
    if (res.code === 200) {
      ElMessage.success('归还申请提交成功')
      returnDialogVisible.value = false
      loadDelivered()
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (e) {
    if (e !== false) console.error('提交归还失败:', e)
  } finally {
    submitLoading.value = false
  }
}

// ==================== 初始化 ====================
onMounted(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    loginUser.value = JSON.parse(userStr)
  }
  if (isManager.value) {
    loadReturnList()
  } else {
    loadDelivered()
  }
})
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { background: #fff; padding: 18px 20px; border-radius: 8px; margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
.table-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
