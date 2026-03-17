<template>
  <div class="login-page">
    <div class="login-panel page-card">
      <div class="login-badge">安全运营平台</div>
      <div class="login-title">欢迎登录 AI 网络入侵检测系统</div>
      <div class="login-desc">面向实时检测、告警联动和风险分析的一体化控制台</div>

      <el-form :model="form" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-button class="login-btn" type="primary" @click="handleLogin">
          立即登录
        </el-button>
      </el-form>

      <div class="login-tip">
        默认账号：admin / 123456
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { loginApi } from '../api/nids'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({
  username: 'admin',
  password: '123456'
})

const handleLogin = async () => {
  try {
    const res = await loginApi(form)
    auth.setAuth(res.data.token, res.data.username)
    ElMessage.success('登录成功')
    router.push('/app/dashboard')
  } catch (e) {
    ElMessage.error(String(e))
  }
}
</script>
