<template>
  <div class="dashboard" v-loading="loading">
    <header class="dash-header"><div><h1>运营数据概览</h1><p>聚焦平台用户、内容运营与待办处理。</p></div><el-button type="primary" @click="refreshData"><SheIcon name="refresh"/>刷新数据</el-button></header>
    <div v-if="dashboardError||trendError" class="notice">部分运营数据暂不可用，请重新加载。</div>
    <div class="stat-grid"><section v-for="m in metrics" :key="m.label" class="stat-card"><div><span>{{m.label}}</span><span class="tile"><SheIcon :name="m.icon" :size="23"/></span></div><strong>{{m.value}}</strong><small>{{m.detail}}</small></section></div>
    <div class="main-grid">
      <section class="card"><div class="card-head"><div><h2><SheIcon name="chart"/>用户新增趋势</h2><p>按接口返回的每日新增用户数展示</p></div><el-radio-group v-model="trendDays" size="small" @change="loadTrend"><el-radio-button :label="7">7天</el-radio-button><el-radio-button :label="14">14天</el-radio-button><el-radio-button :label="30">30天</el-radio-button></el-radio-group></div><div ref="chartEl" class="chart-view"/><el-empty v-if="!hasTrend" description="暂无趋势数据" :image-size="58"/></section>
      <section class="card"><div class="card-head"><h2><SheIcon name="book"/>内容分布</h2></div><el-table :data="contentRows" size="small" empty-text="暂无统计"><el-table-column prop="type" label="内容类型" min-width="120"><template #default="{row}"><div class="type-cell"><SheIcon :name="row.icon" :size="17"/>{{row.type}}</div></template></el-table-column><el-table-column prop="total" label="总计" align="right"/><el-table-column prop="today" label="今日" align="right"/></el-table><p class="hint"><SheIcon name="shield" :size="16"/> 系统状态须由真实监控接口提供。</p></section>
    </div>
    <section class="card pending"><div class="card-head"><div><h2><SheIcon name="bell"/>待审核 / 处理事项</h2><p>按当前接口提供的待办数量处理</p></div></div><div class="queue"><button class="queue-item" v-for="q in pendingItems" :key="q.path" @click="router.push(q.path)"><span class="tile"><SheIcon :name="q.icon" :size="23"/></span><div><b>{{q.label}}</b><small>{{q.value==='—'?'未接入计数，查看列表':'查看对应列表'}}</small></div><strong>{{q.value}}</strong><SheIcon name="chevron" :size="18"/></button></div></section>
  </div>
</template>
<script setup>
import {computed,nextTick,onMounted,onBeforeUnmount,ref} from 'vue'
import {useRouter} from 'vue-router'
import * as echarts from 'echarts'
import {getDashboardStats,getTrendStats} from '@/api'
const router=useRouter(),stats=ref(null),loading=ref(false),dashboardError=ref(false),trendError=ref(false)
const chartEl=ref(null),hasTrend=ref(false),trendDays=ref(7)
let chart,observer,requestId=0
const show=v=>v==null?'—':v
const metrics=computed(()=>[
 {label:'累计用户',value:show(stats.value?.users?.total),detail:stats.value?.users?.today==null?'暂无新增统计':'今日新增 '+stats.value.users.today,icon:'users'},
 {label:'社区动态',value:show(stats.value?.content?.posts?.total),detail:stats.value?.content?.posts?.today==null?'暂无今日统计':'今日新增 '+stats.value.content.posts.today,icon:'community'},
 {label:'知识文章',value:show(stats.value?.content?.articles?.total),detail:stats.value?.content?.articles?.today==null?'暂无今日统计':'今日新增 '+stats.value.content.articles.today,icon:'book'},
 {label:'今日打卡',value:show(stats.value?.checkin?.today),detail:'当日记录数量',icon:'checkin'}
])
const contentRows=computed(()=>[
 {type:'社区帖子',icon:'community',total:show(stats.value?.content?.posts?.total),today:show(stats.value?.content?.posts?.today)},
 {type:'知识文章',icon:'book',total:show(stats.value?.content?.articles?.total),today:show(stats.value?.content?.articles?.today)},
 {type:'问答数据',icon:'question',total:show(stats.value?.content?.questions?.total),today:show(stats.value?.content?.questions?.today)}
])
const pendingItems=computed(()=>[
 {label:'专家申请',icon:'expert',value:show(stats.value?.pending?.experts),path:'/expert'},
 {label:'问答待回复',icon:'question',value:show(stats.value?.pending?.questions),path:'/question'},
 {label:'帖子待审核',icon:'community',value:show(stats.value?.pending?.posts),path:'/community'}
])
function responseData(r){if(r?.success===false)throw Error('数据读取失败');return r?.data??null}
async function loadDashboard(){dashboardError.value=false;try{stats.value=responseData(await getDashboardStats());if(!stats.value)dashboardError.value=true}catch{dashboardError.value=true;stats.value=null}}
async function loadTrend(){
 const id=++requestId;trendError.value=false
 try{
  const data=responseData(await getTrendStats(trendDays.value));if(id!==requestId)return
  const rows=Array.isArray(data?.userTrend)?data.userTrend:[];hasTrend.value=rows.length>0
  await nextTick();if(id!==requestId||!chartEl.value)return
  if(!hasTrend.value){chart?.clear();return}
  chart=chart||echarts.init(chartEl.value)
  chart.setOption({tooltip:{trigger:'axis'},grid:{top:16,left:10,right:15,bottom:12,containLabel:true},xAxis:{type:'category',data:rows.map(i=>String(i.date||'').slice(5)),axisLine:{lineStyle:{color:'#EADDD8'}},axisLabel:{color:'#75686D'}},yAxis:{type:'value',splitLine:{lineStyle:{color:'#EADDD8',type:'dashed'}}},series:[{name:'新增用户',data:rows.map(i=>i.count??null),type:'line',showSymbol:true,symbolSize:6,color:'#A64D65',lineStyle:{width:2},areaStyle:{color:'rgba(166,77,101,.14)'}}]},true)
  if(!observer){observer=new ResizeObserver(()=>chart?.resize());observer.observe(chartEl.value)}
 }catch{if(id!==requestId)return;trendError.value=true;hasTrend.value=false;chart?.clear()}
}
async function refreshData(){loading.value=true;await Promise.allSettled([loadDashboard(),loadTrend()]);loading.value=false}
onMounted(refreshData);onBeforeUnmount(()=>{requestId++;observer?.disconnect();chart?.dispose()})
</script>
<style scoped>
.dashboard{padding:24px 26px 34px;max-width:1500px;margin:auto;color:var(--sw-text);font-size:14px}.dash-header{display:flex;align-items:flex-end;justify-content:space-between;gap:12px;margin-bottom:20px}.dash-header h1{font-size:28px;font-weight:760;letter-spacing:-.6px;margin:0 0 5px}.dash-header p,.card-head p{color:var(--sw-muted);font-size:12px;margin:4px 0 0}.stat-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:13px;margin-bottom:17px}.stat-card,.card{background:var(--sw-panel);border:1px solid var(--sw-border);border-radius:18px;padding:17px;min-width:0}.stat-card>div{display:flex;align-items:center;justify-content:space-between;color:var(--sw-muted);font-size:12px;gap:5px}.tile{width:41px;height:41px;border-radius:11px;background:var(--sw-tint);color:#A64D65;display:grid;place-items:center;flex:none}.stat-card strong{display:block;font-size:30px;margin:8px 0 4px;letter-spacing:-.6px}.stat-card small{color:var(--sw-muted);font-size:11px}.main-grid{display:grid;grid-template-columns:minmax(0,1.6fr) minmax(0,1fr);gap:16px}.card-head{display:flex;justify-content:space-between;align-items:center;gap:10px;margin-bottom:14px}.card-head h2{font-size:17px;font-weight:720;display:flex;align-items:center;gap:8px;margin:0}.card-head h2 .she-icon,.type-cell .she-icon,.hint .she-icon{color:#A64D65}.chart-view{height:230px;min-width:0}.chart-view:has(+.el-empty){height:85px}.type-cell{display:flex;align-items:center;gap:8px}.hint{display:flex;align-items:center;gap:6px;color:var(--sw-muted);font-size:11px;margin-top:15px}.pending{margin-top:16px}.queue{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}.queue-item{min-width:0;padding:13px;border-radius:12px;border:1px solid var(--sw-border);background:var(--sw-bg);display:flex;align-items:center;gap:10px;cursor:pointer;text-align:left;color:var(--sw-text);font:inherit}.queue-item>div{flex:1;min-width:0}.queue-item b{font-size:13px;display:block}.queue-item small{display:block;color:var(--sw-muted);font-size:10px;margin-top:4px}.queue-item strong{font-size:21px;color:#A64D65}.notice{border-radius:10px;background:#F4E9DD;color:#865B37;font-size:12px;padding:10px;margin-bottom:13px}
@media(max-width:1050px){.main-grid{grid-template-columns:1fr}.stat-grid{grid-template-columns:repeat(2,minmax(0,1fr))}.queue{grid-template-columns:1fr}}@media(max-width:600px){.dashboard{padding:14px}.dash-header h1{font-size:22px}.stat-card,.card{padding:12px}.stat-card strong{font-size:23px}.card-head{flex-wrap:wrap}}
</style>
