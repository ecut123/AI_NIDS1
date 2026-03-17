<template>
  <el-container class="main-shell">
    <el-aside width="248px" class="sidebar">
      <div class="brand-block">
        <div class="brand-title">智御 AI-NIDS</div>
        <div class="brand-subtitle">网络入侵检测与告警平台</div>
      </div>

      <el-menu
        :default-active="$route.path"
        background-color="transparent"
        text-color="#c7d7ee"
        active-text-color="#ffffff"
        router
      >
        <el-menu-item index="/app/dashboard">数据总览</el-menu-item>
        <el-menu-item index="/app/detection">单条检测</el-menu-item>
        <el-menu-item index="/app/records">检测记录</el-menu-item>
        <el-menu-item index="/app/alerts">告警中心</el-menu-item>
        <el-menu-item index="/app/blacklist">黑名单管理</el-menu-item>
        <el-menu-item index="/app/batch">批量检测</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <div class="top-bar-title">AI 驱动的网络入侵检测系统</div>
          <div class="topbar-subtitle">统一检测、告警联动、风险可视化</div>
        </div>

        <div class="topbar-actions">
          <el-button @click="theme.toggleTheme()" plain>
            {{ theme.dark ? '切换浅色模式' : '切换深色模式' }}
          </el-button>
          <span class="user-name">{{ auth.username }}</span>
          <el-button type="danger" plain @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="content-area">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useThemeStore } from '../stores/theme'

const auth = useAuthStore()
const theme = useThemeStore()
const router = useRouter()

const logout = () => {
  auth.logout()
  router.push('/login')
}
</script>
