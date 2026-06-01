<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside class="layout-sidebar" :class="{ 'is-collapsed': isCollapsed }">
      <div class="sidebar-logo">
        <span class="logo-icon">🌸</span>
        <span class="logo-text" v-show="!isCollapsed">SheWell</span>
      </div>

      <!-- 模式切换器 - 默认显示当前模式，点击可展开编辑 -->
      <div
        class="sidebar-mode-switcher"
        :class="{ 'is-collapsed': isCollapsed, 'is-editing': isEditingMode }"
      >
        <div class="mode-label" v-if="!isCollapsed">
          <span>当前模式</span>
          <el-button
            v-if="!isCollapsed"
            link
            :icon="isEditingMode ? Check : Edit"
            class="edit-btn"
            @click.stop="isEditingMode = !isEditingMode"
          />
        </div>
        <div class="mode-options" @click="!isCollapsed && (isEditingMode = !isEditingMode)">
          <template v-for="m in modeOptions" :key="m.value">
            <el-tooltip
              v-if="isEditingMode || app.mode === m.value"
              :content="m.label"
              placement="right"
              :disabled="!isCollapsed"
            >
              <div
                class="mode-opt-item"
                :class="[m.value, { active: app.mode === m.value }]"
                @click.stop="changeMode(m.value)"
              >
                <span class="opt-icon">{{ m.icon }}</span>
                <span class="opt-text" v-if="!isCollapsed">{{ m.label }}</span>
                <el-icon v-if="!isCollapsed && isEditingMode && app.mode === m.value" class="active-check"><Select /></el-icon>
              </div>
            </el-tooltip>
          </template>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapsed"
        router
      >
        <el-menu-item
          v-for="item in menuItems"
          :key="item.path"
          :index="item.path"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.label }}</template>
        </el-menu-item>
      </el-menu>

      <!-- 侧边栏底部：折叠切换 & 用户 -->
      <div class="sidebar-footer">
        <div class="collapse-toggle" @click="isCollapsed = !isCollapsed">
          <el-icon><Expand v-if="isCollapsed" /><Fold v-else /></el-icon>
          <span v-if="!isCollapsed">收起侧边栏</span>
        </div>

        <div class="sidebar-user">
          <el-dropdown trigger="click" class="user-dropdown">
            <div class="user-trigger">
              <el-avatar
                :size="32"
                :src="auth.avatar"
                class="user-avatar-img"
                :style="{ background: avatarColor }"
              >
                {{ auth.nickname?.charAt(0)?.toUpperCase() || 'U' }}
              </el-avatar>
              <div class="user-info" v-if="!isCollapsed">
                <div class="user-name">{{ auth.nickname || '用户' }}</div>
                <div class="user-status">在线</div>
              </div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/settings')">个人设置</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="layout-main">
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 搜索 -->
          <el-input
            class="header-search"
            placeholder="搜索..."
            :prefix-icon="Search"
            width="200"
          />

          <!-- 通知 -->
          <el-badge :value="3" :max="99" class="header-badge">
            <el-button :icon="Bell" circle />
          </el-badge>

          <!-- 退出 -->
          <el-button :icon="SwitchButton" @click="logout" text>
            退出
          </el-button>
        </div>
      </el-header>

      <!-- 页面内容 -->
      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import {
  House, Calendar, Sugar, ChatDotRound, Reading,
  DataLine, TrendCharts, Bell, Setting, Search,
  UserFilled, SwitchButton, Expand, Fold, Cpu,
  Edit, Check, Select
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const app = useAppStore()

const isCollapsed = ref(false)
const isEditingMode = ref(false)

onMounted(() => {
  if (auth.isLoggedIn) {
    auth.fetchProfile()
  }
})

function changeMode(mode: string) {
  app.setMode(mode)
  isEditingMode.value = false
}

const modeOptions = [
  { value: 'period', label: '经期管理', icon: '🩸' },
  { value: 'trying', label: '备孕中', icon: '🤰' },
  { value: 'pregnant', label: '怀孕中', icon: '🤱' },
  { value: 'nursing', label: '妈妈模式', icon: '🍼' },
]

const menuItems = [
  { path: '/home', label: '首页', icon: House },
  { path: '/ai', label: 'AI 健康助手', icon: Cpu },
  { path: '/period', label: '经期管理', icon: Calendar },
  { path: '/pregnancy', label: '备孕/怀孕', icon: Sugar },
  { path: '/community', label: '社区', icon: ChatDotRound },
  { path: '/knowledge', label: '知识库', icon: Reading },
  { path: '/health', label: '健康报告', icon: DataLine },
  { path: '/fertility', label: '生育力评估', icon: TrendCharts },
  { path: '/reminder', label: '健康提醒', icon: Bell },
  { path: '/settings', label: '设置', icon: Setting },
]

const activeMenu = computed(() => route.path)

const pageTitleMap: Record<string, string> = {
  '/home': '首页',
  '/ai': 'AI 健康助手',
  '/period': '经期管理',
  '/pregnancy': '备孕/怀孕',
  '/community': '社区',
  '/knowledge': '知识库',
  '/health': '健康报告',
  '/fertility': '生育力评估',
  '/reminder': '健康提醒',
  '/settings': '设置',
}

const pageTitle = computed(() => pageTitleMap[route.path] || 'SheWell')

const avatarColor = computed(() => {
  const name = auth.nickname || 'User'
  const colors = ['#E91E63', '#9C27B0', '#2196F3', '#4CAF50', '#FF9800']
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.layout-container {
  height: 100vh;
}

// --------------------------------------------
// 侧边栏
// --------------------------------------------
.layout-sidebar {
  width: 260px !important;
  background: $she-white;
  border-right: 1px solid $she-border;
  display: flex;
  flex-direction: column;
  transition: all $she-transition-normal;
  z-index: $she-z-sticky;

  &.is-collapsed {
    width: 80px !important;
  }
}

.sidebar-logo {
  padding: $she-space-6;
  @include flex-center;
  gap: $she-space-3;
  height: 80px;
  overflow: hidden;

  .logo-icon {
    font-size: 32px;
    flex-shrink: 0;
  }

  .logo-text {
    font-size: $she-font-size-2xl;
    font-weight: $she-font-weight-bold;
    color: $she-primary;
    letter-spacing: 1px;
    white-space: nowrap;
  }
}

// 模式切换器
.sidebar-mode-switcher {
  padding: 0 $she-space-4 $she-space-4;

  &.is-collapsed {
    padding: 0 $she-space-2 $she-space-4;
  }

  .mode-label {
    font-size: 12px;
    color: $she-muted;
    margin-bottom: $she-space-2;
    padding-left: $she-space-2;
    font-weight: 600;
    text-transform: uppercase;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .edit-btn {
      height: auto;
      padding: 0;
      color: $she-muted;
      &:hover { color: $she-primary; }
    }
  }

  .mode-options {
    background: $she-bg;
    border-radius: $she-radius-lg;
    padding: 4px;
    display: flex;
    flex-direction: column;
    gap: 2px;
    transition: all $she-transition-normal;
  }

  .mode-opt-item {
    display: flex;
    align-items: center;
    gap: $she-space-3;
    padding: $she-space-2 $she-space-3;
    border-radius: $she-radius-md;
    cursor: pointer;
    transition: all $she-transition-fast;
    color: $she-sub;
    position: relative;

    .opt-icon { font-size: 18px; }
    .opt-text { font-size: $she-font-size-sm; font-weight: 500; white-space: nowrap; }
    .active-check {
      margin-left: auto;
      font-size: 14px;
      color: $she-primary;
    }

    &:hover {
      background: rgba($she-primary, 0.05);
      color: $she-primary;
    }

    &.active {
      background: $she-white;
      color: $she-primary;
      box-shadow: $she-shadow-sm;
      font-weight: 600;
    }

    &.period.active { color: $she-period; }
    &.trying.active { color: $she-trying; }
    &.pregnant.active { color: $she-pregnant; }
    &.nursing.active { color: $she-nursing; }
  }

  &.is-editing .mode-options {
    background: rgba($she-primary, 0.03);
    border: 1px dashed rgba($she-primary, 0.2);
  }
}

.sidebar-menu {
  flex: 1;
  padding: 0 $she-space-3;
  overflow-y: auto;
  border-right: none;
  @include custom-scrollbar;

  .is-collapsed & {
    padding: 0;
  }

  :deep(.el-menu-tooltip__trigger) {
    justify-content: center;
  }
  :deep(.el-menu) {
    border-right: none;

    &.el-menu--collapse {
      width: 100% !important;
      display: flex;
      flex-direction: column;
      align-items: center;
    }
  }

  .el-menu-item {
    height: 48px;
    line-height: 48px;
    margin-bottom: $she-space-1;
    border-radius: $she-radius-lg;
    color: $she-sub;
    display: flex;
    align-items: center;

    .el-icon {
      font-size: 18px;
      margin-right: $she-space-3;
      transition: margin 0.3s;
    }

    .is-collapsed & {
      justify-content: center;
      padding: 0 !important;
      margin: $she-space-1 auto;
      width: 48px;

      .el-icon {
        margin: 0;
      }
    }

    &:hover {
      background: $she-primary-bg !important;
      color: $she-primary;
    }

    &.is-active {
      background: $she-primary-bg !important;
      color: $she-primary;
      font-weight: $she-font-weight-semibold;
    }
  }
}

.sidebar-footer {
  border-top: 1px solid $she-border;
  padding: $she-space-2;
}

.collapse-toggle {
  display: flex;
  align-items: center;
  gap: $she-space-3;
  padding: $she-space-3 $she-space-4;
  color: $she-muted;
  cursor: pointer;
  font-size: $she-font-size-sm;
  transition: color $she-transition-fast;

  &:hover {
    color: $she-primary;
  }

  .el-icon { font-size: 18px; }
}

.sidebar-user {
  padding: $she-space-2;

  .user-dropdown {
    width: 100%;
  }

  .user-trigger {
    display: flex;
    align-items: center;
    gap: $she-space-3;
    cursor: pointer;
    padding: $she-space-2;
    border-radius: $she-radius-md;
    transition: background $she-transition-fast;

    &:hover {
      background: $she-bg;
    }
  }

  .user-info {
    flex: 1;
    min-width: 0;
  }

  .user-name {
    font-size: $she-font-size-sm;
    font-weight: $she-font-weight-medium;
    color: $she-text;
    @include text-ellipsis(1);
  }

  .user-status {
    font-size: 11px;
    color: $she-success;
    display: flex;
    align-items: center;
    gap: 4px;

    &::before {
      content: '';
      width: 6px;
      height: 6px;
      background: currentColor;
      border-radius: 50%;
    }
  }
}

// --------------------------------------------
// 顶部栏
// --------------------------------------------
.layout-header {
  background: $she-white;
  border-bottom: 1px solid $she-border;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 $she-space-6;
  height: 72px !important;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: $she-space-1;

  .page-title {
    font-size: $she-font-size-xl;
    font-weight: $she-font-weight-semibold;
    color: $she-title;
    line-height: 1.2;
  }

  .el-breadcrumb {
    font-size: $she-font-size-xs;

    :deep(.el-breadcrumb__inner) {
      color: $she-muted;
      &.is-link:hover { color: $she-primary; }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: $she-space-4;

  .header-search {
    width: 200px;

    :deep(.el-input__wrapper) {
      border-radius: $she-radius-full;
    }
  }

  .header-badge {
    :deep(.el-badge__content) {
      background: $she-primary;
    }
  }
}

// --------------------------------------------
// 主内容区
// --------------------------------------------
.layout-content {
  background: $she-bg;
  padding: $she-space-6;
  overflow-y: auto;
  @include custom-scrollbar;
}
</style>
