<template>
  <!-- 角色管理页面 -->
  <div class="page-container">
    <!-- 搜索栏区域 -->
    <div class="search-bar">
      <!-- 角色名称搜索 -->
      <el-input
        v-model="queryParams.roleName"
        placeholder="请输入角色名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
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
        <span class="table-title">角色列表</span>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>

      <!-- 角色数据表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <!-- 角色名称列 -->
        <el-table-column prop="roleName" label="角色名称" show-overflow-tooltip />
        <!-- 角色标识列 -->
        <el-table-column prop="roleKey" label="角色标识" show-overflow-tooltip />
        <!-- 角色描述列 -->
        <el-table-column prop="remark" label="描述" show-overflow-tooltip />
        <!-- 创建时间列 -->
        <el-table-column label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 编辑按钮 -->
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 分配菜单按钮 -->
            <el-button type="primary" link size="small" @click="handleAssignMenu(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="520px"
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
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <!-- 角色标识（权限字符） -->
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识，如 admin" />
        </el-form-item>
        <!-- 角色描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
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

    <!-- 分配菜单弹窗 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单权限"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetMenuDialog"
    >
      <!-- 菜单树组件：支持多选、父子联动 -->
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        :default-expand-all="true"
        :props="{ label: 'menuName', children: 'children' }"
        v-loading="menuTreeLoading"
        style="max-height: 400px; overflow-y: auto"
      />

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="menuSubmitLoading" @click="handleMenuSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面
 * 功能：角色列表展示、搜索、新增、编辑、删除、分配菜单权限
 */
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatTime } from '../../utils/date.js'
import {
  getRoleList,
  addRole,
  updateRole,
  deleteRole,
  getMenuTree,
  getRoleMenuIds,
  assignMenus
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
/** 表单引用 */
const formRef = ref(null)

/** 菜单分配弹窗相关 */
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const menuTreeLoading = ref(false)
const menuSubmitLoading = ref(false)
/** 当前正在分配菜单的角色ID */
const currentRoleId = ref(null)

/** 查询参数：用于分页和条件搜索 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})

/** 角色表单数据 */
const form = reactive({
  id: undefined,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

/** 表单校验规则 */
const formRules = reactive({
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '角色名称长度为2-20个字符', trigger: 'blur' }
  ],
  roleKey: [
    { required: true, message: '请输入角色标识', trigger: 'blur' },
    { min: 2, max: 50, message: '角色标识长度为2-50个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
})

/* ===================== 生命周期 ===================== */

/** 页面初始化：加载角色列表 */
onMounted(() => {
  loadData()
})

/* ===================== 数据加载方法 ===================== */

/** 加载角色列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    // 后端返回分页数据
    tableData.value = res.data?.rows || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('获取角色列表失败:', err)
  } finally {
    loading.value = false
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
  queryParams.roleName = ''
  queryParams.pageNum = 1
  loadData()
}

/* ===================== 新增 / 编辑操作 ===================== */

/** 打开新增角色弹窗 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 打开编辑角色弹窗，回填表单数据 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description || '',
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
    if (isEdit.value) {
      // 编辑模式：调用更新接口
      await updateRole({ ...form })
      ElMessage.success('修改成功')
    } else {
      // 新增模式：调用新增接口
      await addRole({ ...form })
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
    roleName: '',
    roleKey: '',
    description: '',
    status: 1
  })
}

/* ===================== 删除操作 ===================== */

/** 删除角色 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除角色 "${row.roleName}" 吗？删除后不可恢复！`,
    '警告',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      console.error('删除角色失败:', err)
    }
  }).catch(() => {})
}

/* ===================== 分配菜单权限 ===================== */

/** 打开分配菜单弹窗 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  menuDialogVisible.value = true
  menuTreeLoading.value = true

  try {
    // 并行加载菜单树和当前角色已分配的菜单ID
    const [treeRes, idsRes] = await Promise.all([
      getMenuTree(),
      getRoleMenuIds(row.id)
    ])
    menuTreeData.value = treeRes.data || []
    const checkedIds = idsRes.data || []

    // 等待DOM更新后设置选中的菜单节点
    await nextTick()
    // 仅勾选叶子节点，避免父节点全选导致子节点全部勾选
    const leafIds = getLeafNodeIds(menuTreeData.value, checkedIds)
    menuTreeRef.value?.setCheckedKeys(leafIds)
  } catch (err) {
    console.error('加载菜单数据失败:', err)
  } finally {
    menuTreeLoading.value = false
  }
}

/**
 * 获取叶子节点ID列表
 * 用于避免 el-tree 勾选父节点时自动勾选所有子节点的问题
 * @param {Array} treeData 菜单树数据
 * @param {Array} checkedIds 已勾选的所有菜单ID
 * @returns {Array} 叶子节点ID列表
 */
function getLeafNodeIds(treeData, checkedIds) {
  const leafIds = []
  function traverse(nodes) {
    for (const node of nodes) {
      if (node.children && node.children.length > 0) {
        // 非叶子节点，继续遍历子节点
        traverse(node.children)
      } else {
        // 叶子节点：如果在已勾选列表中则加入
        if (checkedIds.includes(node.id)) {
          leafIds.push(node.id)
        }
      }
    }
  }
  traverse(treeData)
  return leafIds
}

/** 提交菜单分配 */
async function handleMenuSubmit() {
  menuSubmitLoading.value = true
  try {
    // 获取所有选中的菜单ID（包括半选中的父节点）
    const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
    const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
    const menuIds = [...checkedKeys, ...halfCheckedKeys]

    await assignMenus({
      roleId: currentRoleId.value,
      menuIds: menuIds
    })
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } catch (err) {
    console.error('分配菜单失败:', err)
  } finally {
    menuSubmitLoading.value = false
  }
}

/** 关闭菜单分配弹窗时清理数据 */
function resetMenuDialog() {
  menuTreeRef.value?.setCheckedKeys([])
  currentRoleId.value = null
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

/* 表格标题：左侧蓝色竖线装饰 */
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
</style>
