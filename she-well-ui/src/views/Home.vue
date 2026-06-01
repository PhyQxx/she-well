<template>
  <div class="home-page">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner animate-fade-in">
      <div class="welcome-content">
        <h2 class="welcome-title">早上好，{{ auth.nickname || '用户' }} 👋</h2>
        <p class="welcome-sub">今天也要好好关注自己的健康哦~</p>
      </div>
      <div class="welcome-date">
        <div class="date-text">{{ today }}</div>
        <div class="weather-text">今日宜：保持好心情 🌸</div>
      </div>
    </div>

    <el-row :gutter="24" class="main-content">
      <!-- 左侧：核心数据 -->
      <el-col :span="16" :xs="24">
        <!-- 今日概览 -->
        <div class="card overview-card animate-slide-up">
          <div class="card-header">
            <div class="header-title-group">
              <span class="card-title">📅 今日概览</span>
              <span class="card-subtitle">实时监控核心指标</span>
            </div>
            <div class="mode-selector">
              <el-tag :type="currentModeType" effect="dark" round class="mode-tag">{{ currentMode }}</el-tag>
            </div>
          </div>
          <div class="overview-grid">
            <div
              class="stat-card period"
              :class="{ active: currentMode === '经期管理' }"
              @click="router.push('/period')"
            >
              <div class="stat-icon">🩸</div>
              <div class="stat-content">
                <div class="stat-num">{{ stats.cycleDay || '--' }}</div>
                <div class="stat-label">周期第几天</div>
              </div>
              <div class="stat-badge" v-if="currentMode === '经期管理'">Active</div>
              <div class="stat-hover-icon"><el-icon><ArrowRight /></el-icon></div>
            </div>
            <div
              class="stat-card pregnant"
              :class="{ active: currentMode === '怀孕中' }"
              @click="router.push('/pregnancy')"
            >
              <div class="stat-icon">📆</div>
              <div class="stat-content">
                <div class="stat-num">{{ stats.nextPeriod || '--' }}</div>
                <div class="stat-label">距下次经期</div>
              </div>
              <div class="stat-badge" v-if="currentMode === '怀孕中'">Active</div>
              <div class="stat-hover-icon"><el-icon><ArrowRight /></el-icon></div>
            </div>
            <div
              class="stat-card trying"
              :class="{ active: currentMode === '备孕中' }"
              @click="router.push('/pregnancy')"
            >
              <div class="stat-icon">🎯</div>
              <div class="stat-content">
                <div class="stat-num">{{ stats.ovulation || '--' }}</div>
                <div class="stat-label">距排卵日</div>
              </div>
              <div class="stat-badge" v-if="currentMode === '备孕中'">Active</div>
              <div class="stat-hover-icon"><el-icon><ArrowRight /></el-icon></div>
            </div>
          </div>
        </div>

        <!-- 近期记录 -->
        <div class="card records-card animate-slide-up" style="animation-delay: 0.1s">
          <div class="card-header">
            <div class="header-title-group">
              <span class="card-title">📊 近期记录</span>
              <span class="card-subtitle">您的健康历史记录</span>
            </div>
            <el-radio-group v-model="recordType" size="small" class="record-toggle">
              <el-radio-button label="period">经期</el-radio-button>
              <el-radio-button label="symptoms">症状</el-radio-button>
            </el-radio-group>
          </div>
          
          <div v-if="periodRecords.length === 0" class="empty-state">
            <div class="empty-illustration">📅</div>
            <div class="empty-text">暂无记录，关注健康第一步</div>
            <el-button type="primary" round size="small" @click="router.push('/period')">立即记录</el-button>
          </div>
          
          <el-table v-else :data="periodRecords" stripe class="records-table">
            <el-table-column prop="startDate" label="开始日期" min-width="120" />
            <el-table-column prop="endDate" label="结束日期" min-width="120" />
            <el-table-column prop="duration" label="持续天数" align="center" width="100">
              <template #default="{ row }">
                <span class="duration-text">{{ row.duration }} 天</span>
              </template>
            </el-table-column>
            <el-table-column prop="flowLevel" label="流量" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="flowTagType(row.flowLevel)" effect="light" round>
                  {{ flowLabels[row.flowLevel] || '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default>
                <el-button type="primary" link icon="ArrowRight" @click="router.push('/period')"></el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <!-- 右侧：习惯 & 文章 -->
      <el-col :span="8" :xs="24">
        <!-- 今日目标 -->
        <div class="card habits-card animate-slide-up" style="animation-delay: 0.2s">
          <div class="card-header">
            <span class="card-title">🎯 今日目标</span>
            <el-button type="primary" link @click="router.push('/checkin')">查看全部</el-button>
          </div>
          <div class="habits-list">
            <div
              v-for="h in habits"
              :key="h.id"
              class="habit-item"
              :style="{ '--habit-color': h.color || '#e91e63' }"
            >
              <div class="habit-info">
                <span class="habit-icon">{{ h.icon || '✨' }}</span>
                <span class="habit-name">{{ h.name }}</span>
              </div>
              <el-checkbox size="large" checked />
            </div>
            <el-empty
              v-if="habits.length === 0"
              description="开启一个好习惯吧"
              :image-size="60"
            />
          </div>
          <el-button
            class="add-habit-btn"
            plain
            @click="showAddHabit"
          >
            <el-icon><Plus /></el-icon> 养成新习惯
          </el-button>
        </div>

        <!-- 知识发现 -->
        <div class="card articles-card animate-slide-up" style="animation-delay: 0.3s">
          <div class="card-header">
            <span class="card-title">📰 发现知识</span>
            <el-button type="primary" link @click="loadArticles">换一批</el-button>
          </div>
          <div class="articles-list">
            <div
              v-for="a in articles"
              :key="a.id"
              class="article-item"
              @click="router.push('/knowledge')"
            >
              <div class="article-info">
                <div class="article-title">{{ a.title }}</div>
                <div class="article-meta">
                  <span class="meta-item"><el-icon><View /></el-icon> {{ a.readCount || 0 }}</span>
                  <span class="meta-item"><el-icon><Star /></el-icon> {{ a.likeCount || 0 }}</span>
                </div>
              </div>
              <el-image
                v-if="a.coverImage"
                :src="a.coverImage"
                class="article-cover"
                fit="cover"
              >
                <template #error>
                  <div class="image-placeholder">📚</div>
                </template>
              </el-image>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷工具区 -->
    <div class="quick-access-section animate-slide-up" style="animation-delay: 0.4s">
      <h3 class="section-title">✨ 快捷工具</h3>
      <div class="quick-access-grid">
        <div
          v-for="action in quickActions"
          :key="action.key"
          class="quick-access-item"
          @click="handleAction(action)"
        >
          <div class="item-icon-wrapper">
            <span class="item-icon">{{ action.icon }}</span>
          </div>
          <div class="item-label">{{ action.label }}</div>
          <div class="item-desc">{{ action.desc }}</div>
        </div>
      </div>
    </div>

    <!-- 添加习惯弹窗 -->
    <el-dialog v-model="habitDialogVisible" title="添加习惯" width="420px" destroy-on-close align-center>
      <el-form label-width="70px" label-position="top">
        <el-form-item label="习惯名称" required>
          <el-input v-model="habitForm.name" placeholder="如：每天喝8杯水" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="图标">
          <div class="icon-picker">
            <span
              v-for="ic in habitIcons"
              :key="ic"
              class="icon-option"
              :class="{ active: habitForm.icon === ic }"
              @click="habitForm.icon = ic"
            >{{ ic }}</span>
          </div>
        </el-form-item>
        <el-form-item label="主题色">
          <div class="color-picker">
            <span
              v-for="c in habitColors"
              :key="c"
              class="color-option"
              :class="{ active: habitForm.color === c }"
              :style="{ background: c }"
              @click="habitForm.color = c"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="habitDialogVisible = false" round>取消</el-button>
          <el-button type="primary" :loading="habitSubmitting" @click="submitHabit" round>确认添加</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { ArrowRight, Plus, View, Star } from '@element-plus/icons-vue'
import { getPeriodRecords, getHabits, getRecommendArticles, addHabit } from '@/api'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()
const app = useAppStore()

const stats = ref({ cycleDay: 0, nextPeriod: 0, ovulation: 0 })
const periodRecords = ref<any[]>([])
const habits = ref<any[]>([])
const articles = ref<any[]>([])
const loading = ref(false)
const recordType = ref('period')

const habitDialogVisible = ref(false)
const habitSubmitting = ref(false)
const habitForm = ref({ name: '', icon: '✨', category: '', color: '#e84393' })
const habitIcons = ['✨', '💧', '🏃', '🧘', '💊', '🥗', '😴', '📖', '🍎', '🦷', '🧴', '💤']
const habitColors = ['#e84393', '#6c5ce7', '#00b894', '#fdcb6e', '#0984e3', '#d63031', '#e17055', '#00cec9']

const flowLabels = ['', '极少', '少', '中', '多']
const flowTagType = (level: number) => {
  const types = ['', 'info', 'success', 'warning', 'danger']
  return types[level] || 'info'
}

const today = dayjs().format('YYYY年MM月DD日 ddd')
const currentMode = computed(() => app.modeLabel)

const currentModeType = computed(() => {
  const map: Record<string, string> = {
    '经期管理': 'danger',
    '备孕中': 'warning',
    '怀孕中': 'success',
    '妈妈模式': 'primary'
  }
  return map[currentMode.value] || 'primary'
})

const quickActions = [
  { key: 'period', icon: '🩸', label: '记录经期', path: '/period', desc: '轻松记录周期' },
  { key: 'bbt', icon: '🌡️', label: '基础体温', path: '/checkin?type=bbt', desc: '把握排卵规律' },
  { key: 'strip', icon: '🧪', label: '排卵试纸', path: '/checkin?type=strip', desc: '精准测排卵' },
  { key: 'intercourse', icon: '💕', label: '同房记录', path: '/checkin?type=intercourse', desc: '甜蜜生活记录' },
  { key: 'ai', icon: '🤖', label: 'AI助手', path: '/ai', desc: '健康咨询解答' },
  { key: 'report', icon: '📊', label: '健康报告', path: '/health', desc: '多维数据分析' },
]

async function loadData() {
  loading.value = true
  try {
    const [records, habitRes, articleRes] = await Promise.all([
      getPeriodRecords(),
      getHabits(),
      getRecommendArticles(5),
    ])
    periodRecords.value = (records?.data || records || []).slice(0, 5)
    habits.value = (habitRes?.data || habitRes || []).slice(0, 3)
    articles.value = articleRes?.data || articleRes || []
  } catch (e) {
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
  }
}

async function loadArticles() {
  try {
    const res = await getRecommendArticles(5)
    articles.value = res?.data || res || []
  } catch {
    ElMessage.error('获取文章失败')
  }
}

function handleAction(action: any) {
  router.push(action.path)
}

function showAddHabit() {
  habitForm.value = { name: '', icon: '✨', category: '', color: '#e84393' }
  habitDialogVisible.value = true
}

async function submitHabit() {
  if (!habitForm.value.name.trim()) {
    ElMessage.warning('请输入习惯名称')
    return
  }
  habitSubmitting.value = true
  try {
    await addHabit(habitForm.value)
    ElMessage.success('添加成功')
    habitDialogVisible.value = false
    loadData()
  } catch {
    ElMessage.error('添加失败')
  } finally {
    habitSubmitting.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.home-page {
  @include page-container;
  max-width: 1400px;
  margin: 0 auto;
}

// --------------------------------------------
// 欢迎横幅
// --------------------------------------------
.welcome-banner {
  @include gradient-card($she-primary, $she-primary-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $she-space-6;
  color: #fff;
  box-shadow: $she-shadow-lg;
  position: relative;
  overflow: hidden;

  &::after {
    content: '🌸';
    position: absolute;
    right: -20px;
    bottom: -20px;
    font-size: 120px;
    opacity: 0.1;
    transform: rotate(-15deg);
  }

  .welcome-title {
    font-size: $she-font-size-2xl;
    font-weight: $she-font-weight-bold;
    margin-bottom: $she-space-1;
  }

  .welcome-sub {
    font-size: $she-font-size-md;
    opacity: 0.95;
  }

  .welcome-date {
    text-align: right;
    .date-text {
      font-size: $she-font-size-lg;
      font-weight: 600;
      margin-bottom: 4px;
    }
    .weather-text {
      font-size: $she-font-size-xs;
      opacity: 0.8;
    }
  }
}

// --------------------------------------------
// 通用卡片样式增强
// --------------------------------------------
.card {
  @include soft-card;
  margin-bottom: $she-space-6;
  transition: all $she-transition-normal;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: $she-space-4;

    .header-title-group {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .card-title {
      font-size: $she-font-size-md;
      font-weight: 700;
      color: $she-title;
    }

    .card-subtitle {
      font-size: 11px;
      color: $she-muted;
      font-weight: 400;
    }
  }
}

// --------------------------------------------
// 概览卡片
// --------------------------------------------
.overview-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $she-space-4;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: $she-space-4;
  padding: $she-space-5;
  border-radius: $she-radius-xl;
  color: #fff;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all $she-transition-normal;
  background: $she-bg;
  color: $she-text;
  border: 1px solid $she-border;

  &.active {
    color: #fff;
    border: none;
    transform: translateY(-4px);
    box-shadow: $she-shadow-lg;
    
    &.period { background: linear-gradient(135deg, $she-period, lighten($she-period, 12%)); }
    &.pregnant { background: linear-gradient(135deg, $she-pregnant, lighten($she-pregnant, 12%)); }
    &.trying { background: linear-gradient(135deg, $she-trying, lighten($she-trying, 12%)); }
  }

  &:not(.active):hover {
    background: $she-white;
    border-color: $she-primary-light;
    transform: translateY(-2px);
  }

  .stat-icon { font-size: 36px; }
  .stat-num { font-size: 28px; font-weight: 700; line-height: 1; margin-bottom: 4px; }
  .stat-label { font-size: 12px; opacity: 0.8; }

  .stat-badge {
    position: absolute;
    top: 8px;
    right: 8px;
    background: rgba(255,255,255,0.2);
    padding: 2px 8px;
    border-radius: $she-radius-full;
    font-size: 10px;
    text-transform: uppercase;
  }

  .stat-hover-icon {
    position: absolute;
    right: 12px;
    bottom: 12px;
    opacity: 0;
    transition: all $she-transition-fast;
    transform: translateX(10px);
  }

  &:hover .stat-hover-icon {
    opacity: 0.8;
    transform: translateX(0);
  }
}

// --------------------------------------------
// 记录列表
// --------------------------------------------
.records-table {
  border-radius: $she-radius-lg;
  overflow: hidden;
  
  :deep(.el-table__header) {
    th {
      background-color: $she-bg;
      color: $she-muted;
      font-weight: 600;
      font-size: 12px;
    }
  }

  .duration-text {
    font-weight: 700;
    color: $she-primary;
  }
}

.empty-state {
  padding: $she-space-10 0;
  text-align: center;
  .empty-illustration { font-size: 48px; margin-bottom: $she-space-2; }
  .empty-text { color: $she-muted; margin-bottom: $she-space-4; font-size: $she-font-size-sm; }
}

// --------------------------------------------
// 习惯卡片
// --------------------------------------------
.habits-list {
  display: flex;
  flex-direction: column;
  gap: $she-space-3;
  margin-bottom: $she-space-4;
}

.habit-item {
  @include flex-between;
  padding: $she-space-3 $she-space-4;
  background: $she-bg;
  border-radius: $she-radius-lg;
  border-left: 4px solid var(--habit-color);
  transition: all $she-transition-fast;

  &:hover {
    background: $she-white;
    box-shadow: $she-shadow-sm;
    transform: translateX(4px);
  }

  .habit-info {
    display: flex;
    align-items: center;
    gap: $she-space-3;
    .habit-icon { font-size: 18px; }
    .habit-name { font-size: $she-font-size-sm; font-weight: 500; color: $she-text; }
  }
}

.add-habit-btn {
  width: 100%;
  border-style: dashed;
  height: 44px;
  border-radius: $she-radius-lg;
  font-weight: 600;
}

// --------------------------------------------
// 文章列表
// --------------------------------------------
.article-item {
  display: flex;
  gap: $she-space-4;
  padding: $she-space-2;
  border-radius: $she-radius-md;
  cursor: pointer;
  transition: all $she-transition-fast;

  &:hover {
    background: $she-bg;
    .article-title { color: $she-primary; }
    .article-cover { transform: scale(1.05); }
  }

  .article-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 2px 0;
  }

  .article-title {
    @include text-ellipsis(2);
    font-size: $she-font-size-sm;
    font-weight: 600;
    line-height: 1.4;
    color: $she-text;
  }

  .article-meta {
    display: flex;
    gap: $she-space-3;
    font-size: 11px;
    color: $she-muted;
    .meta-item { display: flex; align-items: center; gap: 4px; }
  }

  .article-cover {
    width: 80px;
    height: 60px;
    border-radius: $she-radius-md;
    box-shadow: $she-shadow-sm;
  }
}

// --------------------------------------------
// 快捷入口
// --------------------------------------------
.quick-access-section {
  margin-top: $she-space-8;
  .section-title { font-size: $she-font-size-lg; font-weight: 700; color: $she-title; margin-bottom: $she-space-4; }
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: $she-space-4;
}

.quick-access-item {
  @include soft-card;
  padding: $she-space-5;
  text-align: center;
  cursor: pointer;
  transition: all $she-transition-normal;

  &:hover {
    transform: translateY(-6px);
    box-shadow: $she-shadow-lg;
    .item-icon-wrapper { background: $she-primary; color: #fff; transform: scale(1.1); }
  }

  .item-icon-wrapper {
    width: 52px;
    height: 52px;
    margin: 0 auto $she-space-3;
    background: $she-primary-bg;
    color: $she-primary;
    border-radius: 16px;
    @include flex-center;
    transition: all $she-transition-normal;
  }

  .item-icon { font-size: 24px; }
  .item-label { font-size: $she-font-size-sm; font-weight: 700; color: $she-title; margin-bottom: 2px; }
  .item-desc { font-size: 11px; color: $she-muted; }
}

// --------------------------------------------
// 弹窗样式
// --------------------------------------------
.icon-picker {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
  .icon-option {
    @include flex-center;
    height: 40px;
    font-size: 20px;
    background: $she-bg;
    border-radius: $she-radius-md;
    cursor: pointer;
    border: 2px solid transparent;
    &.active { border-color: $she-primary; background: $she-white; }
  }
}

.color-picker {
  display: flex;
  gap: 10px;
  .color-option {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    cursor: pointer;
    border: 2px solid #fff;
    box-shadow: 0 0 0 1px $she-border;
    &.active { box-shadow: 0 0 0 2px $she-primary; }
  }
}

// --------------------------------------------
// 响应式
// --------------------------------------------
@media (max-width: 1200px) {
  .quick-access-grid { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 768px) {
  .overview-grid { grid-template-columns: 1fr; }
  .quick-access-grid { grid-template-columns: repeat(2, 1fr); }
}

// --------------------------------------------
// 动画定义
// --------------------------------------------
.animate-fade-in { @include fade-in; }
.animate-slide-up { @include slide-up; opacity: 0; }
</style>
