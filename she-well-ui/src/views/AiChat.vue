<template>
  <div class="ai-chat-page">
    <div class="chat-container">
      <!-- 左侧：历史与功能 -->
      <div class="chat-sidebar">
        <div class="sidebar-header">
          <el-button type="primary" class="new-chat-btn" @click="resetChat">
            <el-icon><Plus /></el-icon> 开启新对话
          </el-button>
        </div>

        <div class="sidebar-menu">
          <div class="menu-group">
            <div class="menu-title">智能助手</div>
            <div class="menu-item active">
              <span class="menu-icon"><SheIcon name="ai" :size="23"/></span>
              <span class="menu-text">健康咨询</span>
            </div>
            <div class="menu-item" @click="handleTool('advice')">
              <span class="menu-icon"><SheIcon name="discover" :size="23"/></span>
              <span class="menu-text">每日建议</span>
            </div>
            <div class="menu-item" @click="handleTool('cycle')">
              <span class="menu-icon"><SheIcon name="chart" :size="23"/></span>
              <span class="menu-text">周期分析</span>
            </div>
          </div>

          <div class="menu-group history-group">
            <div class="menu-title">最近对话</div>
            <div v-if="history.length === 0" class="history-empty">暂无对话记录</div>
            <div
              v-for="h in history"
              :key="h.id"
              class="history-item"
              @click="loadHistoryItem(h)"
            >
              <el-icon><ChatDotRound /></el-icon>
              <span class="history-text">{{ h.question }}</span>
            </div>
          </div>
        </div>

        <div class="sidebar-footer">
          <div class="model-status">
            <div class="status-dot"></div>
            <span>当前模型：{{ currentModelName }}</span>
          </div>
        </div>
      </div>

      <!-- 右侧：聊天主区 -->
      <div class="chat-main">
        <div class="chat-header">
          <div class="header-info">
            <h3>AI 健康助手</h3>
            <span class="status">在线 · 随时为您解答</span>
          </div>
          <div class="header-actions">
            <el-tooltip content="免责声明" placement="bottom">
              <el-button circle :icon="Warning" @click="showDisclaimer = true" />
            </el-tooltip>
          </div>
        </div>

        <div class="message-list" ref="messageListRef">
          <!-- 初始欢迎 -->
          <div v-if="messages.length === 0" class="welcome-screen animate-fade-in">
            <div class="welcome-logo"><SheIcon name="brand" :size="31"/></div>
            <h2>你好，{{ nickname }}</h2>
            <p>我是你的 SheWell AI 健康助手。你可以问我关于经期、备孕或日常健康的任何问题。</p>

            <div class="quick-cards">
              <div
                v-for="q in quickQuestions"
                :key="q"
                class="quick-card"
                @click="sendQuick(q)"
              >
                <div class="card-icon"><SheIcon name="question" :size="31"/></div>
                <div class="card-text">{{ q }}</div>
              </div>
            </div>
          </div>

          <!-- 消息内容 -->
          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="message-wrapper"
            :class="msg.role"
          >
            <div class="message-avatar">
              {{ msg.role === 'user' ? '👩' : '🤖' }}
            </div>
            <div class="message-content">
              <div class="message-bubble shadow-sm">
                <div class="text-content" v-html="formatContent(msg.content)"></div>
              </div>
              <div class="message-meta">{{ msg.time }}</div>
            </div>
          </div>

          <!-- 正在输入 -->
          <div v-if="isTyping" class="message-wrapper assistant">
            <div class="message-avatar"><SheIcon name="ai" :size="31"/></div>
            <div class="message-content">
              <div class="message-bubble typing-bubble">
                <div class="typing-dots">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input-area">
          <div class="disclaimer-mini" v-if="showDisclaimer">
            <el-icon><Warning /></el-icon>
            <span>AI 生成内容仅供参考，不构成医疗建议。</span>
            <el-button link @click="showDisclaimer = false">不再提示</el-button>
          </div>

          <div class="input-container">
            <el-input
              v-model="input"
              type="textarea"
              :rows="1"
              autosize
              placeholder="输入你的问题，按 Enter 发送..."
              @keydown.enter.prevent="handleEnter"
              class="custom-input"
            />
            <el-button
              type="primary"
              circle
              :icon="Promotion"
              class="send-btn"
              :disabled="!input.trim() || isTyping"
              @click="send"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 免责弹窗 -->
    <el-dialog v-model="showFullDisclaimer" title="AI 助手免责声明" width="500px">
      <p>SheWell AI 助手基于人工智能技术，旨在为您提供便捷的健康信息查询和个性化建议。</p>
      <p style="margin-top: 10px; color: #E91E63; font-weight: bold;">请注意：</p>
      <ul style="margin-left: 20px; line-height: 2;">
        <li>AI 的回复不能替代专业医生的面诊和诊断。</li>
        <li>如有任何身体不适或紧急情况，请立即就医。</li>
        <li>不要根据 AI 的建议自行服药或更改治疗方案。</li>
      </ul>
      <template #footer>
        <el-button type="primary" @click="showFullDisclaimer = false">我明白了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, computed } from 'vue'
import { Plus, ChatDotRound, Promotion, Warning } from '@element-plus/icons-vue'
import { consult, getAiHistory, getAiModels, getHealthAdvice, getCycleAnalysis } from '@/api'
import { useAuthStore } from '@/stores/auth'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'

const auth = useAuthStore()
const nickname = computed(() => auth.nickname || '小仙女')

const input = ref('')
const messages = ref<any[]>([])
const isTyping = ref(false)
const history = ref<any[]>([])
const showDisclaimer = ref(true)
const showFullDisclaimer = ref(false)
const models = ref<any[]>([])
const messageListRef = ref<HTMLElement | null>(null)

const currentModelName = computed(() => {
  return models.value.find(m => m.isDefault)?.name || '智能模型'
})

const quickQuestions = [
  '经期推迟该怎么办？',
  '备孕期间饮食要注意什么？',
  '如何提高受孕几率？',
  '帮我分析一下我的经期规律。'
]

function formatContent(content: string) {
  if (!content) return ''
  try {
    return marked.parse(content)
  } catch (e) {
    return content.replace(/\n/g, '<br/>')
  }
}

async function loadData() {
  try {
    const [hRes, mRes] = await Promise.all([
      getAiHistory({ page: 1, size: 20 }),
      getAiModels()
    ])
    history.value = hRes?.data?.list || []
    models.value = mRes?.data || []
  } catch {}
}

function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

function handleEnter(e: KeyboardEvent) {
  if (e.shiftKey) return // Allow multi-line
  send()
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
    const res = await consult({ question: text, context: '' })
    messages.value.push({
      role: 'assistant',
      content: res.data?.answer || '抱歉，我现在有点忙，请稍后再试。',
      time: dayjs().format('HH:mm')
    })
    loadData() // 刷新历史
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '服务响应异常，请检查网络。', time: dayjs().format('HH:mm') })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

function sendQuick(q: string) {
  input.value = q
  send()
}

function resetChat() {
  messages.value = []
}

function loadHistoryItem(h: any) {
  messages.value = [
    { role: 'user', content: h.question, time: dayjs(h.createTime).format('HH:mm') },
    { role: 'assistant', content: h.answer, time: dayjs(h.createTime).format('HH:mm') }
  ]
  scrollToBottom()
}

async function handleTool(type: string) {
  isTyping.value = true
  try {
    let res: any
    if (type === 'advice') {
      messages.value.push({ role: 'user', content: '获取今日健康建议', time: dayjs().format('HH:mm') })
      res = await getHealthAdvice()
      messages.value.push({ role: 'assistant', content: res.data?.advice || '今日暂无特别建议，保持好心情哦！', time: dayjs().format('HH:mm') })
    } else {
      messages.value.push({ role: 'user', content: '进行周期深度分析', time: dayjs().format('HH:mm') })
      res = await getCycleAnalysis({ months: 3 })
      messages.value.push({ role: 'assistant', content: res.data?.analysis || '数据不足，无法进行深度分析。', time: dayjs().format('HH:mm') })
    }
  } catch (e) {
    ElMessage.error('获取失败')
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.ai-chat-page {
  height: calc(100vh - 120px);
  background: $she-bg;
}

.chat-container {
  display: flex;
  height: 100%;
  background: #fff;
  border-radius: $she-radius-2xl;
  overflow: hidden;
  box-shadow: $she-shadow-lg;
}

// --------------------------------------------
// 侧边栏
// --------------------------------------------
.chat-sidebar {
  width: 280px;
  background: #fcfcfd;
  border-right: 1px solid $she-border;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: $she-space-6;
  .new-chat-btn {
    width: 100%;
    height: 44px;
    border-radius: $she-radius-lg;
    font-weight: 700;
  }
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  padding: 0 $she-space-4;
  @include custom-scrollbar;

  .menu-group {
    margin-bottom: $she-space-8;
  }

  .menu-title {
    font-size: 11px;
    font-weight: 700;
    color: $she-muted;
    text-transform: uppercase;
    letter-spacing: 1px;
    margin-bottom: $she-space-3;
    padding-left: $she-space-2;
  }

  .menu-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 12px;
    border-radius: $she-radius-lg;
    cursor: pointer;
    transition: all 0.2s;
    margin-bottom: 4px;

    &:hover { background: $she-bg; }
    &.active { background: $she-primary-bg; color: $she-primary; font-weight: 600; }

    .menu-icon { font-size: 18px; }
    .menu-text { font-size: 14px; }
  }

  .history-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 12px;
    border-radius: $she-radius-md;
    cursor: pointer;
    font-size: 13px;
    color: $she-sub;
    white-space: nowrap;
    overflow: hidden;
    margin-bottom: 2px;

    &:hover { background: #FAF4F0; color: $she-primary; }

    .history-text { overflow: hidden; text-overflow: ellipsis; }
  }

  .history-empty { font-size: 12px; color: $she-muted; text-align: center; padding: 20px 0; }
}

.sidebar-footer {
  padding: $she-space-4;
  border-top: 1px solid $she-border;

  .model-status {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 11px;
    color: $she-muted;

    .status-dot { width: 6px; height: 6px; background: $she-success; border-radius: 50%; box-shadow: 0 0 6px $she-success; }
  }
}

// --------------------------------------------
// 聊天主区
// --------------------------------------------
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.chat-header {
  padding: $she-space-4 $she-space-8;
  border-bottom: 1px solid $she-border;
  @include flex-between;

  .header-info {
    h3 { font-size: 18px; font-weight: 800; color: $she-title; margin: 0; }
    .status { font-size: 12px; color: $she-success; }
  }
}

.message-list {
  flex: 1;
  display: flex;
  justify-content: center;
  overflow-y: auto;
  padding: $she-space-8;
  @include custom-scrollbar;
}

.welcome-screen {
  max-width: 600px;
  text-align: center;

  .welcome-logo { font-size: 80px; margin-bottom: 24px; animation: bounce 2s infinite; }
  h2 { font-size: 28px; font-weight: 800; color: $she-title; margin-bottom: 16px; }
  p { font-size: 16px; color: $she-muted; margin-bottom: 48px; line-height: 1.6; }
}

.quick-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.quick-card {
  background: $she-bg;
  border: 1px solid $she-border;
  padding: 20px;
  border-radius: $she-radius-xl;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 12px;

  &:hover { border-color: $she-primary; transform: translateY(-3px); box-shadow: $she-shadow-sm; }
  .card-icon { font-size: 24px; }
  .card-text { font-size: 14px; font-weight: 600; color: $she-text; }
}

.message-wrapper {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
  max-width: 85%;

  &.user {
    flex-direction: row-reverse;
    margin-left: auto;

    .message-bubble { background: $she-primary; color: #fff; border-radius: 20px 4px 20px 20px; }
    .message-meta { text-align: right; }
  }

  &.assistant {
    .message-bubble { background: #f2f3f7; color: $she-text; border-radius: 4px 20px 20px 20px; }
  }
}

.message-avatar {
  width: 40px; height: 40px; border-radius: 12px; @include flex-center; font-size: 24px; background: $she-bg; flex-shrink: 0;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.message-bubble {
  padding: 14px 20px;
  line-height: 1.7;
  font-size: 15px;

  .text-content {
    word-break: break-word;

    :deep(p) { margin-bottom: 8px; &:last-child { margin-bottom: 0; } }
    :deep(ul), :deep(ol) { padding-left: 20px; margin-bottom: 8px; }
    :deep(li) { margin-bottom: 4px; }
    :deep(h1), :deep(h2), :deep(h3) { font-size: 1.1em; font-weight: bold; margin: 12px 0 8px; }
    :deep(code) { background: rgba(0,0,0,0.05); padding: 2px 4px; border-radius: 4px; font-family: monospace; }
    :deep(pre) { background: #f6f8fa; padding: 12px; border-radius: 8px; overflow-x: auto; margin: 8px 0;
      code { background: none; padding: 0; }
    }
    :deep(blockquote) { border-left: 4px solid $she-border; padding-left: 12px; color: $she-muted; margin: 8px 0; }
  }
}

.message-wrapper.user .text-content :deep(code) { background: rgba(255,255,255,0.2); }

.message-meta { font-size: 11px; color: $she-muted; padding: 0 4px; }

// 打字中
.typing-dots {
  display: flex; gap: 4px; align-items: center; height: 20px;
  span { width: 6px; height: 6px; background: $she-primary; border-radius: 50%; animation: typing-bounce 1.4s infinite ease-in-out; }
  span:nth-child(2) { animation-delay: 0.2s; }
  span:nth-child(3) { animation-delay: 0.4s; }
}

@keyframes typing-bounce { 0%, 80%, 100% { transform: scale(0); } 40% { transform: scale(1.0); } }

// --------------------------------------------
// 输入区
// --------------------------------------------
.chat-input-area {
  padding: $she-space-6 $she-space-10 $she-space-10;
  border-top: 1px solid $she-border;
  background: #fff;
}

.disclaimer-mini {
  margin-bottom: 12px; font-size: 12px; color: $she-muted; @include flex-center; gap: 8px;
  .el-icon { color: $she-warning; }
}

.input-container {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: #f8f9fa;
  padding: 8px 12px;
  border-radius: $she-radius-2xl;
  border: 1px solid transparent;
  transition: all 0.2s;

  &:focus-within { background: #fff; border-color: $she-primary; box-shadow: 0 0 0 4px rgba($she-primary, 0.05); }
}

.custom-input {
  :deep(.el-textarea__inner) { border: none; background: transparent; padding: 8px; box-shadow: none !important; font-size: 15px; line-height: 1.6; }
}

.send-btn { width: 44px; height: 44px; flex-shrink: 0; margin-bottom: 2px; }

@keyframes bounce { 0%, 20%, 50%, 80%, 100% { transform: translateY(0); } 40% { transform: translateY(-10px); } 60% { transform: translateY(-5px); } }

.animate-fade-in { @include fade-in; }
</style>
