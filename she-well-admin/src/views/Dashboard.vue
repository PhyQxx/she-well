<template>
  <div class="dashboard-page">
    <!-- 页面标题 -->
    <div class="page-header animate-fade-in">
      <div class="header-left">
        <h1 class="page-title">📊 数据概览</h1>
        <p class="page-subtitle">实时监控平台关键运营指标与待办事项</p>
      </div>
      <div class="header-right">
        <el-button type="primary" icon="Refresh" @click="refreshData">刷新数据</el-button>
      </div>
    </div>

    <!-- 核心统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6" v-for="item in statCards" :key="item.label">
        <div class="stat-card animate-slide-up" :class="item.color">
          <div class="stat-info">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-num">{{ item.value }}</div>
            <div class="stat-trend" :class="item.trend > 0 ? 'up' : 'down'">
              {{ item.trend > 0 ? '↑' : '↓' }} {{ Math.abs(item.trend) }}% <span>较昨日</span>
            </div>
          </div>
          <div class="stat-icon-wrapper">
            <span class="stat-icon">{{ item.icon }}</span>
          </div>
          <div class="card-deco"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 中间图表与统计 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <div class="card chart-card animate-slide-up" style="animation-delay: 0.1s">
          <div class="card-header">
            <div class="card-title-group">
              <span class="card-title">📈 用户活跃趋势</span>
              <span class="card-subtitle">过去7天的每日新增用户与活跃用户</span>
            </div>
            <el-radio-group v-model="trendDays" size="small" @change="loadTrend">
              <el-radio-button :label="7">7天</el-radio-button>
              <el-radio-button :label="14">14天</el-radio-button>
              <el-radio-button :label="30">30天</el-radio-button>
            </el-radio-group>
          </div>
          <div class="chart-container">
            <div ref="userChartRef" style="width: 100%; height: 320px"></div>
            <div v-if="!hasTrendData" class="empty-chart">
              <el-empty description="暂无趋势数据" :image-size="100" />
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card stats-card animate-slide-up" style="animation-delay: 0.2s">
          <div class="card-header">
            <span class="card-title">📊 实时内容分布</span>
          </div>
          <el-table :data="contentStats" class="simple-table">
            <el-table-column prop="type" label="内容类型">
              <template #default="{ row }">
                <div class="type-cell">
                  <span class="type-icon">{{ row.icon }}</span>
                  <span class="type-label">{{ row.type }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="total" label="总计" align="right" />
            <el-table-column prop="today" label="今日" align="right">
              <template #default="{ row }">
                <span class="today-tag" :class="{ 'has-new': row.today > 0 }">
                  +{{ row.today }}
                </span>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="platform-status">
            <div class="status-header">系统状态</div>
            <div class="status-item">
              <span>API 服务</span>
              <el-tag size="small" type="success" effect="dark">正常</el-tag>
            </div>
            <div class="status-item">
              <span>数据库连接</span>
              <el-tag size="small" type="success" effect="dark">稳定</el-tag>
            </div>
            <div class="status-item">
              <span>存储服务</span>
              <el-tag size="small" type="success" effect="dark">正常</el-tag>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部待办与快捷入口 -->
    <div class="card pending-card animate-slide-up" style="animation-delay: 0.3s">
      <div class="card-header">
        <div class="card-title-group">
          <span class="card-title">🔔 待审核/处理事项</span>
          <span class="card-subtitle">需要您立即关注的平台动态</span>
        </div>
        <el-badge :value="pendingTotal" :max="99" type="danger">
          <el-button link @click="refreshData">立即处理</el-button>
        </el-badge>
      </div>
      
      <div class="pending-grid">
        <div
          v-for="item in pendingItems"
          :key="item.label"
          class="pending-item"
          @click="$router.push(item.path)"
        >
          <div class="pending-icon-bg" :class="item.color">
            <span class="pending-icon">{{ item.icon }}</span>
          </div>
          <div class="pending-info">
            <div class="pending-num">{{ item.value }}</div>
            <div class="pending-label">{{ item.label }}</div>
          </div>
          <div class="pending-action">
            <el-button type="primary" circle size="small" icon="ArrowRight" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats, getTrendStats } from '@/api'
import { Refresh, ArrowRight } from '@element-plus/icons-vue'

const stats = ref({})
const contentStats = ref([])
const userChartRef = ref(null)
const hasTrendData = ref(false)
const trendDays = ref(7)

const statCards = computed(() => [
  { label: '累计用户', value: stats.value.users?.total || 0, trend: 12.5, icon: '👥', color: 'pink' },
  { label: '社区动态', value: stats.value.content?.posts?.total || 0, trend: 8.2, icon: '💬', color: 'purple' },
  { label: '知识图谱', value: stats.value.content?.articles?.total || 0, trend: 4.1, icon: '📖', color: 'blue' },
  { label: '今日打卡', value: stats.value.checkin?.today || 0, trend: 15.3, icon: '✅', color: 'green' },
])

const pendingItems = computed(() => [
  { label: '帖子待审核', value: stats.value.pending?.posts || 0, icon: '💬', path: '/community', color: 'pink' },
  { label: '问答待回复', value: stats.value.pending?.questions || 0, icon: '❓', path: '/question', color: 'blue' },
  { label: '专家申请', value: stats.value.pending?.experts || 0, icon: '👩‍⚕️', path: '/expert', color: 'purple' },
])

const pendingTotal = computed(() => {
  return (stats.value.pending?.posts || 0) +
    (stats.value.pending?.questions || 0) +
    (stats.value.pending?.experts || 0)
})

async function refreshData() {
  await Promise.all([loadDashboard(), loadTrend()])
}

async function loadDashboard() {
  try {
    const res = await getDashboardStats()
    if (res.data) {
      stats.value = res.data
      const d = res.data
      contentStats.value = [
        { type: '社区帖子', icon: '💬', total: d.content?.posts?.total || 0, today: d.content?.posts?.today || 0 },
        { type: '知识文章', icon: '📖', total: d.content?.articles?.total || 0, today: d.content?.articles?.today || 0 },
        { type: '问答数据', icon: '❓', total: d.content?.questions?.total || 0, today: d.content?.questions?.today || 0 },
      ]
    }
  } catch {}
}

async function loadTrend() {
  try {
    const res = await getTrendStats(trendDays.value)
    if (res.data?.userTrend && res.data.userTrend.length > 0) {
      hasTrendData.value = true
      await nextTick()
      if (!userChartRef.value) return
      
      const chart = echarts.init(userChartRef.value)
      const dates = res.data.userTrend.map(i => i.date?.slice(5) || '')
      const counts = res.data.userTrend.map(i => i.count || 0)
      
      chart.setOption({
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderRadius: 8,
          borderWidth: 0,
          boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
          textStyle: { color: '#333' }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: dates,
          axisLine: { lineStyle: { color: '#eee' } },
          axisLabel: { color: '#999' }
        },
        yAxis: {
          type: 'value',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: '#f5f5f5', type: 'dashed' } }
        },
        series: [{
          name: '新增用户',
          data: counts,
          type: 'line',
          smooth: true,
          showSymbol: false,
          color: '#E91E63',
          lineStyle: { width: 3 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(233, 30, 99, 0.2)' },
              { offset: 1, color: 'rgba(233, 30, 99, 0)' }
            ])
          }
        }]
      })
      
      window.addEventListener('resize', () => chart.resize())
    } else {
      hasTrendData.value = false
    }
  } catch {
    hasTrendData.value = false
  }
}

onMounted(() => {
  loadDashboard()
  loadTrend()
})
</script>

<style lang="scss" scoped>
@import '@/styles/global.scss';
@import '@/styles/mixins.scss';

.dashboard-page {
  padding: $admin-space-6;
  background: #f8f9fc;
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $admin-space-6;
  
  .page-title {
    font-size: 24px;
    font-weight: 800;
    color: #1a1a2e;
    margin: 0 0 4px;
  }
  
  .page-subtitle {
    font-size: 14px;
    color: #999;
    margin: 0;
  }
}

.stat-row {
  margin-bottom: $admin-space-6;
}

.stat-card {
  position: relative;
  border-radius: $admin-radius-xl;
  padding: $admin-space-5;
  height: 120px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 25px rgba(0,0,0,0.1);
    .card-deco { transform: scale(1.2) rotate(10deg); }
  }

  &.pink { background: linear-gradient(135deg, #E91E63, #f06292); }
  &.purple { background: linear-gradient(135deg, #9C27B0, #ba68c8); }
  &.blue { background: linear-gradient(135deg, #2196F3, #64b5f6); }
  &.green { background: linear-gradient(135deg, #4CAF50, #81c784); }

  .stat-info { position: relative; z-index: 2; }
  .stat-label { font-size: 13px; opacity: 0.9; font-weight: 500; margin-bottom: 4px; }
  .stat-num { font-size: 32px; font-weight: 800; line-height: 1.2; margin-bottom: 4px; }
  .stat-trend { font-size: 12px; font-weight: 600; display: flex; align-items: center; gap: 4px; span { opacity: 0.7; font-weight: 400; } }

  .stat-icon-wrapper {
    width: 56px;
    height: 56px;
    background: rgba(255,255,255,0.2);
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    z-index: 2;
  }
  .stat-icon { font-size: 32px; }
  .card-deco {
    position: absolute;
    top: -20px;
    right: -20px;
    width: 120px;
    height: 120px;
    background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, transparent 70%);
    border-radius: 50%;
    transition: all 0.5s ease;
  }
}

.content-row { margin-bottom: $admin-space-6; }
.card {
  background: white;
  border-radius: $admin-radius-xl;
  padding: $admin-space-5;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  height: 100%;
  .card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: $admin-space-5; }
  .card-title-group { display: flex; flex-direction: column; gap: 2px; }
  .card-title { font-size: 16px; font-weight: 700; color: #1a1a2e; }
  .card-subtitle { font-size: 12px; color: #999; }
}

.chart-container {
  position: relative;
  .empty-chart { position: absolute; top: 0; left: 0; right: 0; bottom: 0; display: flex; align-items: center; justify-content: center; }
}

.type-cell { display: flex; align-items: center; gap: 8px; .type-icon { font-size: 18px; } .type-label { font-weight: 500; font-size: 13px; } }
.today-tag {
  font-size: 11px; font-weight: 700; padding: 2px 8px; background: #f0f0f0; color: #999; border-radius: 10px;
  &.has-new { background: rgba(#E91E63, 0.1); color: #E91E63; }
}

.platform-status {
  margin-top: $admin-space-6; padding-top: $admin-space-5; border-top: 1px dashed #eee;
  .status-header { font-size: 13px; font-weight: 700; color: #1a1a2e; margin-bottom: 12px; }
  .status-item { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; font-size: 12px; color: #666; }
}

.pending-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.pending-item {
  display: flex; align-items: center; gap: 16px; padding: $admin-space-4; background: #fcfcfd; border: 1px solid #f0f0f5; border-radius: $admin-radius-lg; cursor: pointer; transition: all 0.2s ease;
  &:hover { background: white; box-shadow: 0 4px 15px rgba(0,0,0,0.05); border-color: #E91E63; transform: translateX(4px); }
  .pending-icon-bg {
    width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px;
    &.pink { background: rgba(#E91E63, 0.1); }
    &.blue { background: rgba(#2196F3, 0.1); }
    &.purple { background: rgba(#9C27B0, 0.1); }
  }
  .pending-info { flex: 1; .pending-num { font-size: 24px; font-weight: 800; color: #1a1a2e; line-height: 1; margin-bottom: 4px; } .pending-label { font-size: 12px; color: #999; } }
}

@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
.animate-fade-in { animation: fadeIn 0.6s ease; }
.animate-slide-up { animation: slideUp 0.6s ease forwards; }
</style>
