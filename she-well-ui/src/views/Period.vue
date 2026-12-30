<template>
  <div class="period-page">
    <!-- 顶部概览 & 快速操作 -->
    <div class="page-header animate-fade-in">
      <div class="header-left">
        <h1 class="page-title"><SheIcon name="period" :size="18"/> 经期健康管理</h1>
        <p class="page-subtitle">科学追踪周期，精准预测未来，守护您的每一天</p>
      </div>
      <div class="header-right">
        <el-button type="primary" size="large" round @click="showRecordDialog = true">
          <el-icon><Plus /></el-icon> 记录新周期
        </el-button>
      </div>
    </div>

    <el-row :gutter="24" class="main-content">
      <!-- 左侧：预测与数据可视化 -->
      <el-col :span="16">
        <!-- 预测看板 -->
        <div class="card prediction-banner animate-slide-up">
          <div class="card-header">
            <div class="header-info">
              <span class="card-title">🔮 智能预测看板</span>
              <span class="card-subtitle">基于 AI 算法的个性化周期预测</span>
            </div>
            <el-button link type="primary" @click="calculate">
              <el-icon><Refresh /></el-icon> 重新校准
            </el-button>
          </div>

          <div v-if="prediction" class="prediction-main">
            <div class="pred-highlight-box">
              <div class="highlight-item next-period">
                <div class="item-icon"><SheIcon name="calendar" :size="31"/></div>
                <div class="item-content">
                  <div class="label">预计下次经期</div>
                  <div class="value">{{ prediction.predictedStartDate || '--' }}</div>
                  <div class="status-tag" :class="daysUntilNext <= 3 ? 'danger' : 'safe'">
                    还有 {{ daysUntilNext }} 天
                  </div>
                </div>
              </div>
              <div class="highlight-item ovulation">
                <div class="item-icon"><SheIcon name="trying" :size="31"/></div>
                <div class="item-content">
                  <div class="label">预计排卵日</div>
                  <div class="value">{{ prediction.ovulationDate || '--' }}</div>
                  <div class="status-tag info">备孕黄金期</div>
                </div>
              </div>
            </div>
            
            <div class="fertile-window">
              <div class="window-label">
                <el-icon><Calendar /></el-icon> 易孕期窗口
              </div>
              <div class="window-range">
                <span class="date">{{ prediction.fertileStartDate || '--' }}</span>
                <span class="divider">至</span>
                <span class="date">{{ prediction.fertileEndDate || '--' }}</span>
              </div>
              <div class="window-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: '60%' }"></div>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-placeholder">
            <el-empty description="暂无预测数据，记录两次以上经期即可开启智能预测" :image-size="100" />
          </div>
        </div>

        <!-- 周期趋势图表 -->
        <div class="card chart-card animate-slide-up" style="animation-delay: 0.1s">
          <div class="card-header">
            <div class="header-info">
              <span class="card-title"><SheIcon name="chart" :size="18"/> 周期健康趋势</span>
              <span class="card-subtitle">周期长度与经期时长的波动分析</span>
            </div>
            <div class="chart-legend">
              <span class="legend-item"><i class="dot cycle"></i> 周期长度</span>
              <span class="legend-item"><i class="dot period"></i> 经期时长</span>
            </div>
          </div>
          <div class="chart-container">
            <div ref="chartRef" class="trend-chart"></div>
            <div v-if="records.length < 2" class="chart-overlay">
              <p>需要至少 2 条记录来生成趋势图</p>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧：统计与历史 -->
      <el-col :span="8">
        <!-- 核心统计 -->
        <div class="card stats-overview-card animate-slide-up" style="animation-delay: 0.2s">
          <div class="card-header">
            <span class="card-title"><SheIcon name="chart" :size="18"/> 核心统计</span>
          </div>
          <div class="stats-grid">
            <div class="stat-box">
              <div class="stat-val">{{ avgCycleLength || '--' }}</div>
              <div class="stat-lab">平均周期</div>
            </div>
            <div class="stat-box">
              <div class="stat-val">{{ avgPeriodLength || '--' }}</div>
              <div class="stat-lab">平均经期</div>
            </div>
            <div class="stat-box">
              <div class="stat-val">{{ records.length }}</div>
              <div class="stat-lab">总记录数</div>
            </div>
          </div>
          <div class="health-score" v-if="records.length > 0">
            <div class="score-header">
              <span>周期规律性</span>
              <span class="score-val">良好</span>
            </div>
            <el-progress :percentage="85" :show-text="false" color="#e91e63" />
          </div>
        </div>

        <!-- 历史记录列表 -->
        <div class="card history-card animate-slide-up" style="animation-delay: 0.3s">
          <div class="card-header">
            <span class="card-title">📜 历史记录</span>
            <el-button link type="primary">查看全部</el-button>
          </div>
          <div class="history-list">
            <div v-for="r in sortedRecords.slice(0, 5)" :key="r.id" class="history-item">
              <div class="item-date-box">
                <div class="month">{{ formatMonth(r.startDate) }}</div>
                <div class="day">{{ formatDay(r.startDate) }}</div>
              </div>
              <div class="item-info">
                <div class="duration">{{ r.duration }} 天 <el-tag size="small" :type="flowTagType(r.flowLevel)" effect="light">{{ flowLabels[r.flowLevel] }}</el-tag></div>
                <div class="range">{{ r.startDate }} ~ {{ r.endDate || '进行中' }}</div>
              </div>
              <el-dropdown trigger="click">
                <el-button link :icon="MoreFilled" />
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="delRecord(r)" style="color: #F56C6C">删除记录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <div v-if="records.length === 0" class="empty-list">
              <p>暂无历史记录</p>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 记录对话框 -->
    <el-dialog v-model="showRecordDialog" title="记录经期" width="480px" destroy-on-close align-center>
      <el-form :model="form" label-position="top">
        <el-form-item label="本次经期开始日期" required>
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="请选择开始日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期 (可选)">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            placeholder="若未结束可先不填"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="流量感知">
          <el-radio-group v-model="form.flowLevel" class="flow-radio-group">
            <el-radio-button v-for="l in flowOptions" :key="l.value" :label="l.value">{{ l.label }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showRecordDialog = false" round>取消</el-button>
          <el-button type="primary" @click="addRecord" round>确认保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, markRaw, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Calendar, MoreFilled } from '@element-plus/icons-vue'
import { getPeriodRecords, addPeriodRecord, deletePeriodRecord, getPrediction, calculatePrediction } from '@/api'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const showRecordDialog = ref(false)
const form = ref({ startDate: '', endDate: '', flowLevel: 3 })
const records = ref<any[]>([])
const prediction = ref<any>(null)
const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const flowLabels = ['', '极少', '少', '中', '多']
const flowOptions = [
  { value: 1, label: '极少' }, { value: 2, label: '少' },
  { value: 3, label: '中' }, { value: 4, label: '多' },
]
const flowTagType = (level: number) => ['', 'info', 'success', 'warning', 'danger'][level] || 'info'

const sortedRecords = computed(() => {
  return [...records.value].sort((a, b) => new Date(b.startDate).getTime() - new Date(a.startDate).getTime())
})

const daysUntilNext = computed(() => {
  if (!prediction.value?.predictedStartDate) return 0
  const next = dayjs(prediction.value.predictedStartDate)
  const diff = next.diff(dayjs(), 'day')
  return diff > 0 ? diff : 0
})

const avgCycleLength = computed(() => {
  if (records.value.length < 2) return null
  const r = [...records.value].sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime())
  let total = 0
  for (let i = 1; i < r.length; i++) {
    total += dayjs(r[i].startDate).diff(dayjs(r[i-1].startDate), 'day')
  }
  return Math.round(total / (r.length - 1))
})

const avgPeriodLength = computed(() => {
  if (records.value.length === 0) return null
  const total = records.value.reduce((sum, r) => sum + (r.duration || 0), 0)
  return Math.round(total / records.value.length)
})

function formatMonth(date: string) { return dayjs(date).format('MMM') }
function formatDay(date: string) { return dayjs(date).format('DD') }

function initChart() {
  if (!chartRef.value) return
  if (!chart) chart = markRaw(echarts.init(chartRef.value))

  const r = [...records.value].sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime())
  const dates = r.map(i => dayjs(i.startDate).format('MM-DD'))
  const periodData = r.map(i => i.duration || 0)
  const cycleData = r.map((i, idx) => idx > 0 ? dayjs(i.startDate).diff(dayjs(r[idx-1].startDate), 'day') : 0)

  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross', label: { backgroundColor: '#6a7985' } } },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '10%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: dates, axisLine: { lineStyle: { color: '#EEE' } }, axisLabel: { color: '#999' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#F5F5F5' } } },
    series: [
      { name: '周期长度', type: 'line', smooth: true, data: cycleData, color: '#9c27b0', areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(156, 39, 176, 0.1)' }, { offset: 1, color: 'transparent' }]) } },
      { name: '经期时长', type: 'line', smooth: true, data: periodData, color: '#e91e63', areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(233, 30, 99, 0.1)' }, { offset: 1, color: 'transparent' }]) } }
    ]
  }
  chart.setOption(option)
}

watch(records, () => nextTick(initChart), { deep: true })

async function addRecord() {
  if (!form.value.startDate) return ElMessage.warning('开始日期是必填项')
  try {
    await addPeriodRecord(form.value)
    ElMessage.success('已添加记录')
    showRecordDialog.value = false
    loadData()
  } catch {}
}

async function delRecord(row: any) {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消', confirmButtonClass: 'el-button--danger' })
    await deletePeriodRecord(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch {}
}

async function calculate() {
  try {
    const res: any = await calculatePrediction()
    prediction.value = res.data
    ElMessage.success('智能预测已更新')
  } catch {}
}

async function loadData() {
  try {
    const [r, p] = await Promise.all([getPeriodRecords(), getPrediction()])
    records.value = r?.data || []
    prediction.value = p?.data
    nextTick(initChart)
  } catch {}
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', () => chart?.resize())
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.period-page { @include page-container; max-width: 1200px; margin: 0 auto; }

// --------------------------------------------
// 页面头部
// --------------------------------------------
.page-header {
  @include flex-between;
  margin-bottom: $she-space-8;
  .page-title { font-size: 32px; font-weight: 800; color: $she-title; margin-bottom: 4px; }
  .page-subtitle { font-size: $she-font-size-sm; color: $she-muted; }
}

// --------------------------------------------
// 预测卡片增强
// --------------------------------------------
.prediction-banner {
  @include gradient-card($she-white, $she-white); // 使用白色底，内部填充
  background: #fff;
  margin-bottom: $she-space-6;
  border: 1px solid $she-border;

  .prediction-main {
    display: flex;
    flex-direction: column;
    gap: $she-space-6;
    margin-top: $she-space-4;
  }

  .pred-highlight-box {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: $she-space-4;
  }

  .highlight-item {
    display: flex;
    align-items: center;
    gap: $she-space-4;
    padding: $she-space-5;
    border-radius: $she-radius-xl;
    position: relative;
    overflow: hidden;

    &.next-period { background: linear-gradient(135deg, rgba($she-period, 0.05), rgba($she-period, 0.15)); }
    &.ovulation { background: linear-gradient(135deg, rgba($she-trying, 0.05), rgba($she-trying, 0.15)); }

    .item-icon { font-size: 40px; }
    .label { font-size: 12px; color: $she-muted; font-weight: 600; margin-bottom: 4px; }
    .value { font-size: 24px; font-weight: 800; color: $she-title; }
    
    .status-tag {
      display: inline-block; margin-top: 8px; padding: 2px 10px; border-radius: 20px; font-size: 11px; font-weight: 700;
      &.danger { background: $she-danger; color: #fff; }
      &.safe { background: $she-success; color: #fff; }
      &.info { background: $she-trying; color: #fff; }
    }
  }

  .fertile-window {
    background: $she-bg;
    padding: $she-space-4 $she-space-6;
    border-radius: $she-radius-lg;
    
    .window-label { font-size: 14px; font-weight: 700; color: $she-title; margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }
    .window-range {
      font-size: 20px; font-weight: 700; color: $she-trying; display: flex; align-items: center; gap: 12rpx;
      .divider { font-size: 14px; color: $she-muted; font-weight: 400; }
    }
    .window-progress {
      margin-top: 16px;
      .progress-bar { height: 6px; background: #eee; border-radius: 3px; overflow: hidden; }
      .progress-fill { height: 100%; background: $she-gradient-trying; }
    }
  }
}

// --------------------------------------------
// 图表增强
// --------------------------------------------
.chart-card {
  .chart-container { position: relative; height: 320px; }
  .trend-chart { height: 100%; width: 100%; }
  .chart-legend { display: flex; gap: 20px; }
  .legend-item {
    font-size: 12px; color: $she-muted; @include flex-center; gap: 6px;
    .dot { width: 8px; height: 8px; border-radius: 50%; }
    .dot.cycle { background: #896B9B; }
    .dot.period { background: #A64D65; }
  }
  .chart-overlay { position: absolute; inset: 0; background: rgba(255,255,255,0.7); @include flex-center; font-size: 14px; color: $she-muted; }
}

// --------------------------------------------
// 统计板块
// --------------------------------------------
.stats-overview-card {
  .stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-bottom: 24px; }
  .stat-box {
    text-align: center; padding: 16px 8px; background: $she-bg; border-radius: $she-radius-lg;
    .stat-val { font-size: 24px; font-weight: 800; color: $she-primary; line-height: 1.2; }
    .stat-lab { font-size: 11px; color: $she-muted; margin-top: 4px; }
  }
  .health-score {
    padding-top: 20px; border-top: 1px dashed $she-border;
    .score-header { @include flex-between; font-size: 13px; font-weight: 600; color: $she-sub; margin-bottom: 10px; .score-val { color: $she-success; } }
  }
}

// --------------------------------------------
// 历史记录
// --------------------------------------------
.history-card {
  .history-list { display: flex; flex-direction: column; gap: 16px; margin-top: 12px; }
  .history-item {
    display: flex; align-items: center; gap: 16px; padding: 12px; border-radius: $she-radius-lg; transition: all 0.2s;
    &:hover { background: $she-bg; }

    .item-date-box {
      width: 50px; height: 50px; background: $she-primary-bg; border-radius: 12px; @include flex-center; flex-direction: column;
      .month { font-size: 10px; text-transform: uppercase; color: $she-primary; font-weight: 700; }
      .day { font-size: 18px; font-weight: 800; color: $she-primary; line-height: 1; }
    }
    .item-info {
      flex: 1;
      .duration { font-size: 14px; font-weight: 700; color: $she-text; margin-bottom: 2px; }
      .range { font-size: 12px; color: $she-muted; }
    }
  }
  .empty-list { text-align: center; padding: 40px 0; color: $she-muted; font-size: 14px; }
}

// --------------------------------------------
// 弹窗表单
// --------------------------------------------
.flow-radio-group { width: 100%; :deep(.el-radio-button) { flex: 1; .el-radio-button__inner { width: 100%; border-radius: 0; } &:first-child .el-radio-button__inner { border-radius: 8px 0 0 8px; } &:last-child .el-radio-button__inner { border-radius: 0 8px 8px 0; } } }

.animate-fade-in { @include fade-in; }
.animate-slide-up { @include slide-up; opacity: 0; }
</style>
