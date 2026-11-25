<template>
  <!-- 菜单管理页面（树形表格，无需分页） -->
  <div class="page-container">
    <!-- 表格卡片区域 -->
    <div class="table-card">
      <!-- 表格头部：标题 + 新增按钮 -->
      <div class="table-header">
        <span class="table-title">菜单列表</span>
        <div class="table-header-actions">
          <!-- 展开/折叠全部按钮 -->
          <el-button @click="toggleExpandAll">
            {{ isExpandAll ? '折叠全部' : '展开全部' }}
          </el-button>
          <!-- 新增顶级菜单按钮 -->
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </div>

      <!-- 菜单树形表格 -->
      <el-table
        v-if="refreshTable"
        :data="tableData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        :default-expand-all="isExpandAll"
        stripe
        border
        style="width: 100%"
      >
        <!-- 菜单名称列 -->
        <el-table-column prop="menuName" label="菜单名称" show-overflow-tooltip />
        <!-- 图标列 -->
        <el-table-column label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon" style="font-size: 18px">
              <component :is="row.icon" />
            </el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <!-- 路由地址列 -->
        <el-table-column prop="path" label="路由地址" show-overflow-tooltip />
        <!-- 菜单类型列：使用标签区分目录/菜单/按钮 -->
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 1" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="success" size="small">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 3" type="info" size="small">按钮</el-tag>
          </template>
        </el-table-column>
        <!-- 排序号列 -->
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <!-- 状态列 -->
        <el-table-column label="状态" width="80" align="center">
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
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 新增子菜单按钮（仅目录和菜单类型才能添加子菜单） -->
            <el-button
              v-if="row.menuType !== 3"
              type="primary"
              link
              size="small"
              @click="handleAdd(row)"
            >
              新增子菜单
            </el-button>
            <!-- 编辑按钮 -->
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 删除按钮 -->
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑菜单弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="580px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        style="padding: 10px 20px 0"
      >
        <!-- 上级菜单选择（带层级缩进的下拉） -->
        <el-form-item label="上级菜单" prop="parentId">
          <el-select
            v-model="form.parentId"
            placeholder="请选择上级菜单（留空为顶级）"
            clearable
            style="width: 100%"
          >
            <!-- 顶级菜单选项 -->
            <el-option :value="0" label="顶级菜单" />
            <!-- 遍历扁平化的菜单列表，带缩进展示层级 -->
            <el-option
              v-for="item in flatMenuList"
              :key="item.id"
              :value="item.id"
              :label="item.label"
            >
              <!-- 使用左内边距模拟层级缩进 -->
              <span :style="{ paddingLeft: item.level * 20 + 'px' }">
                {{ item.menuName }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <!-- 菜单类型单选 -->
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <!-- 图标（目录和菜单类型显示） -->
        <el-form-item v-if="form.menuType !== 3" label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称，如 House、Setting" />
        </el-form-item>
        <!-- 路由地址（目录和菜单类型显示） -->
        <el-form-item v-if="form.menuType !== 3" label="路由地址" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由地址，如 /system/user" />
        </el-form-item>
        <!-- 权限标识（菜单和按钮类型显示） -->
        <el-form-item v-if="form.menuType !== 1" label="权限标识" prop="perms">
          <el-input v-model="form.perms" placeholder="请输入权限标识，如 sys:user:list" />
        </el-form-item>
        <!-- 排序号 -->
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" controls-position="right" />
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
 * 菜单管理页面
 * 功能：菜单树形列表展示、新增、编辑、删除、添加子菜单
 * 使用树形表格展示菜单层级结构，无需分页
 */
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { formatTime } from '../../utils/date.js'
import {
  getMenuTree,
  addMenu,
  updateMenu,
  deleteMenu
} from '../../api/index.js'

/* ===================== 响应式数据定义 ===================== */

/** 表格数据（菜单树） */
const tableData = ref([])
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
/** 是否展开所有节点 */
const isExpandAll = ref(true)
/** 是否刷新表格（用于切换展开/折叠时重新渲染） */
const refreshTable = ref(true)
/** 扁平化的菜单列表（用于上级菜单下拉选择） */
const flatMenuList = ref([])

/** 菜单表单数据 */
const form = reactive({
  id: undefined,
  parentId: 0,
  menuName: '',
  menuType: 1,
  icon: '',
  path: '',
  perms: '',
  sortOrder: 0,
  status: 1
})

/** 表单校验规则 */
const formRules = reactive({
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 1, max: 30, message: '菜单名称长度为1-30个字符', trigger: 'blur' }
  ],
  menuType: [
    { required: true, message: '请选择菜单类型', trigger: 'change' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序号', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
})

/* ===================== 生命周期 ===================== */

/** 页面初始化：加载菜单树数据 */
onMounted(() => {
  loadData()
})

/* ===================== 数据加载方法 ===================== */

/** 加载菜单树数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuTree()
    tableData.value = res.data || []
    // 同步生成扁平化菜单列表（用于上级菜单下拉选择）
    flatMenuList.value = flattenTree(tableData.value)
  } catch (err) {
    console.error('获取菜单树失败:', err)
  } finally {
    loading.value = false
  }
}

/**
 * 将菜单树扁平化为一维数组
 * 用于在上级菜单下拉选择中展示带缩进的层级结构
 * @param {Array} tree 菜单树数据
 * @param {number} level 当前层级深度
 * @returns {Array} 扁平化后的菜单数组
 */
function flattenTree(tree, level = 0) {
  const result = []
  for (const node of tree) {
    // 生成带层级前缀的显示标签
    const prefix = level > 0 ? '│ '.repeat(level - 1) + '├ ' : ''
    result.push({
      id: node.id,
      menuName: node.menuName,
      label: prefix + node.menuName,
      level: level
    })
    // 递归处理子菜单
    if (node.children && node.children.length > 0) {
      result.push(...flattenTree(node.children, level + 1))
    }
  }
  return result
}

/* ===================== 展开/折叠 ===================== */

/** 切换树形表格的展开/折叠状态 */
async function toggleExpandAll() {
  isExpandAll.value = !isExpandAll.value
  // 通过销毁并重新创建表格来实现展开/折叠切换
  refreshTable.value = false
  await nextTick()
  refreshTable.value = true
}

/* ===================== 新增 / 编辑操作 ===================== */

/**
 * 打开新增菜单弹窗
 * @param {Object|null} parentRow 父菜单行数据，为null时新增顶级菜单
 */
function handleAdd(parentRow) {
  isEdit.value = false
  if (parentRow) {
    // 新增子菜单：设置父ID
    form.parentId = parentRow.id
  } else {
    // 新增顶级菜单
    form.parentId = 0
  }
  dialogVisible.value = true
}

/** 打开编辑菜单弹窗，回填表单数据 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId || 0,
    menuName: row.menuName,
    menuType: row.menuType,
    icon: row.icon || '',
    path: row.path || '',
    perms: row.perms || '',
    sortOrder: row.sortOrder || 0,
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
      await updateMenu({ ...form })
      ElMessage.success('修改成功')
    } else {
      // 新增模式：调用新增接口
      await addMenu({ ...form })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData() // 刷新菜单树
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
    parentId: 0,
    menuName: '',
    menuType: 1,
    icon: '',
    path: '',
    perms: '',
    sortOrder: 0,
    status: 1
  })
}

/* ===================== 删除操作 ===================== */

/** 删除菜单 */
function handleDelete(row) {
  // 如果有子菜单，提示用户先删除子菜单
  if (row.children && row.children.length > 0) {
    ElMessage.warning('该菜单下存在子菜单，请先删除子菜单')
    return
  }

  ElMessageBox.confirm(
    `确定要删除菜单 "${row.menuName}" 吗？删除后不可恢复！`,
    '警告',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteMenu(row.id)
      ElMessage.success('删除成功')
      loadData() // 刷新菜单树
    } catch (err) {
      console.error('删除菜单失败:', err)
    }
  }).catch(() => {})
}
</script>

<style scoped>
/* ===================== 页面容器 ===================== */
.page-container {
  padding: 0;
}

/* ===================== 搜索栏样式（本页暂未使用，保留统一样式） ===================== */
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

/* 表格头部右侧按钮组 */
.table-header-actions {
  display: flex;
  gap: 10px;
}

/* 表格标题：左侧蓝色竖线装饰 */
.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  padding-left: 10px;
  border-left: 3px solid #1890ff;
}

/* ===================== 分页容器（菜单管理虽不用分页，仍保留样式统一） ===================== */
.pagination-box {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
