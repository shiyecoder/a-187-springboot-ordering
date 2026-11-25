<template>
  <!-- 商家仪表盘页面 -->
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="item in statCards" :key="item.label">
        <div class="stat-card" :style="{ borderLeft: `4px solid ${item.color}` }">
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

    <!-- 近7天营业额趋势（折线图） -->
    <div class="chart-card">
      <div class="chart-title">近7天营业额趋势</div>
      <div ref="revenueTrendRef" class="chart-box" style="height: 250px;"></div>
    </div>

    <!-- 菜品销量排行TOP10（横向柱状图） -->
    <div class="chart-card">
      <div class="chart-title">菜品销量排行TOP10</div>
      <div ref="dishRankRef" class="chart-box" style="height: 220px;"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, markRaw } from 'vue'
import * as echarts from 'echarts'
import { dashboard, merchant } from '@/api'
import { Ticket, Money, List, Bell } from '@element-plus/icons-vue'

/* ---- 统计卡片数据 ---- */
const statCards = reactive([
  { label: '今日订单', value: 0, color: '#2d8cf0', icon: markRaw(Ticket) },
  { label: '今日营业额', value: '¥0.00', color: '#19be6b', icon: markRaw(Money) },
  { label: '本月订单', value: 0, color: '#17a2b8', icon: markRaw(List) },
  { label: '本月营业额', value: '¥0.00', color: '#1a3c6e', icon: markRaw(Money) }
])

/* ---- 图表 DOM 引用 ---- */
const revenueTrendRef = ref(null)
const dishRankRef = ref(null)

/* ---- ECharts 实例集合 ---- */
let charts = []

/** 初始化近7天营业额趋势折线图 */
function initRevenueTrend(data) {
  const chart = echarts.init(revenueTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: 30, right: 30, bottom: 30, left: 60 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [{
      data: data.map(d => Number(d.amount ?? d.count ?? 0)),
      type: 'line',
      smooth: true,
      itemStyle: { color: '#2d8cf0' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(45,140,240,0.25)' },
          { offset: 1, color: 'rgba(45,140,240,0.02)' }
        ])
      }
    }]
  })
  charts.push(chart)
}

/** 初始化菜品销量排行横向柱状图 */
function initDishRank(data) {
  const chart = echarts.init(dishRankRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 10, right: 40, bottom: 10, left: 100 },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar',
      data: data.map(d => d.value ?? d.sales ?? 0).reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#1a3c6e' },
          { offset: 1, color: '#2d8cf0' }
        ])
      },
      barMaxWidth: 18
    }]
  })
  charts.push(chart)
}

/** 窗口缩放自适应 */
function handleResize() {
  charts.forEach(c => c.resize())
}

/** 获取仪表盘数据并渲染 */
async function fetchData() {
  try {
    const res = await dashboard.getMerchantData()
    const d = res.data || res

    statCards[0].value = d.todayOrderCount ?? 0
    statCards[1].value = d.todayAmount != null ? `¥${Number(d.todayAmount).toFixed(2)}` : '¥0.00'
    statCards[2].value = d.monthOrderCount ?? 0
    statCards[3].value = d.monthAmount != null ? `¥${Number(d.monthAmount).toFixed(2)}` : '¥0.00'

    initRevenueTrend(d.recentTrend || d.revenueTrend || [])
    initDishRank(d.topDishes || [])
  } catch {
    /* 接口异常时保持空态 */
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
.stat-card {
  background: #ffffff;
  border-radius: 6px;
  padding: 18px 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  box-sizing: border-box;
}
.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-info { flex: 1; min-width: 0; }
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
</style>
