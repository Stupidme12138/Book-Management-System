<template>
  <div class="grid">
    <el-card class="app-card" shadow="never">
      <div class="kpi">
        <div class="label">图书总数</div>
        <div class="value">{{ stats?.totalBooks ?? '-' }}</div>
      </div>
    </el-card>
    <el-card class="app-card" shadow="never">
      <div class="kpi">
        <div class="label">可借库存</div>
        <div class="value">{{ stats?.availableBooks ?? '-' }}</div>
      </div>
    </el-card>
    <el-card class="app-card" shadow="never">
      <div class="kpi">
        <div class="label">活跃读者</div>
        <div class="value">{{ stats?.activeReaders ?? '-' }}</div>
      </div>
    </el-card>
    <el-card class="app-card" shadow="never">
      <div class="kpi">
        <div class="label">借出中</div>
        <div class="value">{{ stats?.borrowedCount ?? '-' }}</div>
      </div>
    </el-card>

    <el-card class="app-card full" shadow="never">
      <div class="welcome">
        <div class="t1">欢迎回来，{{ auth.username }}</div>
        <div class="t2">你可以从左侧菜单开始进行图书、分类、读者、借阅归还等管理。</div>
      </div>
    </el-card>

    <el-card class="app-card chart-card" shadow="never">
      <template #header>
        <div class="chart-title">近7日借出图书趋势</div>
      </template>
      <div ref="barRef" class="chart"></div>
    </el-card>

    <el-card class="app-card chart-card" shadow="never">
      <template #header>
        <div class="chart-title">馆藏分类占比（按馆藏册数）</div>
      </template>
      <div ref="pieRef" class="chart"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { useAuthStore } from '@/stores/auth'
import { apiGet } from '@/api/http'

type OverviewStats = {
  totalBooks: number
  enabledBooks: number
  availableBooks: number
  activeReaders: number
  borrowedCount: number
  totalBorrowRecords: number
}

type DailyBorrowPoint = {
  date: string
  count: number
}

type NameValueStat = {
  name: string
  value: number
}

type DashboardStats = {
  borrow7Days: DailyBorrowPoint[]
  categoryStockPie: NameValueStat[]
}

const auth = useAuthStore()
const stats = ref<OverviewStats | null>(null)
const dashboardStats = ref<DashboardStats | null>(null)
const barRef = ref<HTMLDivElement | null>(null)
const pieRef = ref<HTMLDivElement | null>(null)

let barChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

function renderCharts() {
  if (!dashboardStats.value || !barRef.value || !pieRef.value) return

  if (!barChart) barChart = echarts.init(barRef.value)
  if (!pieChart) pieChart = echarts.init(pieRef.value)

  const days = dashboardStats.value.borrow7Days.map((d) => d.date.slice(5))
  const counts = dashboardStats.value.borrow7Days.map((d) => d.count)

  barChart.setOption({
    color: ['#16a34a'],
    grid: { left: 36, right: 16, top: 24, bottom: 28, containLabel: true },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: days,
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#cbd5e1' } },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#e2e8f0' } },
    },
    series: [
      {
        type: 'bar',
        data: counts,
        barMaxWidth: 40,
        itemStyle: { borderRadius: [6, 6, 0, 0] },
      },
    ],
  })

  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 册 ({d}%)' },
    legend: { bottom: 0, left: 'center' },
    series: [
      {
        type: 'pie',
        radius: ['35%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b}\n{d}%' },
        data: dashboardStats.value.categoryStockPie,
      },
    ],
  })
}

function onResize() {
  barChart?.resize()
  pieChart?.resize()
}

onMounted(async () => {
  const [overview, dashboard] = await Promise.all([
    apiGet<OverviewStats>('/api/stats/overview'),
    apiGet<DashboardStats>('/api/stats/dashboard'),
  ])
  stats.value = overview
  dashboardStats.value = dashboard
  await nextTick()
  renderCharts()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  barChart?.dispose()
  pieChart?.dispose()
  barChart = null
  pieChart = null
})
</script>

<style scoped lang="scss">
.grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}
.full {
  grid-column: 1 / -1;
}
.chart-card {
  grid-column: span 2;
}
.kpi .label {
  color: #64748b;
  font-size: 12px;
}
.kpi .value {
  margin-top: 8px;
  font-size: 28px;
  font-weight: 900;
  color: #0f172a;
  letter-spacing: 0.4px;
}
.welcome {
  padding: 8px 4px;
}
.welcome .t1 {
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}
.welcome .t2 {
  margin-top: 6px;
  color: #64748b;
}
.chart-title {
  font-size: 15px;
  font-weight: 800;
  color: #0f172a;
}
.chart {
  height: 320px;
}
@media (max-width: 1100px) {
  .grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .chart-card {
    grid-column: 1 / -1;
  }
}
</style>

