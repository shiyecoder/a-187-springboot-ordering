<template>
  <!-- 管理员仪表盘页面 -->
  <div class="dashboard-container">
    <!-- 顶部统计卡片行 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4" :offset="0" v-for="item in statCards" :key="item.label">
        <div class="stat-card" :style="{ borderTop: `3px solid ${item.color}` }">
          <div class="stat-icon" :style="{ backgroundColor: item.color + '15', color: item.color }">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 中间图表行：订单趋势 + 订单状态分布 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">近7天订单趋势</div>
          <div ref="orderTrendRef" class="chart-box chart-mid"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">订单状态分布</div>
          <div ref="orderStatusRef" class="chart-box chart-mid"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部图表行：热销菜品 + 商家排行 + 营收趋势 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">热销菜品TOP10</div>
          <div ref="topDishesRef" class="chart-box chart-bot"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">商家销售排行</div>
          <div ref="topMerchantsRef" class="chart-box chart-bot"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">营收趋势</div>
          <div ref="revenueTrendRef" class="chart-box chart-bot"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, markRaw } from 'vue'
import * as echarts from 'echarts'
import { dashboard } from '@/api'
import { User, Shop, List, Ticket, Money } from '@element-plus/icons-vue'

/* ---- 统计卡片数据 ---- */
const statCards = reactive([
  { label: '用户总数', value: 0, color: '#2d8cf0', icon: markRaw(User) },
  { label: '商家总数', value: 0, color: '#19be6b', icon: markRaw(Shop) },
  { label: '订单总数', value: 0, color: '#ff9900', icon: markRaw(List) },
  { label: '今日订单', value: 0, color: '#ed4014', icon: markRaw(Ticket) },
  { label: '总营业额', value: 0, color: '#17a2b8', icon: markRaw(Money) }
])

/* ---- 图表 DOM 引用 ---- */
const orderTrendRef = ref(null)
const orderStatusRef = ref(null)
const topDishesRef = ref(null)
const topMerchantsRef = ref(null)
const revenueTrendRef = ref(null)

/* ---- ECharts 实例 ---- */
let charts = []

/** 初始化订单趋势折线图 */
function initOrderTrend(data) {
  const chart = echarts.init(orderTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: 30, right: 20, bottom: 30, left: 50 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 11 } },
    series: [{
      data: data.map(d => d.count),
      type: 'line',
      smooth: true,
      itemStyle: { color: '#2d8cf0' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(45,140,240,0.25)' }, { offset: 1, color: 'rgba(45,140,240,0.02)' }]) }
    }]
  })
  charts.push(chart)
}

/** 初始化订单状态饼图 */
function initOrderStatus(data) {
  const chart = echarts.init(orderStatusRef.value)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 11 } },
    color: ['#2d8cf0', '#19be6b', '#17a2b8', '#e6a23c', '#67c23a', '#909399', '#ed4014'],
    series: [{
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '45%'],
      label: { fontSize: 11 },
      data: data
    }]
  })
  charts.push(chart)
}

/** 初始化热销菜品横向柱状图 */
function initTopDishes(data) {
  const chart = echarts.init(topDishesRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 10, right: 30, bottom: 10, left: 90 },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar',
      data: data.map(d => d.value ?? d.sales ?? 0).reverse(),
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#2d8cf0' }, { offset: 1, color: '#66b1ff' }]) },
      barMaxWidth: 16
    }]
  })
  charts.push(chart)
}

/** 初始化商家排行横向柱状图 */
function initTopMerchants(data) {
  const chart = echarts.init(topMerchantsRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 10, right: 30, bottom: 10, left: 90 },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar',
      data: data.map(d => d.value ?? d.sales ?? 0).reverse(),
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#19be6b' }, { offset: 1, color: '#71d5a1' }]) },
      barMaxWidth: 16
    }]
  })
  charts.push(chart)
}

/** 初始化营收趋势折线图 */
function initRevenueTrend(data) {
  const chart = echarts.init(revenueTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>营收: ¥{c}' },
    grid: { top: 30, right: 20, bottom: 30, left: 55 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11, formatter: '¥{value}' } },
    series: [{
      data: data.map(d => d.amount),
      type: 'line',
      smooth: true,
      itemStyle: { color: '#17a2b8' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(23,162,184,0.25)' }, { offset: 1, color: 'rgba(23,162,184,0.02)' }]) }
    }]
  })
  charts.push(chart)
}

/** 窗口缩放时自适应图表尺寸 */
function handleResize() {
  charts.forEach(c => c.resize())
}

/** 获取仪表盘数据并渲染 */
async function fetchData() {
  try {
    const res = await dashboard.getAdminData()
    const d = res.data || res
    statCards[0].value = d.userCount ?? 0
    statCards[1].value = d.merchantCount ?? 0
    statCards[2].value = d.orderCount ?? 0
    statCards[3].value = d.todayOrderCount ?? 0
    statCards[4].value = d.totalAmount != null ? `¥${Number(d.totalAmount).toFixed(2)}` : '¥0.00'

    initOrderTrend(d.recentOrderTrend || [])
    initOrderStatus(d.orderStatusData || [])
    initTopDishes(d.topDishes || [])
    initTopMerchants(d.topMerchants || [])
    initRevenueTrend(d.revenueTrend || [])
  } catch {
    /* 接口异常时图表保持空态 */
  }
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ---- 统计卡片 ---- */
.stat-row .el-col {
  flex: 1;
  max-width: 20%;
}
.stat-card {
  background: #ffffff;
  border-radius: 6px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 90px;
  box-sizing: border-box;
}
.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-info {
  flex: 1;
  min-width: 0;
}
.stat-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

/* ---- 图表卡片 ---- */
.chart-card {
  background: #ffffff;
  border-radius: 6px;
  padding: 14px 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}
.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}
.chart-mid { height: 220px; }
.chart-bot { height: 200px; }
</style>
