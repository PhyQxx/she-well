<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo"><SheIcon name="brand" :size="60"/></div>
        <h1 class="brand-name">SheWell</h1>
        <p class="brand-slogan">女性健康生活方式管理</p>

        <div class="brand-features">
          <div class="feature-item" v-for="f in features" :key="f.icon">
            <span class="feature-icon"><SheIcon :name="featureIcon(f.icon)" :size="23"/></span>
            <span class="feature-text">{{ f.text }}</span>
          </div>
        </div>
      </div>

      <!-- 装饰圆形 -->
      <div class="deco-circle deco-1"></div>
      <div class="deco-circle deco-2"></div>
    </div>

    <!-- 右侧登录区 -->
    <div class="login-form-area">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>登录以继续您的健康管理之旅</p>
        </div>

        <el-form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label class="form-label">手机号</label>
            <el-input
              v-model="phone"
              placeholder="请输入手机号"
              size="large"
              :prefix-icon="Phone"
              maxlength="11"
            />
          </div>

          <div class="form-group">
            <label class="form-label">验证码</label>
            <div class="code-input-row">
              <el-input
                v-model="code"
                placeholder="请输入验证码"
                size="large"
                :prefix-icon="Lock"
                maxlength="6"
                @keyup.enter="handleLogin"
              />
              <el-button
                class="code-btn"
                :disabled="countdown > 0"
                @click="handleSendCode"
              >
                {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
              </el-button>
            </div>
          </div>

          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录 / 注册
          </el-button>

          <div class="login-tips">
            <span>登录即表示同意</span>
            <el-link type="primary">《用户协议》</el-link>
            <span>和</span>
            <el-link type="primary">《隐私政策》</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const featureIcons:Record<string,string> = {"\ud83c\udf38": "brand", "\ud83c\udfe0": "home", "\ud83d\udcc5": "calendar", "\ud83e\ude78": "period", "\ud83e\udd30": "pregnancy", "\ud83e\udd31": "pregnancy", "\ud83c\udf7c": "baby", "\ud83d\udc76": "baby", "\ud83c\udfaf": "trying", "\ud83d\udccb": "checkin", "\u2705": "check", "\u2714\ufe0f": "check", "\u2764\ufe0f": "heart", "\ud83d\udc96": "heart", "\ud83d\udc95": "heart", "\ud83d\udcca": "chart", "\ud83d\udcc8": "chart", "\ud83d\udcda": "book", "\ud83d\udcd6": "book", "\ud83d\udcf0": "book", "\ud83d\udcac": "community", "\ud83e\udd16": "ai", "\u2728": "discover", "\ud83c\udfc6": "award", "\ud83d\udd14": "bell", "\ud83d\udc64": "person", "\ud83d\udc65": "users", "\u2699\ufe0f": "settings", "\ud83d\udd12": "lock", "\ud83d\udee1\ufe0f": "shield", "\ud83c\udf21\ufe0f": "thermometer", "\ud83e\uddea": "strip", "\ud83d\udca7": "water", "\ud83d\ude34": "moon", "\ud83c\udfc3": "walk", "\ud83e\udd57": "food", "\ud83d\udcdd": "journal", "\u270f\ufe0f": "edit", "\ud83d\udc69\u200d\u2695\ufe0f": "expert", "\u2753": "question", "\ud83c\udf81": "gift", "\ud83d\uddbc\ufe0f": "image", "\ud83d\udd0d": "search", "\u2795": "plus", "\u27a1\ufe0f": "arrow", "\u23f0": "clock", "\ud83d\udeaa": "logout", "\ud83d\udd04": "refresh", "\ud83c\udf3f": "leaf", "\ud83c\udf31": "leaf", "\u26a0\ufe0f": "warning", "\ud83d\udc41\ufe0f": "eye", "\ud83d\udca1": "discover", "\ud83c\udfe5": "expert", "\u2696\ufe0f": "chart", "\ud83e\uddd8": "walk", "\ud83c\udf72": "food", "\ud83c\udf19": "moon", "\ud83c\udf3a": "brand"}
function featureIcon(value:string){return featureIcons[value]||'heart'}

import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { Phone, Lock } from '@element-plus/icons-vue'
import { sendCode } from '@/api'

const router = useRouter()
const auth = useAuthStore()
const phone = ref('')
const code = ref('')
const loading = ref(false)
const countdown = ref(0)

const features = [
  { icon: '📅', text: '智能经期预测' },
  { icon: '🤰', text: '备孕怀孕全程管理' },
  { icon: '💪', text: '健康习惯打卡' },
  { icon: '📊', text: '专业健康报告' },
]

async function handleSendCode() {
  if (!phone.value || phone.value.length !== 11) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  try {
    await sendCode(phone.value)
    ElMessage.success('验证码已发送')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  } catch {
    ElMessage.error('发送验证码失败')
  }
}

async function handleLogin() {
  if (!phone.value) { ElMessage.warning('请输入手机号'); return }
  if (!code.value) { ElMessage.warning('请输入验证码'); return }
  loading.value = true
  try {
    await auth.login(phone.value, code.value)
    router.push('/home')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.login-page {
  display: flex;
  min-height: 100vh;
}

// --------------------------------------------
// 左侧品牌区
// --------------------------------------------
.login-brand {
  flex: 1.2;
  background: $she-gradient-primary;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 10px 0 30px rgba(0, 0, 0, 0.05);

  @media (max-width: 992px) {
    flex: 1;
  }

  @media (max-width: 768px) {
    display: none;
  }
}

.brand-bg-pattern {
  position: absolute;
  inset: 0;
  opacity: 0.1;
  background-image: radial-gradient(#fff 2px, transparent 2px);
  background-size: 30px 30px;
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
  padding: $she-space-8;
}

.brand-logo-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: $she-space-6;
}

.brand-logo {
  font-size: 100px;
  position: relative;
  z-index: 2;
  animation: float 4s ease-in-out infinite;
}

.logo-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 140px;
  height: 140px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.4) 0%, transparent 70%);
  filter: blur(20px);
  animation: pulse 4s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(5deg); }
}

.brand-name {
  font-size: 56px;
  font-weight: 800;
  margin-bottom: $she-space-2;
  letter-spacing: 4px;
  text-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.brand-slogan {
  font-size: $she-font-size-xl;
  font-weight: 300;
  opacity: 0.95;
  margin-bottom: $she-space-12;
  letter-spacing: 1px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: $she-space-4;
  text-align: left;
  max-width: 320px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: $she-space-4;
  padding: $she-space-4 $she-space-6;
  background: rgba(255,255,255,0.1);
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: $she-radius-xl;
  backdrop-filter: blur(12px);
  transition: all $she-transition-normal;

  &:hover {
    background: rgba(255,255,255,0.2);
    transform: translateX(10px);
    border-color: rgba(255,255,255,0.3);
  }
}

.feature-icon {
  font-size: 28px;
}

.feature-text {
  font-size: $she-font-size-md;
  font-weight: 600;
  letter-spacing: 0.5px;
}

// 装饰圆形
.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(255,255,255,0.2), rgba(255,255,255,0.05));

  &.deco-1 {
    width: 500px;
    height: 500px;
    top: -150px;
    right: -150px;
    animation: pulse 6s ease-in-out infinite;
  }

  &.deco-2 {
    width: 400px;
    height: 400px;
    bottom: -100px;
    left: -100px;
    animation: pulse 6s ease-in-out infinite 1.5s;
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1) translate(0, 0); opacity: 0.4; }
  50% { transform: scale(1.05) translate(-10px, -10px); opacity: 0.7; }
}

// --------------------------------------------
// 右侧登录表单区
// --------------------------------------------
.login-form-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: $she-space-8;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: $she-space-4;
}

.login-header {
  text-align: left;
  margin-bottom: $she-space-10;

  h2 {
    font-size: 32px;
    font-weight: 800;
    color: $she-title;
    margin-bottom: $she-space-2;
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      left: 0;
      bottom: -8px;
      width: 40px;
      height: 4px;
      background: $she-primary;
      border-radius: 2px;
    }
  }

  p {
    color: $she-muted;
    font-size: $she-font-size-md;
    margin-top: $she-space-4;
  }
}

.login-form {
  .form-group {
    margin-bottom: $she-space-6;
  }

  .form-label {
    display: block;
    font-size: $she-font-size-sm;
    font-weight: 700;
    color: $she-sub;
    margin-bottom: $she-space-2;
  }

  :deep(.el-input__wrapper) {
    box-shadow: none;
    background: $she-bg;
    border: 1px solid transparent;
    padding: 0 $she-space-4;
    height: 52px;
    border-radius: $she-radius-lg;
    transition: all $she-transition-fast;

    &.is-focus {
      background: #fff;
      border-color: $she-primary;
      box-shadow: 0 0 0 4px rgba($she-primary, 0.1);
    }
  }

  .code-input-row {
    display: flex;
    gap: $she-space-3;

    .el-input {
      flex: 1;
    }

    .code-btn {
      height: 52px;
      padding: 0 $she-space-6;
      border-radius: $she-radius-lg;
      font-weight: 600;
      color: $she-primary;
      border-color: $she-primary-light;
      background: #fff;

      &:hover {
        background: $she-primary-bg;
      }

      &:disabled {
        color: $she-muted;
        border-color: $she-border;
        background: $she-bg;
      }
    }
  }
}

.login-btn {
  width: 100%;
  height: 56px;
  font-size: $she-font-size-lg;
  font-weight: 700;
  margin-top: $she-space-6;
  border-radius: $she-radius-xl;
  background: $she-gradient-primary;
  border: none;
  box-shadow: 0 8px 20px rgba($she-primary, 0.2);
  transition: all $she-transition-normal;

  &:hover {
    box-shadow: 0 12px 25px rgba($she-primary, 0.3);
    transform: translateY(-2px);
  }

  &:active {
    transform: translateY(0) scale(0.98);
  }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(-30px); }
  to { opacity: 1; transform: translateX(0); }
}

.animate-slide-in {
  animation: slideIn 0.8s ease forwards;
  opacity: 0;
}

.login-tips {
  text-align: center;
  margin-top: $she-space-6;
  font-size: $she-font-size-xs;
  color: $she-muted;

  .el-link {
    margin: 0 $she-space-1;
  }
}
</style>
