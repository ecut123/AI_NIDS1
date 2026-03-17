<template>
  <div class="page-card">
    <div class="section-head">
      <div>
        <div class="section-title">检测记录</div>
        <div class="section-desc">查看已完成检测的历史结果，便于后续追踪与复盘。</div>
      </div>
      <div class="action-row">
        <el-button type="primary" @click="loadData">刷新列表</el-button>
      </div>
    </div>

    <el-table :data="list" stripe border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="srcIp" label="来源 IP" />
      <el-table-column label="检测标签">
        <template #default="scope">
          {{ formatLabel(scope.row.label) }}
        </template>
      </el-table-column>
      <el-table-column label="攻击类型">
        <template #default="scope">
          {{ formatAttackType(scope.row.attackType) }}
        </template>
      </el-table-column>
      <el-table-column label="置信度">
        <template #default="scope">
          {{ formatProbability(scope.row.probability) }}
        </template>
      </el-table-column>
      <el-table-column label="风险等级">
        <template #default="scope">
          {{ formatRisk(scope.row.riskLevel) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="检测时间" width="190" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getRecordsApi } from '../api/nids'

const list = ref([])

const labelMap = {
  BENIGN: '正常流量',
  ATTACK: '攻击流量'
}

const riskMap = {
  LOW: '低风险',
  MEDIUM: '中风险',
  HIGH: '高风险',
  CRITICAL: '严重风险'
}

const attackTypeMap = {
  BENIGN: '正常流量',
  DDoS: '分布式拒绝服务',
  DoS: '拒绝服务',
  Bot: '僵尸网络',
  'Brute Force': '暴力破解',
  PortScan: '端口扫描',
  'Web Attack': 'Web 攻击',
  Infiltration: '渗透入侵'
}

const formatLabel = value => labelMap[value] || value || '-'
const formatRisk = value => riskMap[value] || value || '-'
const formatAttackType = value => attackTypeMap[value] || value || '-'
const formatProbability = value => {
  if (value === undefined || value === null) return '-'
  return `${Math.round(Number(value) * 10000) / 100}%`
}

const loadData = async () => {
  const res = await getRecordsApi({ page: 1, size: 50 })
  list.value = res.data.records
}

onMounted(loadData)
</script>
