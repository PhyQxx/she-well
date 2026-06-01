<template>
  <view class="index-page" :class="'theme-' + currentMode">
    <!-- 顶部状态栏占位 -->
    <view class="status-bar"></view>

    <!-- 顶部欢迎区 -->
    <view class="header-welcome animate-fade-in">
      <view class="welcome-text">
        <text class="greeting">Hi, {{ nickname || '小仙女' }} ✨</text>
        <text class="sub-greeting">愿你每天都如花般灿烂</text>
      </view>
      <view class="header-action" @click="goToAI">
        <text class="ai-btn-icon">🤖</text>
      </view>
    </view>

    <!-- 横幅轮播 -->
    <view class="header-section">
      <swiper class="banner" indicator-dots autoplay circular interval="4000" indicator-active-color="#E91E63">
        <swiper-item v-for="b in banners" :key="b.id">
          <image :src="b.imageUrl || '/static/banner1.png'" mode="aspectFill" class="banner-img" />
          <view class="banner-mask"></view>
        </swiper-item>
        <swiper-item v-if="banners.length === 0">
          <view class="banner-placeholder">
            <text class="placeholder-text">探索您的健康之旅 🌸</text>
          </view>
        </swiper-item>
      </swiper>
    </view>

    <!-- 模式切换 -->
    <view class="mode-container">
      <scroll-view scroll-x class="mode-scroll" show-scrollbar="false">
        <view class="mode-tabs">
          <view
            v-for="m in modes"
            :key="m.key"
            class="mode-tab"
            :class="{ active: currentMode === m.key }"
            @click="switchMode(m.key)"
          >
            <text class="mode-icon">{{ getModeIcon(m.key) }}</text>
            <text class="mode-label">{{ m.label }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 模式核心卡片内容 -->
    <view class="mode-content-wrapper">
      <!-- 经期模式 -->
      <view v-if="currentMode === 'period'" class="mode-content animate-slide-up">
        <view class="main-card period-card shadow-lg">
          <view class="card-glow"></view>
          <view class="card-content">
            <view class="card-info">
              <text class="info-label">{{ isPeriod ? '经期进行中' : '距下次经期' }}</text>
              <view class="info-value">
                <text class="num">{{ isPeriod ? periodDay : daysUntilNext }}</text>
                <text class="unit">天</text>
              </view>
              <text class="info-sub" v-if="nextPeriodDate">预计 {{ nextPeriodDate }} 来经</text>
            </view>
            <view class="card-action" @click="recordPeriodStart">
              <text class="action-text">快速记录</text>
              <text class="action-icon">✏️</text>
            </view>
          </view>
        </view>

        <view class="action-grid">
          <view class="action-card" @click="toCheckin">
            <view class="action-icon-bg pink"><text class="action-icon">📋</text></view>
            <view class="action-info">
              <text class="action-label">每日打卡</text>
              <text class="action-desc">记录健康点滴</text>
            </view>
          </view>
          <view class="action-card" @click="goToAI">
            <view class="action-icon-bg blue"><text class="action-icon">🤖</text></view>
            <view class="action-info">
              <text class="action-label">AI 助手</text>
              <text class="action-desc">你的专业专家</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 备孕模式 -->
      <view v-if="currentMode === 'trying'" class="mode-content animate-slide-up">
        <view class="main-card trying-card shadow-lg">
          <view class="card-glow"></view>
          <view class="card-content">
            <view class="card-info">
              <text class="info-label">排卵日预测</text>
              <view class="info-value">
                <text class="date-text">{{ ovulationDate || '待测' }}</text>
              </view>
              <text class="info-sub highlight" v-if="daysToOvulation > 0">
                距排卵日还有 {{ daysToOvulation }} 天
              </text>
              <text class="info-sub highlight danger" v-else-if="ovulationDate">
                今天是排卵日，加油哦！🚀
              </text>
            </view>
            <view class="card-action" @click="recordBbt">
              <text class="action-text">记录体温</text>
              <text class="action-icon">🌡️</text>
            </view>
          </view>
        </view>

        <view class="quick-tools shadow-sm">
          <view class="tool-item" @click="recordStrip">
            <view class="tool-icon purple">🧪</view>
            <text>排卵试纸</text>
          </view>
          <view class="tool-item" @click="recordIntercourse">
            <view class="tool-icon orange">💕</view>
            <text>同房记录</text>
          </view>
          <view class="tool-item" @click="toCheckin">
            <view class="tool-icon pink">📝</view>
            <text>更多记录</text>
          </view>
        </view>
      </view>

      <!-- 怀孕模式 -->
      <view v-if="currentMode === 'pregnancy'" class="mode-content animate-slide-up">
        <view class="main-card pregnant-card shadow-lg">
          <view class="card-content">
            <view class="card-info">
              <text class="info-label">怀孕进度</text>
              <view class="info-value">
                <text class="num">{{ pregWeek }}</text>
                <text class="unit">周</text>
                <text class="num" v-if="pregDay > 0">{{ pregDay }}</text>
                <text class="unit" v-if="pregDay > 0">天</text>
              </view>
              <text class="info-sub" v-if="edd">预产期：{{ edd }}</text>
            </view>
            <view class="card-action" @click="toCheckup">
              <text class="action-text">产检报告</text>
              <text class="action-icon">📊</text>
            </view>
          </view>
        </view>

        <view class="checkup-card she-card shadow-sm">
          <view class="checkup-header flex-between">
            <text class="checkup-title">📅 下次产检</text>
            <text class="checkup-btn" @click="toCheckup">查看全部 ></text>
          </view>
          <view class="checkup-info" v-if="nextCheckup">
            <text class="checkup-date">{{ nextCheckup.date }}</text>
            <text class="checkup-item">{{ nextCheckup.item }}</text>
          </view>
          <view class="checkup-info empty" v-else>
            <text>暂无产检安排，记得定期检查哦</text>
          </view>
        </view>
      </view>

      <!-- 妈妈模式 -->
      <view v-if="currentMode === 'nursing'" class="mode-content animate-slide-up">
        <view class="baby-scroll" v-if="babies.length">
          <scroll-view scroll-x show-scrollbar="false" class="baby-scroll-view">
            <view class="baby-list">
              <view class="baby-card shadow-md" v-for="baby in babies" :key="baby.id">
                <view class="baby-avatar">👶</view>
                <view class="baby-info">
                  <text class="baby-name">{{ baby.name }}</text>
                  <text class="baby-age">{{ babyAge(baby.birthDate) }}</text>
                </view>
              </view>
              <view class="add-baby-card shadow-md" @click="toAddBaby">
                <text class="add-icon">+</text>
                <text class="add-text">添加宝宝</text>
              </view>
            </view>
          </scroll-view>
        </view>
        
        <view class="recovery-card she-card shadow-sm">
          <view class="recovery-header">
            <text class="recovery-title">🌸 产后恢复建议</text>
          </view>
          <view class="recovery-list">
            <view class="recovery-item" @click="handleRecovery('kegel')">
              <text class="recovery-icon">🧘</text>
              <view class="recovery-info">
                <text class="recovery-label">凯格尔运动</text>
                <text class="recovery-sub">帮助盆底肌恢复</text>
              </view>
              <text class="recovery-status">去完成</text>
            </view>
            <view class="recovery-item" @click="handleRecovery('diet')">
              <text class="recovery-icon">🍲</text>
              <view class="recovery-info">
                <text class="recovery-label">产后膳食</text>
                <text class="recovery-sub">科学饮食指南</text>
              </view>
              <text class="recovery-status">查看</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部建议卡片 -->
    <view class="tips-section animate-slide-up" style="animation-delay: 0.2s">
      <view class="tips-card she-card">
        <view class="tips-header flex-between">
          <text class="tips-title">💡 今日小贴士</text>
          <text class="tips-more" @click="router.push('/pages/qa/list')">更多</text>
        </view>
        <view class="tips-content">{{ todayTip }}</view>
      </view>
    </view>

    <view class="tabbar-placeholder" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { period, user, discovery, pregnancy, baby } from '@/api/index.js'

const nickname = ref('')
const currentMode = ref('period')
const banners = ref([])
const periodDay = ref(0)
const isPeriod = ref(false)
const daysUntilNext = ref(0)
const nextPeriodDate = ref('')
const ovulationDate = ref('')
const daysToOvulation = ref(0)
const pregWeek = ref(0)
const pregDay = ref(0)
const edd = ref('')
const nextCheckup = ref(null)
const babies = ref([])
const todayTip = ref('保持规律的睡眠和饮食，是对身体最好的照顾。')

const modes = [
  { key: 'period', label: '经期' },
  { key: 'trying', label: '备孕' },
  { key: 'pregnancy', label: '怀孕' },
  { key: 'nursing', label: '妈妈' },
]

function getModeIcon(key) {
  const map = { period: '📅', trying: '🤰', pregnancy: '🤱', nursing: '🍼' }
  return map[key] || '✨'
}

async function switchMode(mode) {
  currentMode.value = mode
  try { await user.switchMode(mode) } catch {}
  loadData()
}

async function loadData() {
  try {
    const userRes = await user.getInfo()
    if (userRes.data) {
      nickname.value = userRes.data.nickname
      currentMode.value = userRes.data.currentMode || 'period'
    }
  } catch {}

  try {
    const bannerRes = await discovery.banners()
    if (bannerRes.data) banners.value = bannerRes.data
  } catch {}

  // 经期预测
  try {
    const predRes = await period.prediction()
    if (predRes.data) {
      const pred = predRes.data
      if (pred.predictedStartDate) {
        const start = new Date(pred.predictedStartDate)
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        start.setHours(0, 0, 0, 0)
        const diffDays = Math.floor((today - start) / 86400000)
        if (diffDays >= 0 && diffDays < (pred.periodLength || 5)) {
          isPeriod.value = true
          periodDay.value = diffDays + 1
        } else {
          isPeriod.value = false
        }
      }
      if (pred.predictedNextDate) {
        nextPeriodDate.value = pred.predictedNextDate
        const next = new Date(pred.predictedNextDate)
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        next.setHours(0, 0, 0, 0)
        const diff = Math.ceil((next - today) / 86400000)
        daysUntilNext.value = diff > 0 ? diff : 0
      }
      if (pred.ovulationDate) {
        ovulationDate.value = pred.ovulationDate
        const ovu = new Date(pred.ovulationDate)
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        ovu.setHours(0, 0, 0, 0)
        daysToOvulation.value = Math.ceil((ovu - today) / 86400000)
      }
    }
  } catch {}

  if (currentMode.value === 'pregnancy') {
    try {
      const pregRes = await pregnancy.getRecord()
      if (pregRes.data) {
        const preg = pregRes.data
        if (preg.dueDate) edd.value = preg.dueDate
        if (preg.lmpDate) {
          const lmp = new Date(preg.lmpDate)
          const now = new Date()
          const days = Math.floor((now - lmp) / 86400000)
          pregWeek.value = Math.floor(days / 7)
          pregDay.value = days % 7
        }
      }
    } catch {}
  }

  if (currentMode.value === 'nursing') {
    try {
      const babyRes = await baby.list()
      if (babyRes.data) babies.value = babyRes.data
    } catch {}
  }
}

function recordPeriodStart() {
  uni.showActionSheet({
    itemList: ['今天开始', '昨天开始', '前天开始', '选择其他日期'],
    success: async (res) => {
      let date = new Date()
      if (res.tapIndex === 1) date.setDate(date.getDate() - 1)
      if (res.tapIndex === 2) date.setDate(date.getDate() - 2)
      if (res.tapIndex === 3) {
        uni.navigateTo({ url: '/pages/period/index' })
        return
      }
      try {
        await period.create({ startDate: date.toISOString().slice(0, 10) })
        uni.showToast({ title: '记录成功', icon: 'success' })
        loadData()
      } catch { uni.showToast({ title: '记录失败', icon: 'none' }) }
    }
  })
}

function toCheckin() { uni.switchTab({ url: '/pages/checkin/index' }) }
function recordBbt() { uni.navigateTo({ url: '/pages/checkin/index?type=bbt' }) }
function recordStrip() { uni.navigateTo({ url: '/pages/checkin/index?type=strip' }) }
function recordIntercourse() { uni.navigateTo({ url: '/pages/checkin/index?type=intercourse' }) }
function goToAI() { uni.navigateTo({ url: '/pages/ai/chat' }) }
function toCheckup() { uni.navigateTo({ url: '/pages/report/index' }) }
function toAddBaby() { uni.navigateTo({ url: '/pages/baby/index' }) }
function handleRecovery(type) { uni.showToast({ title: '敬请期待', icon: 'none' }) }

function babyAge(birthDate) {
  if (!birthDate) return ''
  const birth = new Date(birthDate)
  const now = new Date()
  const months = (now.getFullYear() - birth.getFullYear()) * 12 + (now.getMonth() - birth.getMonth())
  if (months < 1) return '不足1个月'
  if (months < 12) return months + '个月'
  return Math.floor(months / 12) + '岁' + (months % 12 > 0 ? (months % 12) + '个月' : '')
}

onMounted(() => {
  const token = uni.getStorageSync('sw_token')
  if (!token) { uni.reLaunch({ url: '/pages/login/login' }) }
  else { loadData() }
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.index-page {
  min-height: 100vh;
  background-color: $she-bg;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.status-bar { height: var(--status-bar-height); }

/* --------------------------------------------
// 顶部欢迎区
// -------------------------------------------- */
.header-welcome {
  padding: 32rpx 32rpx 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .welcome-text {
    display: flex;
    flex-direction: column;
    .greeting { font-size: 36rpx; font-weight: 700; color: $she-title; margin-bottom: 4rpx; }
    .sub-greeting { font-size: 24rpx; color: $she-muted; }
  }
  
  .header-action {
    width: 80rpx;
    height: 80rpx;
    background: $she-white;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40rpx;
    box-shadow: $she-shadow-sm;
  }
}

/* --------------------------------------------
// 横幅部
// -------------------------------------------- */
.header-section {
  padding: 24rpx 32rpx;
}

.banner {
  height: 260rpx;
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: $she-shadow-md;
  
  .banner-img { width: 100%; height: 100%; }
  .banner-placeholder {
    width: 100%; height: 100%;
    background: $she-gradient-primary;
    display: flex;
    align-items: center;
    justify-content: center;
    .placeholder-text { color: #fff; font-weight: 600; font-size: 32rpx; }
  }
  .banner-mask {
    position: absolute; bottom: 0; left: 0; right: 0; height: 100rpx;
    background: linear-gradient(to top, rgba(0,0,0,0.2), transparent);
    pointer-events: none;
  }
}

/* --------------------------------------------
// 模式切换
// -------------------------------------------- */
.mode-container { margin-bottom: 32rpx; }
.mode-scroll { white-space: nowrap; padding: 0 32rpx; }
.mode-tabs { display: flex; gap: 20rpx; padding: 12rpx 0; }
.mode-tab {
  display: inline-flex; align-items: center; gap: 8rpx; padding: 16rpx 32rpx;
  background: $she-white; border-radius: 40rpx; transition: all 0.3s cubic-bezier(0.18, 0.89, 0.32, 1.28);
  box-shadow: $she-shadow-sm;

  .mode-icon { font-size: 28rpx; }
  .mode-label { font-size: 26rpx; color: $she-sub; font-weight: 500; }

  &.active {
    background: $she-gradient-primary; transform: scale(1.08);
    box-shadow: 0 8rpx 24rpx rgba($she-primary, 0.25);
    .mode-label { color: #fff; font-weight: 600; }
  }
}

.mode-content-wrapper { padding: 0 32rpx; min-height: 400rpx; }

/* --------------------------------------------
// 主卡片
// -------------------------------------------- */
.main-card {
  border-radius: 48rpx; padding: 48rpx 40rpx; color: #fff; position: relative; overflow: hidden; margin-bottom: 32rpx;
  &.period-card { background: $she-gradient-period; }
  &.trying-card { background: $she-gradient-trying; }
  &.pregnant-card { background: $she-gradient-pregnant; }
  &.nursing-card { background: $she-gradient-nursing; }
}

.card-glow {
  position: absolute; top: -100rpx; right: -100rpx; width: 300rpx; height: 300rpx;
  background: radial-gradient(circle, rgba(255,255,255,0.4) 0%, transparent 70%); border-radius: 50%;
}

.card-content { position: relative; z-index: 1; display: flex; justify-content: space-between; align-items: center; }
.info-label { font-size: 26rpx; opacity: 0.9; margin-bottom: 12rpx; display: block; }
.info-value {
  display: flex; align-items: baseline; margin-bottom: 8rpx;
  .num { font-size: 96rpx; font-weight: 700; line-height: 1; margin-right: 8rpx; }
  .unit { font-size: 32rpx; font-weight: 500; }
  .date-text { font-size: 56rpx; font-weight: 700; }
}
.info-sub {
  font-size: 24rpx; opacity: 0.85;
  &.highlight { background: rgba(255,255,255,0.25); padding: 4rpx 16rpx; border-radius: 20rpx; display: inline-block; margin-top: 8rpx; font-weight: 500; }
  &.danger { color: #fff; background: rgba($she-danger, 0.4); }
}

.card-action {
  background: rgba(255,255,255,0.25); padding: 12rpx 24rpx; border-radius: 32rpx;
  backdrop-filter: blur(10px); display: flex; flex-direction: column; align-items: center; gap: 4rpx;
  .action-text { font-size: 20rpx; font-weight: 600; }
  .action-icon { font-size: 32rpx; }
  &:active { transform: scale(0.92); }
}

/* --------------------------------------------
// 操作区
// -------------------------------------------- */
.action-grid { display: flex; gap: 24rpx; margin-bottom: 32rpx; }
.action-card {
  flex: 1; background: $she-white; border-radius: 32rpx; padding: 24rpx;
  box-shadow: $she-shadow-sm; display: flex; align-items: center; gap: 20rpx; transition: all 0.2s ease;
  &:active { transform: translateY(4rpx); box-shadow: none; }
  .action-icon-bg {
    width: 72rpx; height: 72rpx; border-radius: 20rpx; @include flex-center;
    &.pink { background: rgba($she-period, 0.1); .action-icon { color: $she-period; } }
    &.blue { background: rgba($she-info, 0.1); .action-icon { color: $she-info; } }
    .action-icon { font-size: 36rpx; }
  }
  .action-info { flex: 1; min-width: 0; }
  .action-label { font-size: 26rpx; font-weight: 700; color: $she-title; display: block; }
  .action-desc { font-size: 20rpx; color: $she-muted; display: block; }
}

.quick-tools {
  display: flex; justify-content: space-around; background: $she-white; padding: 32rpx;
  border-radius: 32rpx; box-shadow: $she-shadow-sm; margin-bottom: 32rpx;
  .tool-item {
    display: flex; flex-direction: column; align-items: center; gap: 12rpx;
    .tool-icon {
      width: 90rpx; height: 90rpx; border-radius: 50%; background: $she-bg; @include flex-center; font-size: 40rpx;
      &.purple { color: $she-trying; } &.orange { color: $she-nursing; } &.pink { color: $she-period; }
    }
    text { font-size: 22rpx; color: $she-sub; font-weight: 500; }
    &:active .tool-icon { transform: scale(0.9); background: $she-primary-bg; }
  }
}

/* --------------------------------------------
// 其他卡片
// -------------------------------------------- */
.tips-section { padding: 0 32rpx 32rpx; }
.tips-card {
  .tips-header { margin-bottom: 16rpx; }
  .tips-title { font-size: 28rpx; font-weight: 700; color: $she-title; }
  .tips-more { font-size: 22rpx; color: $she-muted; }
  .tips-content { font-size: 24rpx; color: $she-sub; line-height: 1.6; }
}

.checkup-card {
  .checkup-header { margin-bottom: 20rpx; }
  .checkup-title { font-size: 28rpx; font-weight: 700; color: $she-title; }
  .checkup-btn { font-size: 22rpx; color: $she-primary; font-weight: 500; }
  .checkup-info {
    background: $she-bg; padding: 24rpx; border-radius: 20rpx; display: flex; justify-content: space-between; align-items: center;
    .checkup-date { font-size: 26rpx; font-weight: 700; color: $she-text; }
    .checkup-item { font-size: 24rpx; color: $she-sub; }
    &.empty { justify-content: center; color: $she-muted; font-size: 24rpx; }
  }
}

.baby-list { display: flex; gap: 24rpx; padding: 8rpx 0 32rpx; }
.baby-card {
  width: 260rpx; background: $she-white; padding: 24rpx; border-radius: 32rpx; display: flex; align-items: center; gap: 16rpx;
  .baby-avatar { width: 72rpx; height: 72rpx; background: $she-primary-bg; border-radius: 50%; @include flex-center; font-size: 36rpx; }
  .baby-info { display: flex; flex-direction: column; .baby-name { font-size: 26rpx; font-weight: 700; color: $she-title; } .baby-age { font-size: 20rpx; color: $she-muted; } }
}
.add-baby-card {
  width: 180rpx; background: $she-bg; border: 2rpx dashed $she-border; border-radius: 32rpx; @include flex-center; flex-direction: column; gap: 4rpx;
  .add-icon { font-size: 32rpx; color: $she-muted; } .add-text { font-size: 20rpx; color: $she-muted; }
}

.recovery-card {
  .recovery-header { margin-bottom: 24rpx; }
  .recovery-title { font-size: 28rpx; font-weight: 700; color: $she-title; }
  .recovery-list { display: flex; flex-direction: column; gap: 16rpx; }
  .recovery-item {
    display: flex; align-items: center; padding: 24rpx; background: $she-bg; border-radius: 24rpx;
    .recovery-icon { font-size: 40rpx; margin-right: 20rpx; }
    .recovery-info { flex: 1; .recovery-label { font-size: 26rpx; font-weight: 700; color: $she-text; display: block; } .recovery-sub { font-size: 20rpx; color: $she-muted; } }
    .recovery-status { font-size: 22rpx; color: $she-primary; font-weight: 700; }
    &:active { background: $she-primary-bg; }
  }
}
</style>
