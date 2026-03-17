<template>
  <div class="page-card">
    <div class="section-head">
      <div>
        <div class="section-title">批量检测</div>
        <div class="section-desc">上传包含流量特征的 CSV 文件，系统将自动完成逐条分析。</div>
      </div>
    </div>

    <el-upload
      :auto-upload="false"
      :show-file-list="true"
      :on-change="handleChange"
      accept=".csv"
    >
      <el-button type="primary">选择 CSV 文件</el-button>
    </el-upload>

    <el-button type="success" style="margin-top:16px;" :disabled="!file" @click="submitBatch">
      开始批量检测
    </el-button>

    <div v-if="summary" class="batch-summary">
      <div class="stat-card">
        <div class="stat-title">总记录数</div>
        <div class="stat-value">{{ summary.total }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">攻击记录</div>
        <div class="stat-value">{{ summary.attacks }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">正常记录</div>
        <div class="stat-value">{{ summary.benign }}</div>
      </div>
    </div>

    <el-table v-if="records.length" :data="records" style="margin-top:20px;" border>
      <el-table-column prop="rowIndex" label="行号" width="90" />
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
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadBatchApi } from '../api/nids'

const file = ref(null)
const summary = ref(null)
const records = ref([])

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

const handleChange = uploadFile => {
  file.value = uploadFile.raw
}

const submitBatch = async () => {
  try {
    const formData = new FormData()
    formData.append('file', file.value)
    const res = await uploadBatchApi(formData)
    summary.value = res.data
    records.value = res.data.records
    ElMessage.success('批量检测完成')
  } catch (e) {
    ElMessage.error(String(e))
  }
}
</script>
