<template>
  <div class="page-card">
    <div class="section-head" style="margin-bottom: 12px;">
      <div>
        <div class="section-title">告警中心</div>
        <div class="section-desc">实时查看攻击告警、黑名单命中和风险变化。</div>
      </div>
    </div>

    <el-alert
      v-if="latestMessage"
      :title="latestMessage"
      type="error"
      show-icon
      :closable="false"
      style="margin-bottom:16px;"
    />

    <el-table :data="list" stripe border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="srcIp" label="来源 IP" />
      <el-table-column label="告警类型">
        <template #default="scope">
          {{ formatAlertType(scope.row.alertType) }}
        </template>
      </el-table-column>
      <el-table-column label="风险等级">
        <template #default="scope">
          {{ formatRisk(scope.row.riskLevel) }}
        </template>
      </el-table-column>
      <el-table-column prop="content" label="告警内容" />
      <el-table-column prop="createTime" label="告警时间" width="190" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import { ElNotification } from 'element-plus'
import { getAlertsApi } from '../api/nids'

const list = ref([])
const latestMessage = ref('')
let ws = null

const riskMap = {
  LOW: '低风险',
  MEDIUM: '中风险',
  HIGH: '高风险',
  CRITICAL: '严重风险'
}

const alertTypeMap = {
  BLACKLIST_HIT: '黑名单命中',
  DDoS: '分布式拒绝服务',
  DoS: '拒绝服务',
  Bot: '僵尸网络',
  'Brute Force': '暴力破解',
  PortScan: '端口扫描',
  'Web Attack': 'Web 攻击',
  Infiltration: '渗透入侵'
}

const formatRisk = value => riskMap[value] || value || '-'
const formatAlertType = value => alertTypeMap[value] || value || '-'

const formatRealtimeMessage = raw => {
  try {
    const data = JSON.parse(raw)
    return `来源 IP ${data.srcIp} 触发${formatAlertType(data.alertType)}，当前风险为${formatRisk(data.riskLevel)}`
  } catch {
    return raw
  }
}

const loadData = async () => {
  const res = await getAlertsApi()
  list.value = res.data
}

onMounted(async () => {
  await loadData()
  ws = new WebSocket('ws://localhost:8080/ws/alerts')
  ws.onmessage = async event => {
    latestMessage.value = formatRealtimeMessage(event.data)
    ElNotification({
      title: '收到实时告警',
      message: latestMessage.value,
      type: 'error',
      duration: 3000
    })
    await loadData()
  }
})

onBeforeUnmount(() => {
  if (ws) ws.close()
})
</script>
