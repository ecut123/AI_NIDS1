<template>
  <div>
    <div class="grid-4 overview-grid">
      <div class="stat-card">
        <div class="stat-title">检测总量</div>
        <div class="stat-value">{{ summary.total }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">攻击流量</div>
        <div class="stat-value">{{ summary.attack }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">正常流量</div>
        <div class="stat-value">{{ summary.benign }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">告警总数</div>
        <div class="stat-value">{{ summary.alerts }}</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="page-card">
        <div class="card-title">近 7 天攻击趋势</div>
        <div ref="chartRef" class="chart-box"></div>
      </div>
      <div class="page-card">
        <div class="card-title">运行状态</div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="AI 服务状态">{{ formatHealth(summary.aiHealth) }}</el-descriptions-item>
          <el-descriptions-item label="高风险占比">{{ summary.highRiskRate }}%</el-descriptions-item>
          <el-descriptions-item label="最近攻击 IP">{{ summary.latestAttackIp }}</el-descriptions-item>
          <el-descriptions-item label="黑名单数量">{{ summary.blacklistCount }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { nextTick, onMounted, ref } from 'vue'
import { getDashboardApi } from '../api/nids'

const chartRef = ref(null)
const summary = ref({
  total: 0,
  attack: 0,
  benign: 0,
  alerts: 0,
  aiHealth: 'UNKNOWN',
  highRiskRate: 0,
  latestAttackIp: '-',
  blacklistCount: 0,
  trendDates: [],
  trendValues: []
})

let chart = null

const formatHealth = value => {
  if (value === 'UP') return '运行正常'
  if (value === 'DOWN') return '服务异常'
  return value || '未知'
}

const renderChart = async () => {
  await nextTick()
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)

  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 28, right: 18, top: 30, bottom: 24, containLabel: true },
    xAxis: {
      type: 'category',
      data: summary.value.trendDates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '攻击次数',
        type: 'line',
        smooth: true,
        areaStyle: {},
        data: summary.value.trendValues
      }
    ]
  })
}

const loadData = async () => {
  const res = await getDashboardApi()
  summary.value = res.data
  await renderChart()
}

onMounted(loadData)
</script>
