<template>
  <!-- 部门管理页面 -->
  <div class="page-container">
    <!-- 搜索栏：部门名称搜索 -->
    <div class="search-bar">
      <el-input v-model="queryParams.deptName" placeholder="请输入部门名称" clearable style="width: 220px"
        @keyup.enter="handleSearch" />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">部门列表</span>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
      </div>

      <!-- 部门数据表格，不设置固定列宽，自适应 -->
      <el-table :data="tableData" stripe :header-cell-style="{ background: '#f5f7fa' }" v-loading="loading">
        <el-table-column prop="deptName" label="部门名称" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <!-- 状态列：使用 tag 标签展示 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列：使用 formatTime 格式化 -->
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 部门名称 -->
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
        </el-form-item>
        <!-- 负责人 -->
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="formData.leader" placeholder="请输入负责人" />
        </el-form-item>
        <!-- 联系电话 -->
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <!-- 备注 -->
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
 * 部门管理页面
 * 功能：部门的增删改查、分页查询
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDeptPage, addDept, updateDept, deleteDept } from '../api/index.js'
import { formatTime } from '../utils/date.js'

/* ====== 查询参数 ====== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  deptName: '' // 部门名称搜索条件
})

/* ====== 表格相关状态 ====== */
const tableData = ref([])   // 表格数据
const total = ref(0)        // 数据总条数
const loading = ref(false)  // 加载状态

/* ====== 弹窗相关状态 ====== */
const dialogVisible = ref(false) // 弹窗显示状态
const dialogTitle = ref('')      // 弹窗标题
const formRef = ref(null)        // 表单引用

/* ====== 表单数据 ====== */
const formData = reactive({
  id: null,
  deptName: '',
  leader: '',
  phone: '',
  remark: '',
  status: 1
})

/* ====== 表单校验规则 ====== */
const formRules = reactive({
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
})

/**
 * 加载部门分页数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getDeptPage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载部门数据失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击事件，重置页码为1并加载数据
 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  queryParams.deptName = ''
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  formData.id = null
  formData.deptName = ''
  formData.leader = ''
  formData.phone = ''
  formData.remark = ''
  formData.status = 1
}

/**
 * 新增部门
 */
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增部门'
  dialogVisible.value = true
}

/**
 * 编辑部门，回填数据到表单
 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  dialogTitle.value = '编辑部门'
  dialogVisible.value = true
}

/**
 * 删除部门，弹出确认框
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该部门吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteDept(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/**
 * 提交表单（新增或编辑）
 */
const handleSubmit = async () => {
  // 校验表单
  await formRef.value.validate()
  try {
    if (formData.id) {
      // 编辑模式
      await updateDept({ ...formData })
      ElMessage.success('修改成功')
    } else {
      // 新增模式
      await addDept({ ...formData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交部门数据失败:', error)
  }
}

/* ====== 页面挂载时加载数据 ====== */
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
/* 表格头部：标题与操作按钮 */
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
/* 表格标题，左侧蓝色竖线装饰 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件容器，右对齐 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
