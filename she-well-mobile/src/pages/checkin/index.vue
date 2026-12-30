<template>
  <view class="checkin-page" :class="'theme-' + currentMode">
    <!-- 顶部状态栏 -->
    <view class="status-bar"></view>

    <!-- 动态头部 -->
    <view class="page-header animate-fade-in">
      <view class="header-left">
        <text class="header-title">今日打卡</text>
        <text class="header-subtitle">记录美好，健康生活</text>
      </view>
      <view class="header-right">
        <view class="date-badge">
          <text class="date-num">{{ day }}</text>
          <text class="month-text">{{ month }}月</text>
        </view>
      </view>
    </view>

    <!-- 打卡类型导航 - 横向滚动增强 -->
    <view class="nav-container animate-slide-up">
      <scroll-view scroll-x class="type-scroll" show-scrollbar="false">
        <view class="type-tabs">
          <view
            v-for="t in checkinTypes"
            :key="t.key"
            class="type-tab"
            :class="{ active: currentType === t.key }"
            @click="switchType(t.key)"
          >
            <view class="tab-icon-box">
              <SheIcon :name="t.icon" :size="48" :tone="currentType===t.key?'white':'brand'"/>
            </view>
            <text class="tab-label">{{ t.label }}</text>
            <view class="active-dot" v-if="currentType === t.key"></view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 打卡内容区 -->
    <view class="content-wrapper animate-slide-up" style="animation-delay: 0.1s">
      <view class="form-card">
        <!-- 1. 经期打卡 -->
        <view v-if="currentType === 'period'" class="form-section">
          <view class="section-title">
            <text class="title-text">经期动态</text>
            <text class="title-desc">记录身体细微变化</text>
          </view>
          
          <view class="field-label">症状记录</view>
          <view class="tag-grid">
            <view
              v-for="tag in periodTags"
              :key="tag"
              class="tag-pill"
              :class="{ selected: selectedPeriodTags.includes(tag) }"
              @click="togglePeriodTag(tag)"
            >
              <text>{{ tag }}</text>
            </view>
          </view>

          <view class="field-label" style="margin-top: 40rpx">流量强度</view>
          <view class="intensity-row">
            <view
              v-for="item in intensityLevels"
              :key="item.value"
              class="intensity-item"
              :class="{ selected: selectedAmount === item.value }"
              @click="selectedAmount = item.value"
            >
              <view class="intensity-icon">{{ item.icon }}</view>
              <text class="intensity-label">{{ item.label }}</text>
            </view>
          </view>

          <view class="field-label" style="margin-top: 40rpx">私密日记</view>
          <view class="textarea-box">
            <textarea
              class="diary-input"
              v-model="diary"
              placeholder="此刻的心情，或身体的小秘密..."
              maxlength="200"
            />
            <text class="word-count">{{ diary.length }}/200</text>
          </view>
        </view>

        <!-- 2. 体温打卡 -->
        <view v-if="currentType === 'bbt'" class="form-section">
          <view class="section-title">
            <text class="title-text">基础体温</text>
            <text class="title-desc">建议每日晨起固定时间测量</text>
          </view>
          
          <view class="temp-control">
            <view class="temp-val-box">
              <text class="temp-num">{{ currentTemp.toFixed(2) }}</text>
              <text class="temp-unit">°C</text>
            </view>
            <slider
              class="temp-slider-alt"
              min="35.5"
              max="37.5"
              step="0.01"
              :value="currentTemp"
              @change="e => currentTemp = e.detail.value"
              active-color="var(--she-primary)"
              backgroundColor="#F0F0F0"
              block-size="28"
              block-color="#FFF"
            />
            <view class="temp-scale">
              <text>35.5</text>
              <text>36.5</text>
              <text>37.5</text>
            </view>
          </view>

          <view class="temp-tip-card">
            <SheIcon class="tip-icon" name="discover" :size="42"/>
            <text class="tip-text">排卵后体温会有明显的阶梯式上升。坚持记录1-3个月即可发现规律。</text>
          </view>
        </view>

        <!-- 3. 排卵试纸 -->
        <view v-if="currentType === 'strip'" class="form-section">
          <view class="section-title">
            <text class="title-text">排卵试纸</text>
            <text class="title-desc">精准捕捉排卵峰值</text>
          </view>
          
          <view class="strip-options">
            <view
              v-for="r in stripOptions"
              :key="r.value"
              class="strip-pill"
              :class="{ selected: selectedStrip === r.value }"
              @click="selectedStrip = r.value"
            >
              <text class="pill-val">{{ r.value }}</text>
              <text class="pill-desc">{{ r.desc }}</text>
            </view>
          </view>

          <view class="field-label" style="margin-top: 48rpx">拍照存根</view>
          <view class="upload-canvas" @click="uploadStripImg">
            <view v-if="!stripImg" class="upload-placeholder">
              <text class="upload-icon">📸</text>
              <text class="upload-text">点击拍摄试纸照片</text>
              <text class="upload-sub">AI 自动识别色标 (Beta)</text>
            </view>
            <view v-else class="preview-container">
              <image :src="stripImg" mode="aspectFill" class="strip-preview" />
              <view class="re-upload">更换照片</view>
            </view>
          </view>
        </view>

        <!-- 4. 同房记录 -->
        <view v-if="currentType === 'intercourse'" class="form-section">
          <view class="section-title">
            <text class="title-text">同房记录</text>
            <text class="title-desc">记录每一个甜蜜时刻</text>
          </view>
          
          <view class="input-list">
            <view class="input-item">
              <view class="item-left">
                <SheIcon class="item-icon" name="calendar" :size="42"/>
                <text class="item-label">发生日期</text>
              </view>
              <picker mode="date" :value="icDate" @change="e => icDate = e.detail.value">
                <view class="item-value">{{ icDate || '今天' }}</view>
              </picker>
            </view>
            <view class="input-item">
              <view class="item-left">
                <SheIcon class="item-icon" name="clock" :size="42"/>
                <text class="item-label">具体时间</text>
              </view>
              <picker mode="time" :value="icTime" @change="e => icTime = e.detail.value">
                <view class="item-value">{{ icTime || '现在' }}</view>
              </picker>
            </view>
            <view class="input-item no-border">
              <view class="item-left">
                <SheIcon class="item-icon" name="community" :size="42"/>
                <text class="item-label">爱的备注</text>
              </view>
              <input class="item-input" v-model="icNote" placeholder="可选填..." />
            </view>
          </view>
        </view>

        <!-- 5. 生活方式 -->
        <view v-if="currentType === 'lifestyle'" class="form-section">
          <view class="section-title">
            <text class="title-text">身心状态</text>
            <text class="title-desc">全方位关注你的生活品质</text>
          </view>
          
          <view class="field-label">此刻心情</view>
          <view class="mood-selector">
            <view
              v-for="e in emotions"
              :key="e.label"
              class="mood-pill"
              :class="{ selected: selectedEmotion === e.label }"
              @click="selectedEmotion = e.label"
            >
              <text class="mood-emoji">{{ e.icon }}</text>
              <text class="mood-label">{{ e.label }}</text>
            </view>
          </view>

          <view class="field-label" style="margin-top: 48rpx">睡眠质量</view>
          <view class="sleep-selector">
            <view
              v-for="s in sleepOptions"
              :key="s"
              class="sleep-pill"
              :class="{ selected: selectedSleep === s }"
              @click="selectedSleep = s"
            >
              <text>{{ s }}</text>
            </view>
          </view>

          <view class="field-label" style="margin-top: 48rpx">今日运动</view>
          <view class="tag-grid">
            <view
              v-for="t in exerciseTypes"
              :key="t"
              class="tag-pill"
              :class="{ selected: selectedExercises.includes(t) }"
              @click="toggleExercise(t)"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>

        <!-- 提交按钮 -->
        <button class="action-submit-btn" @click="submitCheckin">
          <text>确认提交</text>
          <view class="btn-shine"></view>
        </button>
      </view>
    </view>

    <!-- 成功反馈弹窗 -->
    <view class="success-toast" v-if="showSuccess">
      <view class="toast-content">
        <SheIcon class="toast-icon" name="discover" :size="42"/>
        <text class="toast-text">记录成功</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { checkin, bbt, ovulation, intercourse, user } from '@/api/index.js'

const todayFull = new Date()
const day = todayFull.getDate()
const month = todayFull.getMonth() + 1
const currentType = ref('period')
const currentMode = ref('period')
const showSuccess = ref(false)

const checkinTypes = [
  { key: 'period', label: '经期', icon: 'period' },
  { key: 'lifestyle', label: '生活', icon: 'leaf' },
  { key: 'bbt', label: '体温', icon: 'thermometer' },
  { key: 'strip', label: '试纸', icon: 'strip' },
  { key: 'intercourse', label: '同房', icon: 'heart' },
]

const periodTags = ['痛经', '腹胀', '腰痛', '乳房胀痛', '情绪波动', '疲惫', '头痛', '恶心', '失眠', '水肿']
const intensityLevels = [
  { value: '轻', label: '少量', icon: '💧' },
  { value: '中', label: '正常', icon: '💧💧' },
  { value: '重', label: '较多', icon: '💧💧💧' },
]
const stripOptions = [
  { value: '阴性', desc: '无/单杠' },
  { value: '弱阳性', desc: '浅色双杠' },
  { value: '阳性', desc: '深色双杠' },
  { value: '强阳性', desc: 'T线>C线' },
]
const emotions = [
  { icon: '😊', label: '开心' }, { icon: '😌', label: '平静' },
  { icon: '😔', label: '低落' }, { icon: '😣', label: '烦躁' },
  { icon: '😴', label: '困倦' },
]
const sleepOptions = ['<6h', '6-8h', '8-10h', '>10h']
const exerciseTypes = ['瑜伽', '散步', '跑步', '健身', '冥想', '休息']

const selectedPeriodTags = ref([])
const selectedAmount = ref('中')
const diary = ref('')
const currentTemp = ref(36.50)
const selectedStrip = ref('')
const stripImg = ref('')
const icDate = ref('')
const icTime = ref('')
const icNote = ref('')
const selectedEmotion = ref('平静')
const selectedSleep = ref('6-8h')
const selectedExercises = ref([])

function switchType(type) {
  currentType.value = type
}

function togglePeriodTag(tag) {
  const idx = selectedPeriodTags.value.indexOf(tag)
  if (idx > -1) selectedPeriodTags.value.splice(idx, 1)
  else selectedPeriodTags.value.push(tag)
}

function toggleExercise(e) {
  const idx = selectedExercises.value.indexOf(e)
  if (idx > -1) selectedExercises.value.splice(idx, 1)
  else selectedExercises.value.push(e)
}

function uploadStripImg() {
  uni.chooseImage({
    count: 1,
    success: (res) => { stripImg.value = res.tempFilePaths[0] }
  })
}

async function submitCheckin() {
  const d=new Date(); const todayDate=d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0')
  uni.showLoading({ title: '提交中' })
  try {
    if (currentType.value === 'period') {
      await checkin.create({ checkinDate: todayDate, symptom: selectedPeriodTags.value.join(','), flowLevel: selectedAmount.value, notes: diary.value })
    } else if (currentType.value === 'bbt') {
      await bbt.create({ temperature: currentTemp.value, measureDate: todayDate })
    } else if (currentType.value === 'strip') {
      await ovulation.create({ recordDate: todayDate, result: selectedStrip.value, imageUrl: stripImg.value })
    } else if (currentType.value === 'intercourse') {
      await intercourse.create({ intercourseDate: icDate.value || todayDate, note: icNote.value })
    } else {
      await checkin.create({ checkinDate: todayDate, emotion: selectedEmotion.value, sleepQuality: selectedSleep.value, exerciseType: selectedExercises.value.join(',') })
    }
    uni.hideLoading()
    showSuccess.value = true
    setTimeout(() => { showSuccess.value = false; uni.switchTab({url:'/pages/index/index'}) }, 1500)
  } catch {
    uni.hideLoading()
    uni.showToast({ title: '提交失败', icon: 'none' })
  }
}

onShow(()=>{ const type=uni.getStorageSync('sw_checkin_type'); if(checkinTypes.some(t=>t.key===type)) { currentType.value=type; uni.removeStorageSync('sw_checkin_type') } })

onMounted(async () => {
  const token = uni.getStorageSync('sw_token')
  if (!token) { uni.reLaunch({ url: '/pages/login/login' }); return }
  try {
    const res = await user.getProfile()
    if (res) currentMode.value = res.currentMode || 'period'
  } catch {}
})
</script>

<style lang="scss" scoped>
@import "../../uni.scss";

.checkin-page {
  min-height: 100vh;
  background: $she-bg;
}

.status-bar { height: var(--status-bar-height); }

// --------------------------------------------
// 动态头部
// --------------------------------------------
.page-header {
  padding: 48rpx 40rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;

  .header-title { font-size: 48rpx; font-weight: 800; color: $she-title; display: block; }
  .header-subtitle { font-size: 24rpx; color: $she-muted; margin-top: 4rpx; }

  .date-badge {
    background: $she-white;
    width: 100rpx;
    height: 110rpx;
    border-radius: 24rpx;
    @include flex-center;
    flex-direction: column;
    box-shadow: $she-shadow-sm;
    border: 1rpx solid #EADDD8;
    
    .date-num { font-size: 40rpx; font-weight: 800; color: $she-primary; line-height: 1; }
    .month-text { font-size: 20rpx; color: $she-muted; margin-top: 4rpx; font-weight: 600; }
  }
}

// --------------------------------------------
// 导航增强
// --------------------------------------------
.nav-container {
  margin-bottom: 40rpx;
}

.type-scroll { padding: 0 40rpx; white-space: nowrap; }

.type-tabs { display: flex; gap: 24rpx; padding-bottom: 10rpx; }

.type-tab {
  flex-shrink: 0;
  width: 130rpx;
  height: 160rpx;
  background: $she-white;
  border-radius: 36rpx;
  @include flex-center;
  flex-direction: column;
  gap: 12rpx;
  box-shadow: $she-shadow-sm;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;

  &.active {
    background: $she-gradient-primary;
    transform: translateY(-8rpx) scale(1.05);
    box-shadow: 0 12rpx 24rpx rgba($she-primary, 0.25);
    .tab-label { color: #fff; font-weight: 700; }
    .tab-icon-box { background: rgba(255,255,255,0.25); }
  }

  .tab-icon-box {
    width: 80rpx;
    height: 80rpx;
    background: $she-bg;
    border-radius: 28rpx;
    @include flex-center;
    transition: all 0.3s;
  }

  .tab-icon { font-size: 44rpx; }
  .tab-label { font-size: 24rpx; color: $she-sub; font-weight: 500; }
  
  .active-dot {
    position: absolute; bottom: 12rpx; width: 8rpx; height: 8rpx; background: #fff; border-radius: 50%;
  }
}

// --------------------------------------------
// 内容容器
// --------------------------------------------
.content-wrapper {
  padding: 0 40rpx 60rpx;
}

.form-card {
  background: $she-white;
  border-radius: 48rpx;
  padding: 48rpx 40rpx;
  box-shadow: $she-shadow-lg;
}

.section-title {
  margin-bottom: 48rpx;
  .title-text { font-size: 36rpx; font-weight: 800; color: $she-title; display: block; }
  .title-desc { font-size: 24rpx; color: $she-muted; margin-top: 6rpx; }
}

.field-label {
  font-size: 28rpx;
  font-weight: 700;
  color: $she-text;
  margin-bottom: 24rpx;
  display: flex;
  align-items: center;
  &::before { content: ''; width: 6rpx; height: 24rpx; background: $she-primary; border-radius: 4rpx; margin-right: 12rpx; }
}

// --------------------------------------------
// 经期样式
// --------------------------------------------
.tag-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.tag-pill {
  padding: 14rpx 32rpx;
  background: #F8F9FB;
  border-radius: 40rpx;
  font-size: 26rpx;
  color: $she-sub;
  border: 1rpx solid #EADDD8;
  transition: all 0.2s;
  &:active { transform: scale(0.95); }
  &.selected { background: rgba($she-primary, 0.08); color: $she-primary; border-color: $she-primary; font-weight: 600; }
}

.intensity-row { display: flex; gap: 24rpx; }
.intensity-item {
  flex: 1;
  height: 140rpx;
  background: #F8F9FB;
  border-radius: 32rpx;
  @include flex-center;
  flex-direction: column;
  gap: 8rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
  
  .intensity-icon { font-size: 32rpx; }
  .intensity-label { font-size: 22rpx; color: $she-muted; font-weight: 500; }

  &.selected {
    background: $she-white;
    border-color: $she-primary;
    box-shadow: 0 8rpx 20rpx rgba($she-primary, 0.1);
    .intensity-label { color: $she-primary; font-weight: 700; }
  }
}

.textarea-box {
  position: relative;
  .diary-input {
    width: 100%; height: 220rpx; background: #F8F9FB; border-radius: 32rpx; padding: 24rpx; font-size: 28rpx; box-sizing: border-box;
    &:focus { background: #FFF; border: 1rpx solid $she-primary; }
  }
  .word-count { position: absolute; bottom: 20rpx; right: 24rpx; font-size: 20rpx; color: #CCC; }
}

// --------------------------------------------
// 体温样式
// --------------------------------------------
.temp-control {
  padding: 20rpx 0;
  .temp-val-box {
    text-align: center; margin-bottom: 40rpx;
    .temp-num { font-size: 100rpx; font-weight: 800; color: $she-primary; }
    .temp-unit { font-size: 32rpx; color: $she-muted; margin-left: 8rpx; font-weight: 600; }
  }
  .temp-scale { @include flex-between; padding: 0 10rpx; margin-top: 16rpx; text { font-size: 20rpx; color: #CCC; font-weight: 500; } }
}

.temp-tip-card {
  margin-top: 48rpx; padding: 32rpx; background: #FFF9FA; border-radius: 32rpx; display: flex; gap: 20rpx;
  .tip-icon { font-size: 36rpx; }
  .tip-text { font-size: 24rpx; color: #A06D76; line-height: 1.6; }
}

// --------------------------------------------
// 试纸样式
// --------------------------------------------
.strip-options { display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; }
.strip-pill {
  padding: 30rpx 20rpx; background: #F8F9FB; border-radius: 32rpx; @include flex-center; flex-direction: column; gap: 4rpx; border: 2rpx solid transparent; transition: all 0.2s;
  .pill-val { font-size: 30rpx; font-weight: 700; color: $she-text; }
  .pill-desc { font-size: 20rpx; color: $she-muted; }
  &.selected { background: $she-white; border-color: $she-trying; box-shadow: 0 8rpx 20rpx rgba($she-trying, 0.1); .pill-val { color: $she-trying; } }
}

.upload-canvas {
  height: 340rpx; background: #F8F9FB; border: 2rpx dashed #DDD; border-radius: 32rpx; @include flex-center; position: relative; overflow: hidden;
  .upload-placeholder {
    @include flex-center; flex-direction: column; gap: 12rpx;
    .upload-icon { font-size: 60rpx; }
    .upload-text { font-size: 28rpx; color: $she-sub; font-weight: 600; }
    .upload-sub { font-size: 20rpx; color: #BBB; }
  }
  .strip-preview { width: 100%; height: 100%; }
  .re-upload { position: absolute; bottom: 20rpx; background: rgba(0,0,0,0.5); color: #fff; padding: 10rpx 30rpx; border-radius: 40rpx; font-size: 22rpx; }
}

// --------------------------------------------
// 生活方式样式
// --------------------------------------------
.mood-selector { display: flex; gap: 16rpx; overflow-x: auto; padding-bottom: 10rpx; }
.mood-pill {
  flex-shrink: 0; width: 110rpx; height: 130rpx; background: #F8F9FB; border-radius: 28rpx; @include flex-center; flex-direction: column; gap: 6rpx; border: 2rpx solid transparent;
  .mood-emoji { font-size: 48rpx; }
  .mood-label { font-size: 20rpx; color: $she-muted; font-weight: 600; }
  &.selected { background: $she-white; border-color: $she-primary; box-shadow: 0 8rpx 16rpx rgba($she-primary, 0.1); .mood-label { color: $she-primary; } }
}

.sleep-selector { display: flex; gap: 16rpx; }
.sleep-pill {
  flex: 1; height: 80rpx; background: #F8F9FB; border-radius: 24rpx; @include flex-center; font-size: 26rpx; color: $she-sub; font-weight: 600; border: 2rpx solid transparent;
  &.selected { background: $she-gradient-pregnant; color: #fff; border-color: transparent; }
}

// --------------------------------------------
// 通用输入项
// --------------------------------------------
.input-list { background: #F8F9FB; border-radius: 32rpx; padding: 10rpx 32rpx; }
.input-item {
  @include flex-between; padding: 32rpx 0; border-bottom: 1rpx solid #EEE;
  &.no-border { border-bottom: none; }
  .item-left { display: flex; align-items: center; gap: 16rpx; .item-icon { font-size: 32rpx; } .item-label { font-size: 28rpx; color: $she-sub; font-weight: 600; } }
  .item-value { font-size: 28rpx; color: $she-text; font-weight: 700; }
  .item-input { text-align: right; font-size: 28rpx; font-weight: 700; }
}

// --------------------------------------------
// 提交按钮
// --------------------------------------------
.action-submit-btn {
  width: 100%; height: 110rpx; background: $she-gradient-primary; color: #fff; border-radius: 55rpx; font-size: 34rpx; font-weight: 700; border: none; margin-top: 60rpx; box-shadow: 0 16rpx 40rpx rgba($she-primary, 0.3); @include flex-center; position: relative; overflow: hidden;
  &:active { transform: scale(0.97); opacity: 0.9; }
  .btn-shine { position: absolute; top: -50%; left: -50%; width: 200%; height: 200%; background: linear-gradient(45deg, transparent, rgba(255,255,255,0.1), transparent); transform: rotate(45deg); animation: shine 4s infinite; }
}

@keyframes shine { 0% { left: -100%; } 100% { left: 100%; } }

.success-toast {
  position: fixed; inset: 0; background: rgba(255,255,255,0.8); z-index: 999; @include flex-center; animation: fadeIn 0.3s ease;
  .toast-content { background: #fff; padding: 60rpx 100rpx; border-radius: 48rpx; box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.1); display: flex; flex-direction: column; align-items: center; gap: 20rpx; .toast-icon { font-size: 80rpx; } .toast-text { font-size: 36rpx; font-weight: 800; color: $she-title; } }
}

.animate-fade-in { animation: fadeIn 0.8s ease forwards; }
.animate-slide-up { animation: slideUp 0.6s ease forwards; opacity: 0; }
</style>
