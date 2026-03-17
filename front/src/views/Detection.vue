<template>
  <div class="page-card">
    <div class="section-head">
      <div>
        <div class="section-title">检测中心</div>
        <div class="section-desc">支持手工特征检测，也支持实时流量演示、自动特征提取与 AI 判定。</div>
      </div>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="手工检测" name="manual">
        <div class="section-head">
          <div>
            <div class="card-title">单条流量检测</div>
            <div class="section-desc">输入关键流量特征后，系统会返回检测结果、攻击类型和风险等级。</div>
          </div>
          <div class="action-row">
            <el-button @click="fillBenignSample">填入正常样本</el-button>
            <el-button type="warning" @click="fillAttackSample">填入攻击样本</el-button>
            <el-button type="primary" @click="handleDetect">立即检测</el-button>
          </div>
        </div>

        <el-form label-position="top" :model="form">
          <el-row :gutter="16">
            <el-col :xs="24" :md="8">
              <el-form-item label="源 IP">
                <el-input v-model="form.srcIp" placeholder="例如：10.0.0.8" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="流持续时间">
                <el-input-number v-model="form.flowDuration" :min="0" :step="1" style="width:100%;" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="正向数据包总数">
                <el-input-number v-model="form.totalFwdPackets" :min="0" :step="1" style="width:100%;" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="反向数据包总数">
                <el-input-number v-model="form.totalBackwardPackets" :min="0" :step="1" style="width:100%;" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="每秒字节数">
                <el-input-number v-model="form.flowBytesPerSec" :min="0" :step="1" style="width:100%;" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="每秒数据包数">
                <el-input-number v-model="form.flowPacketsPerSec" :min="0" :step="1" style="width:100%;" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <el-card v-if="result" style="margin-top:12px;" shadow="never">
          <template #header>
            <div class="card-title">检测结果</div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="检测标签">{{ formatLabel(result.label) }}</el-descriptions-item>
            <el-descriptions-item label="攻击类型">{{ formatAttackType(result.attackType) }}</el-descriptions-item>
            <el-descriptions-item label="置信度">{{ formatProbability(result.probability) }}</el-descriptions-item>
            <el-descriptions-item label="风险等级">{{ formatRisk(result.riskLevel) }}</el-descriptions-item>
            <el-descriptions-item label="命中黑名单">{{ result.blacklisted ? '是' : '否' }}</el-descriptions-item>
            <el-descriptions-item label="结果说明">{{ formatMessage(result.message) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="实时检测演示" name="realtime">
        <div class="section-head">
          <div>
            <div class="card-title">实时流量演示</div>
            <div class="section-desc">由后端周期性生成实时流量摘要，自动提取特征并调用 AI 模型，结果通过 WebSocket 推送到页面。</div>
          </div>
          <div class="action-row">
            <el-radio-group v-model="realtimeScenario">
              <el-radio-button label="normal">正常流量</el-radio-button>
              <el-radio-button label="attack">攻击流量</el-radio-button>
            </el-radio-group>
            <el-input-number v-model="intervalMs" :min="1000" :step="1000" style="width: 140px;" />
            <el-button type="primary" :disabled="realtimeRunning" @click="startRealtimeDemo">开始实时检测</el-button>
            <el-button :disabled="!realtimeRunning" @click="stopRealtimeDemo">停止检测</el-button>
          </div>
        </div>

        <el-row :gutter="16">
          <el-col :xs="24" :md="6">
            <div class="stat-card">
              <div class="stat-title">任务状态</div>
              <div class="stat-value" style="font-size:22px;">{{ realtimeRunning ? '运行中' : '未启动' }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :md="6">
            <div class="stat-card">
              <div class="stat-title">当前场景</div>
              <div class="stat-value" style="font-size:22px;">{{ realtimeScenario === 'attack' ? '攻击流量' : '正常流量' }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :md="6">
            <div class="stat-card">
              <div class="stat-title">本轮数据包数</div>
              <div class="stat-value">{{ realtimePacketCount }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :md="6">
            <div class="stat-card">
              <div class="stat-title">已执行轮次</div>
              <div class="stat-value">{{ realtimeRunCount }}</div>
            </div>
          </el-col>
        </el-row>

        <el-alert
          style="margin-top:16px;"
          :closable="false"
          type="info"
          :title="`流 ID：${realtimeStreamId}，最近一次推送时间：${lastRealtimeTime || '暂无'}`"
        />

        <el-card v-if="realtimeResult" style="margin-top:16px;" shadow="never">
          <template #header>
            <div class="card-title">最新实时检测结果</div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="检测标签">{{ formatLabel(realtimeResult.detectResult.label) }}</el-descriptions-item>
            <el-descriptions-item label="攻击类型">{{ formatAttackType(realtimeResult.detectResult.attackType) }}</el-descriptions-item>
            <el-descriptions-item label="风险等级">{{ formatRisk(realtimeResult.detectResult.riskLevel) }}</el-descriptions-item>
            <el-descriptions-item label="置信度">{{ formatProbability(realtimeResult.detectResult.probability) }}</el-descriptions-item>
            <el-descriptions-item label="源 IP">{{ realtimeResult.extractedFeatures.src_ip }}</el-descriptions-item>
            <el-descriptions-item label="本轮数据包数">{{ realtimeResult.packetCount }}</el-descriptions-item>
          </el-descriptions>

          <el-divider />

          <el-descriptions :column="2" border>
            <el-descriptions-item label="流持续时间">{{ Math.round(Number(realtimeResult.extractedFeatures['Flow Duration'] || 0)) }}</el-descriptions-item>
            <el-descriptions-item label="正向数据包总数">{{ realtimeResult.extractedFeatures['Total Fwd Packets'] }}</el-descriptions-item>
            <el-descriptions-item label="反向数据包总数">{{ realtimeResult.extractedFeatures['Total Backward Packets'] }}</el-descriptions-item>
            <el-descriptions-item label="每秒字节数">{{ Math.round(Number(realtimeResult.extractedFeatures['Flow Bytes/s'] || 0)) }}</el-descriptions-item>
            <el-descriptions-item label="每秒数据包数">{{ Math.round(Number(realtimeResult.extractedFeatures['Flow Packets/s'] || 0) * 100) / 100 }}</el-descriptions-item>
            <el-descriptions-item label="结果说明">{{ formatMessage(realtimeResult.detectResult.message) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onBeforeUnmount, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { detectApi, startRealtimeTaskApi, stopRealtimeTaskApi } from '../api/nids'

const activeTab = ref('manual')
const result = ref(null)
const realtimeResult = ref(null)
const realtimeRunning = ref(false)
const realtimeScenario = ref('normal')
const realtimePacketCount = ref(0)
const realtimeRunCount = ref(0)
const lastRealtimeTime = ref('')
const intervalMs = ref(3000)
const realtimeStreamId = ref('demo-realtime')

let realtimeSocket = null

const form = reactive({
  srcIp: '10.0.0.8',
  flowDuration: 12345,
  totalFwdPackets: 10,
  totalBackwardPackets: 8,
  flowBytesPerSec: 1000,
  flowPacketsPerSec: 2
})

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

const formatMessage = value => {
  if (!value) return '检测已完成'
  if (value === 'Detection completed') return '检测已完成'
  return value
}

const connectRealtimeSocket = () => {
  if (realtimeSocket && [WebSocket.OPEN, WebSocket.CONNECTING].includes(realtimeSocket.readyState)) {
    return Promise.resolve()
  }

  return new Promise((resolve, reject) => {
    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const socketUrl = `${protocol}://127.0.0.1:8080/ws/realtime-detect`
    realtimeSocket = new WebSocket(socketUrl)

    realtimeSocket.onopen = () => resolve()
    realtimeSocket.onerror = () => reject(new Error('实时通道连接失败'))
    realtimeSocket.onmessage = (event) => {
      try {
        const payload = JSON.parse(event.data)
        if (payload.streamId !== realtimeStreamId.value) {
          return
        }

        lastRealtimeTime.value = payload.timestamp || ''

        if (payload.event === 'result' && payload.data) {
          realtimeResult.value = payload.data
          realtimePacketCount.value = payload.data.packetCount || 0
          realtimeRunCount.value += 1
          realtimeRunning.value = true
        } else if (payload.event === 'stopped') {
          realtimeRunning.value = false
        } else if (payload.event === 'error') {
          realtimeRunning.value = false
          ElMessage.error(payload.message || '实时检测任务执行失败')
        }
      } catch (error) {
        ElMessage.error('实时检测结果解析失败')
      }
    }

    realtimeSocket.onclose = () => {
      realtimeRunning.value = false
    }
  })
}

const closeRealtimeSocket = () => {
  if (realtimeSocket) {
    realtimeSocket.close()
    realtimeSocket = null
  }
}

const handleDetect = async () => {
  try {
    const res = await detectApi({
      features: {
        'Flow Duration': form.flowDuration,
        'Total Fwd Packets': form.totalFwdPackets,
        'Total Backward Packets': form.totalBackwardPackets,
        'Flow Bytes/s': form.flowBytesPerSec,
        'Flow Packets/s': form.flowPacketsPerSec,
        src_ip: form.srcIp
      }
    })
    result.value = res.data
    ElMessage.success('检测完成')
  } catch (error) {
    ElMessage.error(String(error))
  }
}

const startRealtimeDemo = async () => {
  try {
    await connectRealtimeSocket()
    realtimeRunCount.value = 0
    const res = await startRealtimeTaskApi({
      streamId: realtimeStreamId.value,
      scenario: realtimeScenario.value,
      intervalMs: intervalMs.value
    })
    realtimeRunning.value = !!res.data?.running
    ElMessage.success('实时检测任务已启动')
  } catch (error) {
    realtimeRunning.value = false
    ElMessage.error(String(error))
  }
}

const stopRealtimeDemo = async () => {
  try {
    await stopRealtimeTaskApi(realtimeStreamId.value)
    realtimeRunning.value = false
    ElMessage.success('实时检测任务已停止')
  } catch (error) {
    ElMessage.error(String(error))
  }
}

const fillAttackSample = () => {
  form.srcIp = '192.168.1.66'
  form.flowDuration = 80000
  form.totalFwdPackets = 480
  form.totalBackwardPackets = 390
  form.flowBytesPerSec = 90000
  form.flowPacketsPerSec = 860
}

const fillBenignSample = () => {
  form.srcIp = '10.0.0.8'
  form.flowDuration = 12345
  form.totalFwdPackets = 10
  form.totalBackwardPackets = 8
  form.flowBytesPerSec = 1000
  form.flowPacketsPerSec = 2
}

onBeforeUnmount(() => {
  if (realtimeRunning.value) {
    stopRealtimeTaskApi(realtimeStreamId.value).catch(() => {})
  }
  closeRealtimeSocket()
})
</script>
