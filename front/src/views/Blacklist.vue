<template>
  <div class="page-card">
    <div class="section-head">
      <div>
        <div class="section-title">黑名单管理</div>
        <div class="section-desc">维护高风险来源地址，命中后将直接触发重点告警。</div>
      </div>
      <div class="action-row">
        <el-input v-model="ip" placeholder="请输入 IP 地址" style="width:240px;" />
        <el-button type="danger" @click="addIp">加入黑名单</el-button>
      </div>
    </div>

    <el-table :data="list" stripe border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="ip" label="IP 地址" />
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="createTime" label="加入时间" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button type="danger" size="small" @click="del(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addBlacklistApi, deleteBlacklistApi, getBlacklistApi } from '../api/nids'

const list = ref([])
const ip = ref('')

const loadData = async () => {
  const res = await getBlacklistApi()
  list.value = res.data
}

const addIp = async () => {
  if (!ip.value) return ElMessage.warning('请输入 IP 地址')
  await addBlacklistApi({ ip: ip.value, remark: '人工加入黑名单' })
  ElMessage.success('已加入黑名单')
  ip.value = ''
  loadData()
}

const del = async id => {
  await deleteBlacklistApi(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
