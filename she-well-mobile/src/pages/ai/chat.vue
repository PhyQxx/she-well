<template>
  <view class="ai-chat-page">
    <!-- 顶部状态栏 -->
    <view class="status-bar"></view>

    <!-- 沉浸式头部 -->
    <view class="immersive-header animate-fade-in">
      <view class="header-main">
        <view class="header-left" @click="goBack">
          <text class="back-icon">✕</text>
        </view>
        <view class="header-center">
          <view class="ai-avatar"><SheIcon name="ai" :size="65"/></view>
          <view class="ai-status-info">
            <text class="ai-name">SheWell AI 助手</text>
            <view class="status-indicator">
              <view class="status-dot"></view>
              <text class="status-text">实时解答中</text>
            </view>
          </view>
        </view>
        <view class="header-right" @click="resetChat">
          <text class="clear-icon">清空</text>
        </view>
      </view>
    </view>

    <!-- 消息滚动区 -->
    <scroll-view
      class="message-scroll-view"
      scroll-y
      :scroll-top="scrollTop"
      scroll-with-animation
      :enhanced="true"
      :show-scrollbar="false"
    >
      <view class="message-container">
        <!-- 欢迎模块 -->
        <view v-if="messages.length === 0" class="welcome-box animate-slide-up">
          <view class="welcome-header">
            <view class="welcome-logo"><SheIcon name="brand" :size="65"/></view>
            <text class="welcome-title">你好，我是你的健康伙伴</text>
            <text class="welcome-desc">分享你的困惑，我会用专业知识为你解答</text>
          </view>
          
          <view class="quick-suggest">
            <view class="suggest-title">您可以这样问我：</view>
            <view class="suggest-list">
              <view 
                v-for="q in quickQuestions" 
                :key="q" 
                class="suggest-item shadow-sm"
                @click="sendQuick(q)"
              >
                <SheIcon class="suggest-icon" name="community" :size="42"/>
                <text class="suggest-text">{{ q }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 历史消息 -->
        <view 
          v-for="(msg, idx) in messages" 
          :key="idx" 
          class="message-row"
          :class="msg.role"
        >
          <view class="msg-avatar-box" v-if="msg.role === 'assistant'">
            <SheIcon name="ai" :size="42"/>
          </view>
          <view class="msg-body">
            <view class="msg-bubble shadow-sm">
              <text class="msg-text">{{ msg.content }}</text>
            </view>
            <text class="msg-time">{{ msg.time }}</text>
          </view>
          <view class="msg-avatar-box user-avatar" v-if="msg.role === 'user'">
            <text>👩</text>
          </view>
        </view>

        <!-- 正在思考 -->
        <view class="message-row assistant" v-if="isTyping">
          <view class="msg-avatar-box">
            <SheIcon name="ai" :size="42"/>
          </view>
          <view class="msg-body">
            <view class="msg-bubble typing-bubble">
              <view class="dot-loading">
                <view class="dot"></view>
                <view class="dot"></view>
                <view class="dot"></view>
              </view>
            </view>
          </view>
        </view>
        
        <view id="msg-bottom" style="height: 40rpx;"></view>
      </view>
    </scroll-view>

    <!-- 底部输入工作区 -->
    <view class="chat-footer animate-slide-up" :class="{ 'focused': inputFocused }">
      <!-- 快捷工具条 -->
      <view class="tool-bar" v-if="!inputFocused">
        <view class="tool-item" @click="handleTool('advice')">
          <SheIcon class="tool-icon" name="discover" :size="42"/>
          <text class="tool-label">健康建议</text>
        </view>
        <view class="tool-item" @click="handleTool('cycle')">
          <SheIcon class="tool-icon" name="chart" :size="42"/>
          <text class="tool-label">周期分析</text>
        </view>
        <view class="tool-item" @click="handleTool('strip')">
          <SheIcon class="tool-icon" name="strip" :size="42"/>
          <text class="tool-label">试纸识别</text>
        </view>
      </view>

      <view class="input-main">
        <view class="input-box">
          <textarea
            class="textarea-input"
            v-model="input"
            placeholder="输入健康问题..."
            auto-height
            fixed
            :cursor-spacing="20"
            maxlength="1000"
            @focus="inputFocused = true"
            @blur="inputFocused = false"
          />
        </view>
        <view 
          class="send-circle-btn" 
          :class="{ 'can-send': input.trim() && !isTyping }"
          @click="send"
        >
          <text class="send-icon">▲</text>
        </view>
      </view>
      
      <view class="footer-disclaimer" v-if="!inputFocused">
        <text>AI 生成内容可能存在偏差，医疗决策请咨询医生</text>
      </view>
    </view>

    <!-- 全屏遮罩/Loading (可选) -->
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ai } from '@/api/index.js'
import dayjs from 'dayjs'

const input = ref('')
const messages = ref([])
const isTyping = ref(false)
const scrollTop = ref(0)
const inputFocused = ref(false)

const quickQuestions = [
  '月经量突然变少是怎么回事？',
  '排卵期的身体信号有哪些？',
  '备孕期男方需要注意什么？',
  '怀孕早期感冒了能吃药吗？'
]

function goBack() { uni.navigateBack() }

function resetChat() {
  uni.showModal({
    title: '提示',
    content: '确定要清空当前对话吗？',
    success: (res) => { if (res.confirm) messages.value = [] }
  })
}

function scrollToBottom() {
  setTimeout(() => {
    scrollTop.value = scrollTop.value > 0 ? scrollTop.value + 1000 : 1000
  }, 100)
}

async function send() {
  const text = input.value.trim()
  if (!text || isTyping.value) return

  input.value = ''
  const time = dayjs().format('HH:mm')
  messages.value.push({ role: 'user', content: text, time })
  scrollToBottom()

  isTyping.value = true
  try {
    const res = await ai.consult(text, '')
    messages.value.push({
      role: 'assistant',
      content: res.answer || res.data?.answer || '思考中...',
      time: dayjs().format('HH:mm')
    })
  } catch {
    messages.value.push({ role: 'assistant', content: '服务暂时不可用，请稍后重试。', time: dayjs().format('HH:mm') })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

function sendQuick(q) {
  input.value = q
  send()
}

async function handleTool(type) {
  isTyping.value = true
  try {
    let res
    if (type === 'advice') {
      messages.value.push({ role: 'user', content: '获取今日建议', time: dayjs().format('HH:mm') })
      res = await ai.advice()
      messages.value.push({ role: 'assistant', content: res.advice || res.data?.advice, time: dayjs().format('HH:mm') })
    } else if (type === 'cycle') {
      messages.value.push({ role: 'user', content: '周期深度分析', time: dayjs().format('HH:mm') })
      res = await ai.analyzePeriod({ months: 3 })
      messages.value.push({ role: 'assistant', content: res.analysis || res.data?.analysis, time: dayjs().format('HH:mm') })
    } else {
      uni.showToast({ title: '请在输入框发送试纸照片', icon: 'none' })
      isTyping.value = false
    }
  } catch {
    uni.showToast({ title: '获取失败', icon: 'none' })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

onMounted(() => {
  // 可以加载历史记录等
})
</script>

<style lang="scss" scoped>
@import "../../uni.scss";

.ai-chat-page {
  height: 100vh;
  background: #F8F9FB;
  display: flex;
  flex-direction: column;
}

.status-bar { height: var(--status-bar-height); background: #FFF; }

// 头部
.immersive-header {
  background: #FFF;
  padding: 20rpx 32rpx;
  border-bottom: 1rpx solid #EADDD8;
  z-index: 100;
}

.header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-icon { font-size: 40rpx; color: $she-sub; padding: 10rpx; }

.header-center {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.ai-avatar {
  width: 72rpx; height: 72rpx; background: $she-primary-bg; border-radius: 24rpx; @include flex-center; font-size: 40rpx;
}

.ai-status-info {
  display: flex;
  flex-direction: column;
}

.ai-name { font-size: 30rpx; font-weight: 700; color: $she-title; }

.status-indicator {
  display: flex; align-items: center; gap: 8rpx;
  .status-dot { width: 10rpx; height: 10rpx; background: $she-success; border-radius: 50%; box-shadow: 0 0 8rpx $she-success; }
  .status-text { font-size: 20rpx; color: $she-muted; }
}

.clear-icon { font-size: 24rpx; color: $she-muted; font-weight: 500; }

// 消息列表
.message-scroll-view {
  flex: 1;
  overflow: hidden;
}

.message-container {
  padding: 32rpx;
}

// 欢迎
.welcome-box {
  background: #FFF;
  border-radius: 48rpx;
  padding: 60rpx 40rpx;
  margin-bottom: 40rpx;
  box-shadow: 0 8rpx 30rpx rgba(0,0,0,0.03);
}

.welcome-header {
  text-align: center;
  margin-bottom: 60rpx;
  .welcome-logo { font-size: 100rpx; margin-bottom: 24rpx; }
  .welcome-title { font-size: 36rpx; font-weight: 800; color: $she-title; display: block; margin-bottom: 12rpx; }
  .welcome-desc { font-size: 24rpx; color: $she-muted; }
}

.quick-suggest {
  .suggest-title { font-size: 24rpx; font-weight: 700; color: $she-sub; margin-bottom: 24rpx; }
  .suggest-list { display: flex; flex-direction: column; gap: 16rpx; }
  .suggest-item {
    background: #F8F9FB; border-radius: 24rpx; padding: 24rpx 32rpx; display: flex; align-items: center; gap: 16rpx;
    &:active { background: $she-primary-bg; transform: scale(0.98); }
    .suggest-icon { font-size: 24rpx; }
    .suggest-text { font-size: 26rpx; color: $she-text; font-weight: 500; }
  }
}

// 消息行
.message-row {
  display: flex; gap: 20rpx; margin-bottom: 48rpx; align-items: flex-start;
  
  &.user { justify-content: flex-end; }
}

.msg-avatar-box {
  width: 72rpx; height: 72rpx; border-radius: 24rpx; background: #FFF; @include flex-center; font-size: 36rpx; flex-shrink: 0; box-shadow: $she-shadow-sm;
  &.user-avatar { background: $she-primary-bg; }
}

.msg-body { max-width: 75%; display: flex; flex-direction: column; gap: 8rpx; }

.message-row.user .msg-body { align-items: flex-end; }

.msg-bubble {
  background: #FFF; border-radius: 32rpx; padding: 24rpx 32rpx;
  .msg-text { font-size: 28rpx; color: $she-text; line-height: 1.6; word-break: break-word; }
}

.message-row.user .msg-bubble {
  background: $she-gradient-primary;
  border-radius: 32rpx 4rpx 32rpx 32rpx;
  .msg-text { color: #FFF; }
}

.message-row.assistant .msg-bubble {
  border-radius: 4rpx 32rpx 32rpx 32rpx;
}

.msg-time { font-size: 20rpx; color: #CCC; padding: 0 8rpx; }

// 打字机加载
.dot-loading {
  display: flex; gap: 8rpx; padding: 10rpx 0;
  .dot { width: 12rpx; height: 12rpx; background: $she-primary; border-radius: 50%; animation: dot-pulse 1s infinite alternate; }
  .dot:nth-child(2) { animation-delay: 0.2s; }
  .dot:nth-child(3) { animation-delay: 0.4s; }
}

@keyframes dot-pulse { from { opacity: 0.3; transform: scale(0.8); } to { opacity: 1; transform: scale(1.1); } }

// 底部区域
.chat-footer {
  background: #FFF; padding: 20rpx 32rpx 60rpx; border-top: 1rpx solid #EADDD8; box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.02);
  &.focused { padding-bottom: 20rpx; }
}

.tool-bar {
  display: flex; gap: 24rpx; margin-bottom: 24rpx;
  .tool-item {
    background: #F8F9FB; border-radius: 40rpx; padding: 12rpx 24rpx; display: flex; align-items: center; gap: 10rpx;
    &:active { background: #EEE; }
    .tool-icon { font-size: 24rpx; }
    .tool-label { font-size: 22rpx; color: $she-sub; font-weight: 600; }
  }
}

.input-main {
  display: flex; align-items: flex-end; gap: 20rpx;
}

.input-box {
  flex: 1; background: #F8F9FB; border-radius: 40rpx; padding: 16rpx 32rpx; min-height: 80rpx;
  .textarea-input { width: 100%; font-size: 30rpx; color: $she-text; line-height: 1.4; }
}

.send-circle-btn {
  width: 80rpx; height: 80rpx; border-radius: 50%; background: #EEE; @include flex-center; transition: all 0.3s;
  .send-icon { color: #FFF; font-size: 40rpx; }
  &.can-send { background: $she-primary; box-shadow: 0 4rpx 16rpx rgba($she-primary, 0.3); }
}

.footer-disclaimer {
  text-align: center; margin-top: 24rpx;
  text { font-size: 18rpx; color: #CCC; }
}

.animate-fade-in { animation: fadeIn 0.8s ease forwards; }
.animate-slide-up { animation: slideUp 0.6s ease forwards; opacity: 0; }
</style>
