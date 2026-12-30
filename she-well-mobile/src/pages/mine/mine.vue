<template>
  <view class="mine-page">
    <!-- 用户信息卡片 -->
    <view class="profile-header animate-fade-in">
      <view class="profile-bg-wrapper">
        <view class="profile-bg-pattern"></view>
        <view class="profile-bg-blur"></view>
      </view>
      <view class="profile-content">
        <view class="profile-main">
          <view class="avatar-wrapper">
            <image class="avatar" :src="avatar || '/static/avatar-default.png'" mode="aspectFill" />
            <view class="avatar-ring"></view>
          </view>
          <view class="user-info">
            <view class="nickname-row">
              <text class="nickname">{{ nickname || '小仙女' }}</text>
              <text class="vip-badge" v-if="isLoggedIn">PRO</text>
            </view>
            <view class="user-mode" v-if="modeLabel">
              <view class="mode-tag-glass">
                <text class="dot"></text>
                {{ modeLabel }}
              </view>
            </view>
          </view>
          <view class="header-actions">
            <view class="action-circle-btn" @click="toSettings">
              <SheIcon class="icon" name="settings" :size="42"/>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 统计数据 - 悬浮效果 -->
    <view class="stats-card animate-slide-up">
      <view class="stat-item" @click="toStats('cycle')">
        <text class="stat-num">{{ statsData.checkinDays }}</text>
        <text class="stat-label">打卡天数</text>
      </view>
      <view class="stat-item" @click="toStats('period')">
        <text class="stat-num">{{ statsData.periodCount }}</text>
        <text class="stat-label">记录经期</text>
      </view>
      <view class="stat-item" @click="toCommunity">
        <text class="stat-num">{{ statsData.postCount }}</text>
        <text class="stat-label">发布动态</text>
      </view>
      <view class="stat-item">
        <text class="stat-num">{{ statsData.achievementCount }}</text>
        <text class="stat-label">获得成就</text>
      </view>
    </view>

    <!-- 成就展示 - 增强视觉 -->
    <view class="section-container animate-slide-up" style="animation-delay: 0.1s">
      <view class="section-header" @click="toAchievement">
        <view class="header-left">
          <SheIcon class="header-icon" name="award" :size="42"/>
          <text class="section-title">荣誉成就</text>
        </view>
        <text class="section-more">查看勋章墙 ></text>
      </view>
      <scroll-view class="achievement-scroll" scroll-x show-scrollbar="false">
        <view class="achievement-list">
          <view
            v-for="a in achievements"
            :key="a.id"
            class="achievement-badge"
            :class="{ locked: !a.unlocked }"
          >
            <view class="badge-bg">
              <text class="badge-icon">{{ a.icon || '🏆' }}</text>
            </view>
            <text class="badge-name">{{ a.name }}</text>
          </view>
          <view class="achievement-empty" v-if="!achievements.length">
            <text class="empty-text">完成打卡即可获得成就哦 ✨</text>
          </view>
          <view class="achievement-more-card" v-if="achievements.length >= 6" @click="toAchievement">
            <text class="more-icon">...</text>
            <text class="more-text">更多</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 功能菜单 - 网格化设计 -->
    <view class="grid-menu-container animate-slide-up" style="animation-delay: 0.2s">
      <view class="grid-menu">
        <view class="grid-item" @click="toKnowledge">
          <view class="item-icon-box blue"><SheIcon name="book" :size="42"/></view>
          <text class="item-label">知识库</text>
        </view>
        <view class="grid-item" @click="toReport">
          <view class="item-icon-box purple"><SheIcon name="chart" :size="42"/></view>
          <text class="item-label">健康报告</text>
        </view>
        <view class="grid-item" @click="toFertility">
          <view class="item-icon-box green"><text>🌈</text></view>
          <text class="item-label">生育评估</text>
        </view>
        <view class="grid-item" @click="toReminder">
          <view class="item-icon-box orange"><SheIcon name="clock" :size="42"/></view>
          <text class="item-label">健康提醒</text>
        </view>
      </view>
    </view>

    <!-- 列表菜单 -->
    <view class="list-menu animate-slide-up" style="animation-delay: 0.3s">
      <view class="menu-item" @click="toExpert">
        <view class="menu-left">
          <SheIcon class="menu-icon" name="expert" :size="42"/>
          <text class="menu-label">专家问答</text>
        </view>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="toNotification">
        <view class="menu-left">
          <SheIcon class="menu-icon" name="bell" :size="42"/>
          <text class="menu-label">消息通知</text>
        </view>
        <view class="menu-right">
          <text class="unread-dot" v-if="hasUnread"></text>
          <text class="menu-arrow">></text>
        </view>
      </view>
      <view class="menu-item" @click="toSettings">
        <view class="menu-left">
          <SheIcon class="menu-icon" name="settings" :size="42"/>
          <text class="menu-label">账号设置</text>
        </view>
        <text class="menu-arrow">></text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section animate-slide-up" style="animation-delay: 0.4s" v-if="isLoggedIn">
      <button class="logout-btn-alt" @click="logout">退出登录</button>
    </view>
    
    <view class="tabbar-placeholder" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { user, achievement, checkin, period as periodApi, notification } from '@/api/index.js'

const nickname = ref('')
const avatar = ref('')
const modeLabel = ref('')
const isLoggedIn = ref(!!uni.getStorageSync('sw_token'))
const hasUnread = ref(false)
const statsData = ref({ checkinDays: 0, periodCount: 0, postCount: 0, achievementCount: 0 })
const achievements = ref([])

async function loadProfile() {
  try {
    const res = await user.getProfile()
    if (res) {
      nickname.value = res.nickname || '小仙女'
      avatar.value = res.avatar || ''
      const modeMap = { period: '经期模式', trying: '备孕模式', pregnancy: '怀孕模式', nursing: '育儿模式' }
      modeLabel.value = modeMap[res.currentMode] || '健康管理'
    }
  } catch {}
}

async function loadStats() {
  try {
    const checkinRes = await checkin.list()
    if (Array.isArray(checkinRes)) statsData.value.checkinDays = checkinRes.length
  } catch {}
  try {
    const periodRes = await periodApi.list()
    if (Array.isArray(periodRes)) statsData.value.periodCount = periodRes.length
  } catch {}
}

async function loadAchievements() {
  try {
    const res = await achievement.my()
    if (Array.isArray(res)) {
      statsData.value.achievementCount = res.length
      achievements.value = res.slice(0, 6).map(a => ({
        id: a.achievementId,
        icon: a.icon || '🏆',
        name: a.name || '成就',
        unlocked: a.status === 1
      }))
    }
  } catch {}
}

function toStats(type) { uni.showToast({ title: '数据统计', icon: 'none' }) }
function toCommunity() { uni.switchTab({ url: '/pages/index/index' }) }
function toExpert() { uni.showToast({ title: '专家问答', icon: 'none' }) }
function toReport() { uni.navigateTo({ url: '/pages/report/index' }) }
function toKnowledge() { uni.showToast({ title: '健康知识', icon: 'none' }) }
function toNotification() { uni.showToast({ title: '消息通知', icon: 'none' }) }
function toSettings() { uni.showToast({ title: '设置', icon: 'none' }) }
function toAchievement() { uni.showToast({ title: '成就系统', icon: 'none' }) }
function toFertility() { uni.navigateTo({ url: '/pages/fertility/index' }) }
function toReminder() { uni.navigateTo({ url: '/pages/reminder/index' }) }

function logout() {
  uni.showModal({
    title: '提示',
    content: '确定退出当前的登录账号吗？',
    confirmColor: '#E91E63',
    success: res => {
      if (res.confirm) {
        uni.removeStorageSync('sw_token')
        uni.removeStorageSync('sw_user')
        uni.removeStorageSync('sw_mode')
        isLoggedIn.value = false
        uni.reLaunch({ url: '/pages/login/login' })
      }
    }
  })
}

onMounted(() => {
  const token = uni.getStorageSync('sw_token')
  if (!token) {
    uni.reLaunch({ url: '/pages/login/login' })
  } else {
    loadProfile()
    loadStats()
    loadAchievements()
    notification.unreadCount().then(value=>{hasUnread.value=Number(value?.count??value)>0}).catch(()=>{})
  }
})
</script>

<style lang="scss" scoped>
@import "../../uni.scss";

.mine-page {
  min-height: 100vh;
  background: $she-bg;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

// --------------------------------------------
// 增强型头部
// --------------------------------------------
.profile-header {
  position: relative;
  height: 420rpx;
  overflow: hidden;
}

.profile-bg-wrapper {
  position: absolute;
  inset: 0;
  background: $she-gradient-primary;
}

.profile-bg-pattern {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255,255,255,0.15) 2rpx, transparent 2rpx);
  background-size: 40rpx 40rpx;
  opacity: 0.5;
}

.profile-bg-blur {
  position: absolute;
  bottom: -100rpx;
  right: -100rpx;
  width: 400rpx;
  height: 400rpx;
  background: radial-gradient(circle, rgba(255,255,255,0.3) 0%, transparent 70%);
  filter: blur(40rpx);
}

.profile-content {
  position: relative;
  z-index: 10;
  padding: 120rpx 40rpx 0;
}

.profile-main {
  display: flex;
  align-items: center;
}

.avatar-wrapper {
  position: relative;
  width: 160rpx;
  height: 160rpx;
}

.avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 8rpx solid rgba(255,255,255,0.3);
  background: #fff;
}

.avatar-ring {
  position: absolute;
  inset: -12rpx;
  border-radius: 50%;
  border: 2rpx solid rgba(255,255,255,0.5);
  animation: pulse 3s infinite;
}

.user-info {
  flex: 1;
  margin-left: 32rpx;
}

.nickname-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.nickname {
  font-size: 44rpx;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 2rpx 4rpx rgba(0,0,0,0.1);
}

.vip-badge {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #8B4513;
  font-size: 18rpx;
  font-weight: 900;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  box-shadow: 0 4rpx 10rpx rgba(0,0,0,0.1);
}

.mode-tag-glass {
  display: inline-flex;
  align-items: center;
  gap: 10rpx;
  padding: 8rpx 24rpx;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(10px);
  color: #fff;
  border-radius: 30rpx;
  font-size: 24rpx;
  font-weight: 500;
  border: 1rpx solid rgba(255,255,255,0.1);

  .dot {
    width: 12rpx;
    height: 12rpx;
    background: #fff;
    border-radius: 50%;
    box-shadow: 0 0 10rpx #fff;
  }
}

.action-circle-btn {
  width: 80rpx;
  height: 80rpx;
  @include flex-center;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  backdrop-filter: blur(10px);
  font-size: 40rpx;
  transition: all 0.2s ease;
  &:active { transform: rotate(45deg) scale(0.9); }
}

// --------------------------------------------
// 统计卡片增强
// --------------------------------------------
.stats-card {
  display: flex;
  background: $she-white;
  margin: -60rpx 40rpx 40rpx;
  border-radius: 40rpx;
  padding: 40rpx 20rpx;
  box-shadow: $she-shadow-lg;
  position: relative;
  z-index: 20;

  .stat-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    position: relative;
    
    &:not(:last-child)::after {
      content: '';
      position: absolute;
      right: 0;
      top: 20%;
      height: 60%;
      width: 2rpx;
      background: $she-border;
    }

    .stat-num {
      font-size: 44rpx;
      font-weight: 800;
      color: $she-title;
      margin-bottom: 4rpx;
      font-family: 'Helvetica Neue', Arial, sans-serif;
    }

    .stat-label {
      font-size: 22rpx;
      color: $she-muted;
      font-weight: 500;
    }
  }
}

// --------------------------------------------
// 成就板块增强
// --------------------------------------------
.section-container {
  background: $she-white;
  margin: 0 40rpx 40rpx;
  border-radius: 40rpx;
  padding: 32rpx;
  box-shadow: $she-shadow-sm;

  .section-header {
    @include flex-between;
    margin-bottom: 30rpx;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12rpx;
    }

    .header-icon { font-size: 36rpx; }

    .section-title {
      font-size: 32rpx;
      font-weight: 700;
      color: $she-title;
    }

    .section-more {
      font-size: 24rpx;
      color: $she-muted;
    }
  }
}

.achievement-list {
  display: flex;
  gap: 30rpx;
  padding-bottom: 10rpx;
}

.achievement-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  min-width: 140rpx;

  .badge-bg {
    width: 110rpx;
    height: 110rpx;
    @include flex-center;
    background: linear-gradient(135deg, #FFF5F7 0%, #FFE4E8 100%);
    border-radius: 36rpx;
    box-shadow: 0 8rpx 20rpx rgba($she-primary, 0.08);
    font-size: 56rpx;
  }

  .badge-name {
    font-size: 22rpx;
    color: $she-text;
    font-weight: 600;
    text-align: center;
  }

  &.locked {
    filter: grayscale(0.8);
    opacity: 0.5;
    .badge-bg { background: #FAF4F0; box-shadow: none; }
  }
}

.achievement-more-card {
  min-width: 110rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  .more-icon { font-size: 40rpx; color: $she-muted; }
  .more-text { font-size: 22rpx; color: $she-muted; }
}

// --------------------------------------------
// 网格菜单
// --------------------------------------------
.grid-menu-container {
  margin: 0 40rpx 40rpx;
}

.grid-menu {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
}

.grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 10rpx;
  background: $she-white;
  border-radius: 32rpx;
  box-shadow: $she-shadow-sm;
  transition: all 0.2s ease;

  &:active { transform: scale(0.95); background: #fafafa; }

  .item-icon-box {
    width: 80rpx;
    height: 80rpx;
    @include flex-center;
    border-radius: 24rpx;
    font-size: 40rpx;
    
    &.blue { background: rgba(33, 150, 243, 0.1); }
    &.purple { background: rgba(156, 39, 176, 0.1); }
    &.green { background: rgba(76, 175, 80, 0.1); }
    &.orange { background: rgba(255, 152, 0, 0.1); }
  }

  .item-label {
    font-size: 24rpx;
    color: $she-text;
    font-weight: 600;
  }
}

// --------------------------------------------
// 列表菜单
// --------------------------------------------
.list-menu {
  background: $she-white;
  margin: 0 40rpx 40rpx;
  border-radius: 40rpx;
  overflow: hidden;
  box-shadow: $she-shadow-sm;

  .menu-item {
    @include flex-between;
    padding: 36rpx 40rpx;
    border-bottom: 1rpx solid #FAF4F0;

    &:active { background: #fafafa; }
    &:last-child { border-bottom: none; }

    .menu-left {
      display: flex;
      align-items: center;
      gap: 24rpx;
    }

    .menu-icon { font-size: 36rpx; }
    .menu-label { font-size: 30rpx; color: $she-text; font-weight: 500; }
    .menu-arrow { color: #DDD; font-family: monospace; font-size: 32rpx; }

    .menu-right {
      display: flex;
      align-items: center;
      gap: 10rpx;
    }

    .unread-dot {
      width: 14rpx;
      height: 14rpx;
      background: $she-danger;
      border-radius: 50%;
      box-shadow: 0 0 10rpx rgba($she-danger, 0.4);
    }
  }
}

// --------------------------------------------
// 底部按钮
// --------------------------------------------
.logout-section {
  padding: 0 40rpx 60rpx;
}

.logout-btn-alt {
  width: 100%;
  height: 100rpx;
  background: #FFF;
  color: #999;
  border-radius: 50rpx;
  font-size: 30rpx;
  font-weight: 600;
  border: 1rpx solid #EEE;
  @include flex-center;
  &:active { background: #FDECEC; color: $she-danger; border-color: #F8D7DA; }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.1); opacity: 0.2; }
  100% { transform: scale(1); opacity: 0.5; }
}

.animate-fade-in { animation: fadeIn 0.8s ease forwards; }
.animate-slide-up { animation: slideUp 0.6s ease forwards; opacity: 0; }
</style>
