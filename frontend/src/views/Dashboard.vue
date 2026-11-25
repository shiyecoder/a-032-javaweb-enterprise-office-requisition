<template>
  <div class="dashboard-page">
    <!-- 欢迎区 -->
    <div class="welcome-bar">
      <div class="welcome-text">
        <h2>{{ greeting }}，{{ loginUser.realName || loginUser.username }}</h2>
        <p>{{ roleLabel }} · {{ todayStr }}</p>
      </div>
    </div>

    <!-- ==================== 管理员视图 ==================== -->
    <template v-if="role === 'admin'">
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6" v-for="(item, idx) in adminCards" :key="idx">
          <div class="stat-card" :style="{ borderColor: item.color }">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            </div>
            <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">月度申领趋势</div>
            <div ref="adminTrendChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">各部门申领占比</div>
            <div ref="adminDeptChart" class="chart-box"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">申领状态分布</div>
            <div ref="adminStatusChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">各分类用品数量</div>
            <div ref="adminCategoryChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">库存预警</div>
            <div class="warning-table-box">
              <el-table :data="warningList" size="small" stripe>
                <el-table-column prop="supplyName" label="用品" />
                <el-table-column prop="stock" label="库存" width="70" align="center">
                  <template #default="{ row }">
                    <el-tag type="danger" size="small">{{ row.stock }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="stockWarning" label="预警值" width="70" align="center" />
              </el-table>
              <el-empty v-if="warningList.length === 0" description="暂无预警" :image-size="60" />
            </div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 部门经理视图 ==================== -->
    <template v-else-if="role === 'manager'">
      <el-row :gutter="16" class="stat-row">
        <el-col :span="8" v-for="(item, idx) in managerCards" :key="idx">
          <div class="stat-card" :style="{ borderColor: item.color }">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            </div>
            <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">申领状态分布</div>
            <div ref="mgrStatusChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">最新公告</div>
            <div class="notice-list">
              <div v-for="item in announcements" :key="item.id" class="notice-item">
                <el-tag size="small" type="info" class="notice-tag">公告</el-tag>
                <span class="notice-title">{{ item.title }}</span>
                <span class="notice-time">{{ formatDate(item.createTime) }}</span>
              </div>
              <el-empty v-if="announcements.length === 0" description="暂无公告" :image-size="60" />
            </div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 仓库管理员视图 ==================== -->
    <template v-else-if="role === 'warehouse'">
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6" v-for="(item, idx) in warehouseCards" :key="idx">
          <div class="stat-card" :style="{ borderColor: item.color }">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            </div>
            <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">库存 TOP10</div>
            <div ref="whStockChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">库存预警</div>
            <div class="warning-table-box">
              <el-table :data="warningList" size="small" stripe>
                <el-table-column prop="supplyName" label="用品名称" />
                <el-table-column prop="categoryName" label="分类" />
                <el-table-column prop="stock" label="当前库存" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag type="danger" size="small">{{ row.stock }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="stockWarning" label="预警值" width="70" align="center" />
                <el-table-column prop="unit" label="单位" width="60" align="center" />
              </el-table>
              <el-empty v-if="warningList.length === 0" description="库存充足，暂无预警" :image-size="60" />
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">各分类用品数量</div>
            <div ref="whCategoryChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">采购金额趋势</div>
            <div ref="whPurchaseChart" class="chart-box"></div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 普通员工视图 ==================== -->
    <template v-else>
      <el-row :gutter="16" class="stat-row">
        <el-col :span="8" v-for="(item, idx) in empCards" :key="idx">
          <div class="stat-card" :style="{ borderColor: item.color }">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            </div>
            <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-row">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">我的申领状态</div>
            <div ref="empStatusChart" class="chart-box"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">最新公告</div>
            <div class="notice-list">
              <div v-for="item in announcements" :key="item.id" class="notice-item">
                <el-tag size="small" type="info" class="notice-tag">公告</el-tag>
                <span class="notice-title">{{ item.title }}</span>
                <span class="notice-time">{{ formatDate(item.createTime) }}</span>
              </div>
              <el-empty v-if="announcements.length === 0" description="暂无公告" :image-size="60" />
            </div>
          </div>
        </el-col>
      </el-row>

      <div class="chart-card quick-actions-card">
        <div class="chart-title">快捷操作</div>
        <div class="quick-actions">
          <el-button type="primary" @click="$router.push('/apply/mine')">申领用品</el-button>
          <el-button @click="$router.push('/announcement')">查看公告</el-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, markRaw } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats, getLatestAnnouncements } from '../api/index.js'
import { formatDate } from '../utils/date.js'
import {
  ShoppingCart, User, Document, Box, Stamp, Goods, Warning, TrendCharts
} from '@element-plus/icons-vue'

const loginUser = ref({})
const role = ref('employee')
const warningList = ref([])
const announcements = ref([])
let chartInstances = []

const roleLabel = computed(() => {
  const map = { admin: '超级管理员', manager: '部门经理', warehouse: '仓库管理员' }
  return map[role.value] || '普通员工'
})

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const todayStr = computed(() => {
  const d = new Date()
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${weekDays[d.getDay()]}`
})

const adminCards = ref([
  { label: '办公用品总数', value: 0, color: '#1890ff', icon: markRaw(ShoppingCart) },
  { label: '用户总数', value: 0, color: '#52c41a', icon: markRaw(User) },
  { label: '本月申领', value: 0, color: '#faad14', icon: markRaw(Document) },
  { label: '库存预警', value: 0, color: '#ff4d4f', icon: markRaw(Warning) }
])

const managerCards = ref([
  { label: '待审批申领', value: 0, color: '#faad14', icon: markRaw(Stamp) },
  { label: '本月已审批', value: 0, color: '#52c41a', icon: markRaw(Document) },
  { label: '本月申领总数', value: 0, color: '#1890ff', icon: markRaw(TrendCharts) }
])

const warehouseCards = ref([
  { label: '办公用品总数', value: 0, color: '#1890ff', icon: markRaw(Goods) },
  { label: '库存预警', value: 0, color: '#ff4d4f', icon: markRaw(Warning) },
  { label: '待发放', value: 0, color: '#faad14', icon: markRaw(Box) },
  { label: '本月采购', value: 0, color: '#52c41a', icon: markRaw(ShoppingCart) }
])

const empCards = ref([
  { label: '我的申领总数', value: 0, color: '#1890ff', icon: markRaw(Document) },
  { label: '待审批', value: 0, color: '#faad14', icon: markRaw(Stamp) },
  { label: '已通过/已发放', value: 0, color: '#52c41a', icon: markRaw(Box) }
])

const adminTrendChart = ref(null)
const adminDeptChart = ref(null)
const adminStatusChart = ref(null)
const adminCategoryChart = ref(null)
const mgrStatusChart = ref(null)
const whStockChart = ref(null)
const whCategoryChart = ref(null)
const whPurchaseChart = ref(null)
const empStatusChart = ref(null)

function detectRole(user) {
  const roles = user.roles || []
  for (const r of roles) {
    const key = r.roleKey || ''
    if (key === 'admin') return 'admin'
  }
  for (const r of roles) {
    const key = r.roleKey || ''
    if (key === 'warehouse') return 'warehouse'
    if (key === 'manager') return 'manager'
  }
  const roleName = (roles[0] || {}).roleName || user.roleName || ''
  if (roleName.includes('超级管理员')) return 'admin'
  if (roleName.includes('仓库')) return 'warehouse'
  if (roleName.includes('经理')) return 'manager'
  return 'employee'
}

function makeChart(domRef, option) {
  if (!domRef.value) return
  const inst = echarts.init(domRef.value)
  inst.setOption(option)
  chartInstances.push(inst)
}

const pieColors = ['#1890ff', '#52c41a', '#faad14', '#13c2c2', '#2f54eb', '#722ed1', '#eb2f96', '#fa541c']

function buildPie(domRef, data, fmt) {
  makeChart(domRef, {
    tooltip: { trigger: 'item', formatter: fmt || '{b}: {c} ({d}%)' },
    legend: { type: 'scroll', bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
    color: pieColors,
    series: [{
      type: 'pie', radius: ['40%', '65%'], center: ['50%', '43%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 13, fontWeight: 'bold' } },
      data
    }]
  })
}

function buildBar(domRef, names, values) {
  makeChart(domRef, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', top: '6%', bottom: '12%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { interval: 0, rotate: names.length > 6 ? 30 : 0, fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: values, barWidth: '50%', itemStyle: {
      borderRadius: [4, 4, 0, 0],
      color: (p) => pieColors[p.dataIndex % pieColors.length]
    }, label: { show: true, position: 'top', fontSize: 11, color: '#666' } }]
  })
}

function buildHBar(domRef, names, values) {
  makeChart(domRef, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '8%', top: '3%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: names, axisLabel: { fontSize: 11 } },
    series: [{ type: 'bar', data: values, barWidth: '55%', itemStyle: {
      borderRadius: [0, 4, 4, 0],
      color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: '#1890ff' }, { offset: 1, color: '#36cfc9' }
      ])
    }, label: { show: true, position: 'right', fontSize: 11, color: '#666' } }]
  })
}

function buildLine(domRef, months, values, color, yFmt) {
  makeChart(domRef, {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', top: '6%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months, boundaryGap: false },
    yAxis: { type: 'value', axisLabel: { formatter: yFmt || '{value}' } },
    series: [{
      type: 'line', data: values, smooth: true, symbol: 'circle', symbolSize: 6,
      lineStyle: { width: 2.5, color },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: color + '55' }, { offset: 1, color: color + '05' }
      ]) },
      itemStyle: { color }
    }]
  })
}

async function loadAdmin(data) {
  adminCards.value[0].value = data.supplyCount || 0
  adminCards.value[1].value = data.userCount || 0
  adminCards.value[2].value = data.applyCount || 0
  adminCards.value[3].value = (data.warningList || []).length
  warningList.value = data.warningList || []

  await nextTick()

  const months = (data.monthlyTrend || []).map(i => i.month)
  const counts = (data.monthlyTrend || []).map(i => i.count || 0)
  buildLine(adminTrendChart, months, counts, '#1890ff')

  const deptData = (data.deptDistribution || []).map(i => ({ name: i.name, value: i.value }))
  buildPie(adminDeptChart, deptData, '{b}: {c}次 ({d}%)')

  const statusData = (data.statusDistribution || []).map(i => ({ name: i.name, value: i.value }))
  buildPie(adminStatusChart, statusData, '{b}: {c}条 ({d}%)')

  const catNames = (data.categoryStock || []).map(i => i.name)
  const catValues = (data.categoryStock || []).map(i => i.value)
  buildBar(adminCategoryChart, catNames, catValues)
}

async function loadManager(data) {
  const statusDist = data.statusDistribution || []
  const pending = statusDist.find(i => i.name === '待审批')
  managerCards.value[0].value = pending ? pending.value : 0
  const approved = statusDist.filter(i => ['已通过', '已发放', '已驳回'].includes(i.name))
  managerCards.value[1].value = approved.reduce((s, i) => s + i.value, 0)
  managerCards.value[2].value = data.applyCount || 0

  await nextTick()
  const sData = statusDist.map(i => ({ name: i.name, value: i.value }))
  buildPie(mgrStatusChart, sData, '{b}: {c}条 ({d}%)')
}

async function loadWarehouse(data) {
  warehouseCards.value[0].value = data.supplyCount || 0
  warehouseCards.value[1].value = (data.warningList || []).length
  const statusDist = data.statusDistribution || []
  const toDeliver = statusDist.find(i => i.name === '已通过')
  warehouseCards.value[2].value = toDeliver ? toDeliver.value : 0
  warehouseCards.value[3].value = data.applyCount || 0
  warningList.value = data.warningList || []

  await nextTick()

  const stockNames = (data.stockTop10 || []).map(i => i.name).reverse()
  const stockValues = (data.stockTop10 || []).map(i => i.value).reverse()
  buildHBar(whStockChart, stockNames, stockValues)

  const catNames = (data.categoryStock || []).map(i => i.name)
  const catValues = (data.categoryStock || []).map(i => i.value)
  buildBar(whCategoryChart, catNames, catValues)

  const pMonths = (data.monthlyAmount || []).map(i => i.month)
  const pAmounts = (data.monthlyAmount || []).map(i => i.amount)
  buildLine(whPurchaseChart, pMonths, pAmounts, '#2f54eb', '¥{value}')
}

async function loadEmployee(data) {
  const statusDist = data.statusDistribution || []
  const total = statusDist.reduce((s, i) => s + i.value, 0)
  const pending = statusDist.find(i => i.name === '待审批')
  const done = statusDist.filter(i => ['已通过', '已发放'].includes(i.name))
  empCards.value[0].value = total
  empCards.value[1].value = pending ? pending.value : 0
  empCards.value[2].value = done.reduce((s, i) => s + i.value, 0)

  await nextTick()
  const sData = statusDist.map(i => ({ name: i.name, value: i.value }))
  buildPie(empStatusChart, sData, '{b}: {c}条 ({d}%)')
}

async function loadAnnouncements() {
  try {
    const res = await getLatestAnnouncements()
    if (res.code === 200) {
      announcements.value = res.data || []
    }
  } catch (e) {
    console.error('加载公告失败:', e)
  }
}

async function loadData() {
  try {
    const res = await getDashboardStats()
    const data = (res.code === 200) ? (res.data || {}) : {}
    if (role.value === 'admin') await loadAdmin(data)
    else if (role.value === 'manager') await loadManager(data)
    else if (role.value === 'warehouse') await loadWarehouse(data)
    else await loadEmployee(data)
  } catch (e) {
    console.error('加载仪表盘数据失败:', e)
  }
}

function handleResize() {
  chartInstances.forEach(c => c.resize())
}

onMounted(() => {
  const userStr = sessionStorage.getItem('loginUser')
  if (userStr) {
    loginUser.value = JSON.parse(userStr)
    role.value = detectRole(loginUser.value)
  }
  loadData()
  if (role.value !== 'admin') loadAnnouncements()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c.dispose())
  chartInstances = []
})
</script>

<style scoped>
.dashboard-page {
  padding: 0;
}

.welcome-bar {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}
.welcome-text h2 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
}
.welcome-text p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-left: 4px solid;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}
.stat-label {
  font-size: 13px;
  color: #8c8c8c;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-row {
  margin-bottom: 16px;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 100%;
}
.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid #1890ff;
}
.chart-box {
  width: 100%;
  height: 300px;
}

.warning-table-box {
  height: 300px;
  overflow-y: auto;
}

.notice-list {
  height: 300px;
  overflow-y: auto;
}
.notice-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  gap: 10px;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-tag {
  flex-shrink: 0;
}
.notice-title {
  flex: 1;
  font-size: 13px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-time {
  flex-shrink: 0;
  font-size: 12px;
  color: #c0c4cc;
}

.quick-actions-card {
  margin-bottom: 16px;
}
.quick-actions {
  display: flex;
  gap: 12px;
  padding: 10px 0;
}
</style>
