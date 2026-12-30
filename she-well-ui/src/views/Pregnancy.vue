<template>
  <div class="pregnancy-page">
    <div v-if="record" class="pregnancy-active-view">
      <!-- 顶部：阶段性心情横幅 -->
      <div class="pregnancy-hero animate-fade-in" :style="{ background: currentTrimesterColor }">
        <div class="hero-main">
          <div class="baby-viz-box animate-float">
            <div class="viz-icon">{{ babySizeAnalogy.icon }}</div>
            <div class="viz-label">宝宝现在像一个{{ babySizeAnalogy.name }}</div>
          </div>
          <div class="progress-details">
            <h1 class="current-weeks">第 {{ record.currentWeek }} 周 <span class="days">+{{ record.currentDay }} 天</span></h1>
            <p class="due-countdown">距离预产期还有 <strong>{{ dueDays }}</strong> 天</p>
            <div class="trimester-badge">{{ currentTrimesterName }}</div>
          </div>
        </div>
        <div class="hero-stats">
          <div class="h-stat-item">
            <span class="h-stat-val">{{ pregnancyProgress.toFixed(1) }}%</span>
            <span class="h-stat-lab">总进度</span>
          </div>
          <div class="h-stat-item">
            <span class="h-stat-val">{{ record.currentWeek }}</span>
            <span class="h-stat-lab">已打败全国 {{ beatingUsers }}% 准妈妈</span>
          </div>
        </div>
      </div>

      <el-row :gutter="24" class="main-content">
        <!-- 左侧：阶段任务与记录 -->
        <el-col :span="16" :xs="24">
          <!-- 孕期里程碑 -->
          <div class="card milestone-card animate-slide-up">
            <div class="card-header">
              <span class="card-title"><SheIcon name="award" :size="18"/> 孕期里程碑</span>
              <span class="card-subtitle">记录每一个关键时刻</span>
            </div>
            <div class="milestone-steps">
              <div 
                v-for="m in milestones" 
                :key="m.title" 
                class="m-step" 
                :class="{ completed: m.week <= record.currentWeek }"
              >
                <div class="m-point"></div>
                <div class="m-info">
                  <div class="m-week">第 {{ m.week }} 周</div>
                  <div class="m-title">{{ m.title }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 每日建议 -->
          <div class="card advice-card animate-slide-up" style="animation-delay: 0.1s">
            <div class="card-header">
              <span class="card-title"><SheIcon name="discover" :size="18"/> 本周小贴士</span>
            </div>
            <div class="advice-content">
              <div class="advice-item" v-for="tip in weeklyTips" :key="tip.title">
                <div class="advice-icon">{{ tip.icon }}</div>
                <div class="advice-text">
                  <div class="at-title">{{ tip.title }}</div>
                  <div class="at-desc">{{ tip.desc }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 孕期日记/随手记 -->
          <div class="card diary-card animate-slide-up" style="animation-delay: 0.2s">
            <div class="card-header">
              <span class="card-title"><SheIcon name="journal" :size="18"/> 孕期随手记</span>
              <el-button type="primary" link @click="showAddDiary = true">写日记</el-button>
            </div>
            <div class="diary-list" v-if="diaries.length">
              <div v-for="d in diaries" :key="d.id" class="diary-item">
                <div class="d-date">{{ d.recordDate }}</div>
                <div class="d-content">{{ d.notes }}</div>
                <div class="d-meta" v-if="d.weight">体重: {{ d.weight }}kg · 心情: {{ d.mood || '正常' }}</div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>记录下今天的感受吧...</p>
            </div>
          </div>
        </el-col>

        <!-- 右侧：实用工具 -->
        <el-col :span="8" :xs="24">
          <!-- 出生记录 -->
          <div class="card birth-action-card animate-slide-up" style="animation-delay: 0.3s">
            <div class="card-icon">🎊</div>
            <h3>宝宝出生了吗？</h3>
            <p>点击记录这一神圣时刻，开启妈妈模式</p>
            <el-button type="success" size="large" round @click="showBabyDialog = true">宝宝报到</el-button>
          </div>

          <!-- 推荐知识 -->
          <div class="card knowledge-recommend animate-slide-up" style="animation-delay: 0.4s">
            <div class="card-header">
              <span class="card-title"><SheIcon name="book" :size="18"/> 本阶段必读</span>
            </div>
            <div class="rec-list">
              <div v-for="a in recommendedArticles" :key="a.id" class="rec-item" @click="viewArticle(a)">
                <el-image :src="a.coverImage" fit="cover" class="rec-img" />
                <div class="rec-info">
                  <div class="rec-title">{{ a.title }}</div>
                  <div class="rec-views"><el-icon><View /></el-icon> {{ a.viewCount }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 未创建记录状态 -->
    <div v-else class="pregnancy-empty-view animate-fade-in">
      <div class="empty-hero">
        <div class="hero-icon"><SheIcon name="pregnancy" :size="31"/></div>
        <h1>开启您的孕期记录</h1>
        <p>让 SheWell 陪伴您度过人生中最重要的 280 天</p>
      </div>
      
      <div class="setup-card animate-slide-up">
        <el-form :model="pregForm" label-position="top">
          <el-form-item label="末次月经开始日期" required>
            <el-date-picker 
              v-model="pregForm.lastPeriodStart" 
              type="date" 
              placeholder="选择日期"
              style="width: 100%"
              size="large"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <div class="form-actions">
            <el-button type="primary" size="large" round @click="createRecord" :loading="creating">
              立即开启孕期管理
            </el-button>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 宝宝出生弹窗 -->
    <el-dialog v-model="showBabyDialog" title="🎉 欢迎宝宝降临" width="500px" align-center class="birth-dialog">
      <el-form :model="babyForm" label-width="90px">
        <el-form-item label="宝宝姓名">
          <el-input v-model="babyForm.name" placeholder="取个好听的名字吧" />
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="babyForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="宝宝性别">
          <el-radio-group v-model="babyForm.gender">
            <el-radio label="male">👦 帅气男宝</el-radio>
            <el-radio label="female">👧 漂亮女宝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBabyDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmBabyBorn">确认记录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import { getPregnancyRecord, addPregnancyRecord, babyBorn, getArticles } from '@/api'
import dayjs from 'dayjs'

const record = ref<any>(null)
const creating = ref(false)
const showBabyDialog = ref(false)
const showAddDiary = ref(false)
const pregForm = ref({ lastPeriodStart: '' })
const babyForm = ref({ name: '', birthDate: dayjs().format('YYYY-MM-DD'), gender: 'male', deliveryType: 'natural' })
const diaries = ref<any[]>([])
const recommendedArticles = ref<any[]>([])

const pregnancyProgress = computed(() => {
  if (!record.value) return 0
  const totalDays = 280
  const currentDays = (record.value.currentWeek * 7) + (record.value.currentDay || 0)
  return Math.min(100, (currentDays / totalDays) * 100)
})

const dueDays = computed(() => {
  if (!record.value?.dueDate) return 0
  const diff = dayjs(record.value.dueDate).diff(dayjs(), 'day')
  return Math.max(0, diff)
})

const currentTrimesterName = computed(() => {
  const w = record.value?.currentWeek || 0
  if (w <= 12) return '孕早期 · 细胞萌发期'
  if (w <= 27) return '孕中期 · 平稳成长期'
  return '孕晚期 · 冲刺待产期'
})

const currentTrimesterColor = computed(() => {
  const w = record.value?.currentWeek || 0
  if (w <= 12) return 'linear-gradient(135deg, #FF9A9E 0%, #FAD0C4 100%)'
  if (w <= 27) return 'linear-gradient(135deg, #A18CD1 0%, #FBC2EB 100%)'
  return 'linear-gradient(135deg, #84FAB0 0%, #8FD3F4 100%)'
})

const babySizeAnalogy = computed(() => {
  const w = record.value?.currentWeek || 0
  if (w <= 4) return { name: '罂粟籽', icon: '🌱' }
  if (w <= 8) return { name: '蓝莓', icon: '🫐' }
  if (w <= 12) return { name: '青柠', icon: '🍋' }
  if (w <= 16) return { name: '鳄梨', icon: '🥑' }
  if (w <= 24) return { name: '玉米', icon: '🌽' }
  if (w <= 32) return { name: '椰子', icon: '🥥' }
  return { name: '西瓜', icon: '🍉' }
})

const beatingUsers = computed(() => 20 + (record.value?.currentWeek || 0) * 2)

const milestones = [
  { week: 4, title: '着床与发现' },
  { week: 8, title: '初闻心跳' },
  { week: 12, title: 'NT 筛查' },
  { week: 20, title: '排畸大畸形' },
  { week: 28, title: '糖耐测试' },
  { week: 36, title: '胎位入盆' }
]

const weeklyTips = [
  { icon: '🥦', title: '营养均衡', desc: '补充叶酸和复合维生素，多吃绿叶蔬菜。' },
  { icon: '😴', title: '充足睡眠', desc: '保证每天 8 小时高质量睡眠，中午小睡 30 分钟。' },
  { icon: '🧘', title: '适度运动', desc: '建议尝试孕妇瑜伽或饭后散步，增强体力。' }
]

async function createRecord() {
  if (!pregForm.value.lastPeriodStart) return ElMessage.warning('请选择末次月经日期')
  creating.value = true
  try {
    await addPregnancyRecord({ lastPeriodStart: pregForm.value.lastPeriodStart })
    ElMessage.success('开启孕期记录之旅')
    await loadData()
  } finally {
    creating.value = false
  }
}

async function confirmBabyBorn() {
  try {
    await babyBorn(babyForm.value)
    ElMessage.success('恭喜！已切换至妈妈模式')
    showBabyDialog.value = false
    window.location.reload()
  } catch {}
}

async function loadData() {
  try {
    const res = await getPregnancyRecord()
    record.value = res?.data
    if (res?.data) {
      // 记录存在，加载相关内容
      const artRes = await getArticles({ page: 1, size: 4, keyword: '怀孕' })
      recommendedArticles.value = artRes?.data?.records || []
    }
  } catch {}
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.pregnancy-page { @include page-container; max-width: 1200px; margin: 0 auto; }

// --------------------------------------------
// Active View - Hero
// --------------------------------------------
.pregnancy-hero {
  border-radius: $she-radius-2xl; padding: 60px 80px; color: #fff; margin-bottom: 32px; position: relative; overflow: hidden; display: flex; justify-content: space-between; align-items: center; box-shadow: $she-shadow-lg;
  
  .hero-main { display: flex; align-items: center; gap: 60px; }
  .baby-viz-box { text-align: center; .viz-icon { font-size: 80px; } .viz-label { font-size: 13px; margin-top: 10px; background: rgba(0,0,0,0.2); padding: 4px 12px; border-radius: 20px; } }
  .current-weeks { font-size: 48px; font-weight: 900; margin: 0; .days { font-size: 24px; opacity: 0.8; font-weight: 500; } }
  .due-countdown { font-size: 18px; margin: 10px 0 20px; strong { font-size: 28px; } }
  .trimester-badge { display: inline-block; padding: 6px 16px; background: rgba(255,255,255,0.2); border-radius: 40px; font-size: 14px; font-weight: 700; backdrop-filter: blur(10px); }
  
  .hero-stats { display: flex; gap: 40px; .h-stat-item { text-align: center; .h-stat-val { display: block; font-size: 32px; font-weight: 800; } .h-stat-lab { font-size: 12px; opacity: 0.7; } } }
}

// --------------------------------------------
// 里程碑
// --------------------------------------------
.milestone-steps { display: flex; justify-content: space-between; margin: 20px 0; position: relative; padding: 20px 0; &::before { content: ''; position: absolute; top: 38px; left: 0; right: 0; height: 4px; background: #EADDD8; z-index: 1; } }
.m-step {
  flex: 1; text-align: center; position: relative; z-index: 2;
  .m-point { width: 16px; height: 16px; background: #fff; border: 4px solid #EADDD8; border-radius: 50%; margin: 0 auto 12px; transition: all 0.3s; }
  .m-week { font-size: 12px; color: #999; margin-bottom: 4px; }
  .m-title { font-size: 13px; font-weight: 600; color: #666; }
  
  &.completed { .m-point { border-color: $she-success; background: $she-success; box-shadow: 0 0 10px rgba($she-success, 0.4); } .m-week { color: $she-success; } .m-title { color: $she-title; } }
}

// --------------------------------------------
// 其他卡片
// --------------------------------------------
.advice-content { display: flex; flex-direction: column; gap: 20px; }
.advice-item {
  display: flex; gap: 16px; align-items: flex-start;
  .advice-icon { width: 44px; height: 44px; background: #f8f9fb; border-radius: 12px; @include flex-center; font-size: 24px; }
  .at-title { font-size: 15px; font-weight: 700; color: $she-title; margin-bottom: 4px; }
  .at-desc { font-size: 13px; color: $she-muted; line-height: 1.6; }
}

.birth-action-card { text-align: center; padding: 40px; background: linear-gradient(135deg, #FFF9C4 0%, #FFF59D 100%); .card-icon { font-size: 48px; margin-bottom: 16px; } h3 { margin-bottom: 10px; } p { font-size: 14px; color: #8a6d3b; margin-bottom: 24px; } }

.rec-list { display: flex; flex-direction: column; gap: 16px; }
.rec-item {
  display: flex; gap: 12px; cursor: pointer; transition: all 0.2s;
  &:hover { .rec-title { color: $she-primary; } }
  .rec-img { width: 80px; height: 60px; border-radius: 8px; flex-shrink: 0; }
  .rec-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; .rec-title { font-size: 14px; font-weight: 600; @include text-ellipsis(2); line-height: 1.4; } .rec-views { font-size: 11px; color: #999; } }
}

// --------------------------------------------
// Empty View
// --------------------------------------------
.pregnancy-empty-view { text-align: center; padding: 100px 0; .empty-hero { margin-bottom: 60px; .hero-icon { font-size: 100px; margin-bottom: 24px; } h1 { font-size: 32px; font-weight: 800; color: $she-title; } p { color: $she-muted; font-size: 18px; } } .setup-card { max-width: 500px; margin: 0 auto; background: #fff; padding: 40px; border-radius: 24px; box-shadow: $she-shadow-lg; .form-actions { margin-top: 24px; } } }

@keyframes float { 0% { transform: translateY(0); } 50% { transform: translateY(-10px); } 100% { transform: translateY(0); } }
.animate-float { animation: float 3s infinite ease-in-out; }
.animate-fade-in { @include fade-in; }
.animate-slide-up { @include slide-up; opacity: 0; }
</style>
