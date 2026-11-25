<template>
  <!-- 办公用品管理页面 -->
  <div class="page-container">
    <!-- 搜索栏：用品名称、分类、状态 -->
    <div class="search-bar">
      <el-input v-model="queryParams.supplyName" placeholder="请输入用品名称" clearable style="width: 220px"
        @keyup.enter="handleSearch" />
      <!-- 分类下拉选择，最小宽度200px -->
      <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable style="width: 200px">
        <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
      </el-select>
      <!-- 状态下拉选择 -->
      <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
        <el-option label="正常" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">办公用品列表</span>
        <el-button v-if="canManage" type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
      </div>

      <!-- 用品数据表格，列宽自适应 -->
      <el-table :data="tableData" stripe :header-cell-style="{ background: '#f5f7fa' }" v-loading="loading">
        <!-- 图片缩略图列 -->
        <el-table-column label="图片" width="90">
          <template #default="{ row }">
            <el-image v-if="row.supplyImage" :src="row.supplyImage" style="width: 50px; height: 50px; border-radius: 4px;"
              fit="cover" :preview-src-list="[row.supplyImage]" preview-teleported />
            <span v-else style="color: #999; font-size: 12px;">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="supplyName" label="用品名称" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="所属分类" show-overflow-tooltip />
        <el-table-column prop="spec" label="规格" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="price" label="单价（元）" />
        <el-table-column prop="stock" label="库存" />
        <!-- 状态标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column v-if="canManage" label="操作" width="160">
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" destroy-on-close @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 用品名称 -->
        <el-form-item label="用品名称" prop="supplyName">
          <el-input v-model="formData.supplyName" placeholder="请输入用品名称" />
        </el-form-item>
        <!-- 所属分类 -->
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 规格 -->
        <el-form-item label="规格" prop="spec">
          <el-input v-model="formData.spec" placeholder="请输入规格" />
        </el-form-item>
        <!-- 单位 -->
        <el-form-item label="单位" prop="unit">
          <el-input v-model="formData.unit" placeholder="请输入单位，如：个、盒、箱" />
        </el-form-item>
        <!-- 单价 -->
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" :step="0.1" controls-position="right" />
        </el-form-item>
        <!-- 库存 -->
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="formData.stock" :min="0" controls-position="right" />
        </el-form-item>
        <!-- 图片上传 -->
        <el-form-item label="用品图片" prop="image">
          <el-upload class="image-uploader" action="/api/file/upload" :show-file-list="false"
            :on-success="handleUploadSuccess" :before-upload="beforeUpload" accept="image/*">
            <!-- 已上传的图片预览 -->
            <el-image v-if="formData.supplyImage" :src="formData.supplyImage"
              style="width: 120px; height: 120px; border-radius: 6px;" fit="cover" />
            <!-- 上传占位区域 -->
            <div v-else class="upload-placeholder">
              <el-icon style="font-size: 28px; color: #8c939d;"><Plus /></el-icon>
              <span style="font-size: 12px; color: #8c939d; margin-top: 6px;">上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <!-- 库存预警 -->
        <el-form-item label="库存预警值" prop="stockWarning">
          <el-input-number v-model="formData.stockWarning" :min="0" controls-position="right" />
        </el-form-item>
        <!-- 备注 -->
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        <!-- 状态 -->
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
 * 办公用品管理页面
 * 功能：用品的增删改查、分页查询、图片上传
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSupplyPage, addSupply, updateSupply, deleteSupply, getAllCategories } from '../api/index.js'
import { formatTime } from '../utils/date.js'

const canManage = computed(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (!userStr) return false
  const user = JSON.parse(userStr)
  const roles = user.roles || []
  return roles.some(r => ['admin', 'warehouse'].includes(r.roleKey))
})

/* ====== 查询参数 ====== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  supplyName: '',   // 用品名称关键字
  categoryId: null, // 分类筛选
  status: null      // 状态筛选
})

/* ====== 表格相关状态 ====== */
const tableData = ref([])   // 表格数据列表
const total = ref(0)        // 数据总数
const loading = ref(false)  // 加载中状态

/* ====== 分类选项列表（下拉用） ====== */
const categoryList = ref([])

/* ====== 弹窗相关状态 ====== */
const dialogVisible = ref(false) // 弹窗显示控制
const dialogTitle = ref('')      // 弹窗标题
const formRef = ref(null)        // 表单引用

/* ====== 表单数据模型 ====== */
const formData = reactive({
  id: null,
  supplyName: '',
  categoryId: null,
  spec: '',
  unit: '',
  price: 0,
  stock: 0,
  stockWarning: 0,
  supplyImage: '',
  remark: '',
  status: 1
})

/* ====== 表单校验规则 ====== */
const formRules = reactive({
  supplyName: [{ required: true, message: '请输入用品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }]
})

/**
 * 加载分类选项列表（用于下拉选择）
 */
const loadCategoryList = async () => {
  try {
    const res = await getAllCategories()
    categoryList.value = res.data || []
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

/**
 * 加载用品分页数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getSupplyPage(queryParams)
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载用品数据失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮事件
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
  queryParams.categoryId = null
  queryParams.status = null
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置表单为初始值
 */
const resetForm = () => {
  formData.id = null
  formData.supplyName = ''
  formData.categoryId = null
  formData.spec = ''
  formData.unit = ''
  formData.price = 0
  formData.stock = 0
  formData.supplyImage = ''
  formData.stockWarning = 0
  formData.remark = ''
  formData.status = 1
}

/**
 * 新增用品
 */
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增用品'
  dialogVisible.value = true
}

/**
 * 编辑用品，回填数据
 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  dialogTitle.value = '编辑用品'
  dialogVisible.value = true
}

/**
 * 删除用品
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该用品吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteSupply(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/**
 * 图片上传前校验：限制格式和大小
 */
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('上传图片大小不能超过 5MB！')
    return false
  }
  return true
}

/**
 * 图片上传成功回调，将返回的文件名赋给表单
 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    formData.supplyImage = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

/**
 * 提交表单（新增或编辑）
 */
const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    const submitData = {
      id: formData.id,
      supplyName: formData.supplyName,
      categoryId: formData.categoryId,
      spec: formData.spec,
      unit: formData.unit,
      price: formData.price,
      stock: formData.stock,
      supplyImage: formData.supplyImage,
      remark: formData.remark,
      status: formData.status,
      stockWarning: formData.stockWarning
    }
    if (submitData.id) {
      await updateSupply(submitData)
      ElMessage.success('修改成功')
    } else {
      await addSupply(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交用品数据失败:', error)
  }
}

/* ====== 页面初始化：加载分类列表和用品数据 ====== */
onMounted(() => {
  loadCategoryList()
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
/* 表格标题，蓝色左边框装饰 */
.table-title { font-size: 16px; font-weight: 600; color: #333; padding-left: 10px; border-left: 3px solid #1890ff; }
/* 分页组件右对齐 */
.pagination-box { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 图片上传组件样式 */
.image-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}
.image-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}
/* 上传占位区域：居中显示图标和文字 */
.upload-placeholder {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  border-radius: 6px;
}
</style>
