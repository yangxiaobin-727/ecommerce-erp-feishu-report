<script setup>
import { onMounted, ref } from 'vue'
import { getHealth } from '../api/system'
import {
  Bell,
  Box,
  ChatDotRound,
  DataAnalysis,
  Document,
  Refresh,
  Tickets,
  Warning,
} from '@element-plus/icons-vue'

const menuItems = [
  { path: '/dashboard', label: '首页经营看板', icon: DataAnalysis },
  { path: '/sync-log', label: '数据同步', icon: Refresh },
  { path: '/orders', label: '订单列表', icon: Tickets },
  { path: '/inventory', label: '商品库存', icon: Box },
  { path: '/alerts', label: '预警中心', icon: Warning },
  { path: '/reports', label: '经营日报', icon: Document },
  { path: '/notifications', label: '飞书通知', icon: Bell },
  { path: '/ai-ask', label: 'AI 经营问答', icon: ChatDotRound },
]

const serviceOnline = ref(false)
onMounted(async () => {
  try { await getHealth(); serviceOnline.value = true }
  catch { serviceOnline.value = false }
})
</script>

<template>
  <el-container class="app-shell">
    <el-aside class="app-sidebar" width="220px">
      <div class="brand">
        <div class="brand-mark">E</div>
        <div class="brand-copy">
          <strong>电商数据助手</strong>
          <span>ERP AUTOMATION</span>
        </div>
      </div>

      <el-menu
        class="sidebar-menu"
        :default-active="$route.path"
        router
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <span class="status-dot" :class="{ 'is-offline': !serviceOnline }" />
        <span>{{ serviceOnline ? '演示服务运行中' : '后端服务未连接' }}</span>
      </div>
    </el-aside>

    <el-container class="app-workspace">
      <el-header class="app-header" height="56px">
        <div class="system-title">电商 ERP 数据自动化与飞书经营日报系统</div>
        <div class="header-meta">
          <span class="version-badge">v0.1 Demo</span>
          <el-tag type="warning" effect="light" round>模拟 ERP 数据环境</el-tag>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.app-shell {
  min-width: 1180px;
  min-height: 100vh;
  background: var(--color-bg);
}

.app-sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 10;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--color-card);
  border-right: 1px solid var(--color-border);
  box-shadow: 4px 0 18px rgb(31 35 41 / 3%);
}

.brand {
  display: flex;
  align-items: center;
  height: 72px;
  padding: 0 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.brand-mark {
  display: grid;
  width: 36px;
  height: 36px;
  margin-right: 11px;
  color: #fff;
  font-size: 19px;
  font-weight: 800;
  place-items: center;
  background: linear-gradient(135deg, var(--color-primary), #4c9aff);
  border-radius: 10px;
  box-shadow: 0 6px 14px rgb(22 119 255 / 24%);
}

.brand-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 3px;
}

.brand-copy strong {
  color: var(--color-text);
  font-size: 15px;
  white-space: nowrap;
}

.brand-copy span {
  color: var(--color-text-tertiary);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 1.3px;
}

.sidebar-menu {
  flex: 1;
  padding: 12px 10px;
  border-right: 0;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 46px;
  margin-bottom: 4px;
  color: var(--color-text-secondary);
  border-radius: 8px;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  color: var(--color-primary);
  font-weight: 600;
  background: var(--color-primary-soft);
}

.sidebar-menu :deep(.el-menu-item.is-active::before) {
  position: absolute;
  left: 0;
  width: 3px;
  height: 22px;
  background: var(--color-primary);
  border-radius: 0 3px 3px 0;
  content: '';
}

.sidebar-footer {
  display: flex;
  align-items: center;
  height: 54px;
  padding: 0 20px;
  color: var(--color-text-tertiary);
  font-size: 12px;
  border-top: 1px solid var(--color-border-light);
}

.status-dot {
  width: 7px;
  height: 7px;
  margin-right: 8px;
  background: var(--color-success);
  border-radius: 50%;
  box-shadow: 0 0 0 3px rgb(82 196 26 / 12%);
}

.status-dot.is-offline {
  background: var(--color-danger);
  box-shadow: 0 0 0 3px rgb(255 77 79 / 12%);
}

.app-workspace {
  min-width: 0;
  margin-left: 220px;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgb(255 255 255 / 94%);
  border-bottom: 1px solid var(--color-border);
  backdrop-filter: blur(12px);
}

.system-title {
  overflow: hidden;
  color: var(--color-text);
  font-size: 16px;
  font-weight: 650;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.header-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.version-badge {
  padding: 4px 9px;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 600;
  background: var(--color-primary-soft);
  border-radius: 6px;
}

.app-main {
  min-height: calc(100vh - 56px);
  padding: 24px;
  overflow: visible;
  background: var(--color-bg);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(4px);
}
</style>
