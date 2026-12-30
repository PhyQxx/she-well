<template>
  <view class="warm-mobile">
    <view class="brand-header"><view class="brandmark"><SheIcon name="brand" :size="48" tone="white"/></view><view class="brand-text"><text class="brand-name">SheWell</text><text class="brand-sub">她好 · HEALTH</text></view><view class="brand-actions"><SheIcon name="shield" :size="38"/><view @click="goToAI"><SheIcon name="ai" :size="42"/></view></view></view>
    <view class="greeting"><text>今天，也照顾好自己</text><text class="sub">{{ todayLabel }}{{nickname?' · '+nickname:''}}</text></view>
    <view class="mode-tabs"><view v-for="m in modes" :key="m.key" class="mode-pill" :class="{on:currentMode===m.key}" @click="switchMode(m.key)"><SheIcon :name="m.icon" :size="29" :tone="currentMode===m.key?'white':'brand'"/><text>{{m.label}}</text></view></view>
    <view v-if="loading" class="loading-label">正在加载健康记录…</view>
    <view v-if="error" class="notice" @click="loadData">部分数据暂不可用 · 点击重试</view>
    <view v-if="currentMode==='period'||currentMode==='trying'" class="hero">
      <view class="hero-info"><text class="hero-label">{{currentMode==='period'?'当前周期 · 经期管理':'当前周期 · 备孕模式'}}</text><view class="hero-number"><text>{{cycleDay===null?'—':cycleDay}}</text><text class="number-unit" v-if="cycleDay!==null">天</text></view><text class="hero-sub">{{cycleDay===null?'尚无经期记录':'周期第 '+cycleDay+' 天'}}</text><text class="hero-sub">{{nextDate?'下次经期：预计 '+nextDate:'暂无下次经期预测'}}</text><button class="primary" @click="recordPeriodStart"><SheIcon name="plus" :size="30" tone="white"/>记录经期</button></view>
      <view class="cycle-ring" :style="ringStyle"><view class="ring-inner"><text>{{currentMode==='trying'?'预计排卵日':'距下次经期'}}</text><text class="ring-number">{{currentMode==='trying'?(ovulationDate||'—'):(daysUntilNext===null?'—':daysUntilNext)}}</text><text>{{currentMode==='trying'?'仅供参考':daysUntilNext===null?'暂无预测':'预计天数'}}</text></view></view>
    </view>
    <view v-else-if="currentMode==='pregnancy'" class="hero"><view class="hero-info"><text class="hero-label">当前模式 · 孕期</text><view class="hero-number"><text>{{pregWeek===null?'—':pregWeek}}</text><text class="number-unit" v-if="pregWeek!==null">周 {{pregDay}}天</text></view><text class="hero-sub">{{edd?'预产期：'+edd:'尚无孕期记录'}}</text><button class="primary" @click="toPregnancy"><SheIcon name="journal" :size="30" tone="white"/>怀孕日记</button></view><SheIcon name="pregnancy" :size="150"/></view>
    <view v-else class="hero"><view class="hero-info"><text class="hero-label">当前模式 · 妈妈</text><view class="hero-number"><text>{{babies.length}}</text><text class="number-unit">个宝宝档案</text></view><text class="hero-sub">记录宝宝成长点滴</text><button class="primary" @click="toAddBaby"><SheIcon name="baby" :size="30" tone="white"/>宝宝成长</button></view><SheIcon name="baby" :size="150"/></view>
    <view v-if="currentMode==='nursing'&&babies.length" class="panel"><text class="panel-title">宝宝档案</text><view v-for="b in babies" :key="b.id" class="record-row"><view class="tile"><SheIcon name="baby" :size="34"/></view><view class="row-text"><text>{{b.name}}</text><text class="row-sub">{{babyAge(b.birthDate)}}</text></view><SheIcon name="chevron" :size="28"/></view></view>
    <view class="panel"><view class="panel-head"><text class="panel-title"><SheIcon name="plus" :size="31"/>健康记录</text></view><view class="quick-grid"><view v-for="q in quickActions" :key="q.label" class="quick" @click="q.action"><view class="tile"><SheIcon :name="q.icon" :size="43"/></view><text>{{q.label}}</text></view></view></view>
    <view class="panel"><view class="panel-head"><text class="panel-title"><SheIcon name="checkin" :size="31"/>今日打卡</text><text class="link" @click="toCheckin">查看全部 ›</text></view><text class="panel-note">{{habitsLoaded&&checkinsLoaded?'已完成 '+completedCount+' / '+habits.length+' 项 · 自定义习惯':'今日记录暂不可用'}}</text><view v-if="habitsLoaded&&habits.length" class="progress"><view :style="{width:Math.round(completedCount/habits.length*100)+'%'}"/></view><view v-for="h in habits.slice(0,3)" :key="h.id" class="record-row" @click="toCheckin"><view class="tile"><SheIcon :name="habitIcon(h.icon)" :size="34"/></view><view class="row-text"><text>{{h.name}}</text><text class="row-sub">{{done(h.id)?'今日已记录':'自定义习惯'}}</text></view><view class="status-dot" :class="{done:done(h.id)}"><SheIcon v-if="done(h.id)" name="check" :size="26" tone="white"/></view></view><text v-if="!habits.length" class="empty-note">{{habitsLoaded?'暂无自定义习惯，可进入健康打卡记录日常。':'暂无可用习惯记录。'}}</text></view>
    <view v-if="banners.length" class="panel banner-panel"><view class="panel-head"><text class="panel-title"><SheIcon name="discover" :size="30"/>发现</text></view><swiper class="banner" indicator-dots circular :autoplay="false"><swiper-item v-for="b in banners" :key="b.id"><image v-if="b.imageUrl" :src="b.imageUrl" mode="aspectFill" class="banner-image"/><text v-else>{{b.title||'健康内容'}}</text></swiper-item></swiper></view>
    <view class="panel"><view class="panel-head"><text class="panel-title"><SheIcon name="question" :size="31"/>姐妹问答</text><text class="link" @click="goQa">查看问答 ›</text></view><text class="panel-note">健康信息仅供参考，不替代专业诊疗。</text></view>
    <view class="privacy"><SheIcon name="lock" :size="25"/> 周期为预测信息，不用于避孕判断或诊断。</view>
  </view>
</template>
<script setup>
import {ref,computed} from 'vue'
import {onShow} from '@dcloudio/uni-app'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import {period,user,discovery,pregnancy,baby,checkin,habit} from '@/api/index.js'
const modes=[{key:'period',label:'经期',icon:'period'},{key:'trying',label:'备孕',icon:'trying'},{key:'pregnancy',label:'孕期',icon:'pregnancy'},{key:'nursing',label:'妈妈',icon:'baby'}]
const today=dayjs().startOf('day'),todayLabel=today.locale('zh-cn').format('MM 月 DD 日 · dddd')
const nickname=ref(''),currentMode=ref('period'),banners=ref([]),records=ref([]),pred=ref(null),babies=ref([]),pregRecord=ref(null)
const loading=ref(false),error=ref(false),habits=ref([]),checkins=ref([]),habitsLoaded=ref(false),checkinsLoaded=ref(false)
let requestGeneration=0;let switching=false
const cycleDay=computed(()=>{const date=records.value[0]?.startDate;if(!date||!dayjs(date).isValid())return null;const d=today.diff(dayjs(date).startOf('day'),'day')+1;return d>0?d:null})
const nextDate=computed(()=>pred.value?.predictedNextDate&&dayjs(pred.value.predictedNextDate).isValid()?dayjs(pred.value.predictedNextDate).format('MM 月 DD 日'):'')
const daysUntilNext=computed(()=>{const d=pred.value?.predictedNextDate;if(!d||!dayjs(d).isValid())return null;const days=dayjs(d).startOf('day').diff(today,'day');return days>=0?days:null})
const ovulationDate=computed(()=>pred.value?.ovulationDate&&dayjs(pred.value.ovulationDate).isValid()?dayjs(pred.value.ovulationDate).format('M/D'):'')
const ringStyle=computed(()=>{const len=Number(pred.value?.cycleLength),d=cycleDay.value;const percent=len>0&&d!==null&&daysUntilNext.value!==null?Math.max(0,Math.min(100,d/len*100)):0;return {background:'conic-gradient(#A64D65 '+percent+'%,#FFFDFB '+percent+'% 100%)'}})
const pregDays=computed(()=>{const d=pregRecord.value?.lmpDate;if(!d||!dayjs(d).isValid())return null;const days=today.diff(dayjs(d).startOf('day'),'day');return days>=0?days:null})
const pregWeek=computed(()=>pregDays.value===null?null:Math.floor(pregDays.value/7)),pregDay=computed(()=>pregDays.value===null?null:pregDays.value%7)
const edd=computed(()=>pregRecord.value?.dueDate||'')
const done=id=>checkins.value.some(r=>String(r.habitId)===String(id))
const completedCount=computed(()=>habits.value.filter(h=>done(h.id)).length)
const habitNames={'💧':'water','🏃':'walk','😴':'moon','🥗':'food','📖':'book','💤':'moon','✨':'leaf','water':'water','moon':'moon','walk':'walk','food':'food','book':'book','heart':'heart','leaf':'leaf'}
const habitIcon=ic=>habitNames[ic]||'leaf'
const quickActions=computed(()=>currentMode.value==='trying'?
 [{label:'体温记录',icon:'thermometer',action:()=>toCheckin('bbt')},{label:'排卵试纸',icon:'strip',action:()=>toCheckin('strip')},{label:'同房记录',icon:'heart',action:()=>toCheckin('intercourse')},{label:'AI 助手',icon:'ai',action:goToAI}]:
 currentMode.value==='pregnancy'?
 [{label:'怀孕日记',icon:'journal',action:toPregnancy},{label:'产检记录',icon:'calendar',action:toPregnancy},{label:'健康报告',icon:'chart',action:toCheckup},{label:'AI 助手',icon:'ai',action:goToAI}]:
 currentMode.value==='nursing'?
 [{label:'宝宝成长',icon:'baby',action:toAddBaby},{label:'健康打卡',icon:'checkin',action:toCheckin},{label:'健康报告',icon:'chart',action:toCheckup},{label:'AI 助手',icon:'ai',action:goToAI}]:
 [{label:'健康打卡',icon:'checkin',action:toCheckin},{label:'体温记录',icon:'thermometer',action:()=>toCheckin('bbt')},{label:'症状记录',icon:'journal',action:()=>toCheckin('period')},{label:'AI 助手',icon:'ai',action:goToAI}])
async function loadData(){
 const id=++requestGeneration;loading.value=true;error.value=false
 const results=await Promise.allSettled([user.getProfile(),discovery.banners(),period.prediction(),period.list(),habit.list(),checkin.todayStatus()])
 if(id!==requestGeneration)return
 const get=i=>{if(results[i].status==='fulfilled')return results[i].value;error.value=true;return null}
 const profile=get(0);if(profile){nickname.value=profile.nickname||'';const mode=profile.currentMode==='pregnant'?'pregnancy':profile.currentMode;if(modes.some(m=>m.key===mode)){currentMode.value=mode;uni.setStorageSync('sw_mode',mode)}}
 const bs=get(1);banners.value=Array.isArray(bs)?bs:[];pred.value=get(2);const rs=get(3);records.value=Array.isArray(rs)?rs.filter(x=>x.startDate).sort((a,b)=>String(b.startDate).localeCompare(String(a.startDate))):[]
 const hs=get(4);habitsLoaded.value=Array.isArray(hs);habits.value=habitsLoaded.value?hs:[];const cs=get(5);checkinsLoaded.value=Array.isArray(cs);checkins.value=checkinsLoaded.value?cs:[]
 try{
  if(currentMode.value==='pregnancy'){const p=await pregnancy.getRecord();if(id===requestGeneration)pregRecord.value=p}
  if(currentMode.value==='nursing'){const b=await baby.list();if(id===requestGeneration)babies.value=Array.isArray(b)?b:[]}
 }catch{if(id===requestGeneration)error.value=true}
 if(id===requestGeneration)loading.value=false
}
async function switchMode(mode){if(switching||currentMode.value===mode)return;switching=true;try{await user.switchMode(mode);currentMode.value=mode;uni.setStorageSync('sw_mode',mode);await loadData()}catch{}finally{switching=false}}
function recordPeriodStart(){uni.showActionSheet({itemList:['今天开始','昨天开始','前天开始','选择其他日期'],success:async res=>{if(res.tapIndex===3){uni.switchTab({url:'/pages/period/index'});return}try{await period.create({startDate:dayjs().subtract(res.tapIndex,'day').format('YYYY-MM-DD')});uni.showToast({title:'记录成功',icon:'success'});loadData()}catch{uni.showToast({title:'记录失败',icon:'none'})}}})}
function toCheckin(type){if(typeof type==='string')uni.setStorageSync('sw_checkin_type',type);uni.switchTab({url:'/pages/checkin/index'})}
function goToAI(){uni.navigateTo({url:'/pages/ai/chat'})}
function toPregnancy(){uni.navigateTo({url:'/pages/pregnancy/index'})}
function toCheckup(){uni.navigateTo({url:'/pages/report/index'})}
function toAddBaby(){uni.navigateTo({url:'/pages/baby/index'})}
function goQa(){uni.navigateTo({url:'/pages/qa/list'})}
function babyAge(date){if(!date||!dayjs(date).isValid())return '';const months=today.diff(dayjs(date),'month');if(months<0)return '';return months<1?'不足1个月':months<12?months+'个月':Math.floor(months/12)+'岁'+(months%12?' '+months%12+'个月':'')}
onShow(()=>{if(!uni.getStorageSync('sw_token')){uni.reLaunch({url:'/pages/login/login'});return}const mode=uni.getStorageSync('sw_mode');if(modes.some(m=>m.key===mode))currentMode.value=mode;loadData()})
</script>
<style lang="scss" scoped>
.warm-mobile{min-height:100vh;padding:calc(22rpx + env(safe-area-inset-top)) 32rpx 28rpx;background:#FAF4F0;color:#382C32;display:flex;flex-direction:column;gap:22rpx;font-size:26rpx;box-sizing:border-box}
.brand-header{display:flex;align-items:center;gap:14rpx}.brandmark{width:68rpx;height:68rpx;border-radius:22rpx;background:#A64D65;display:flex;justify-content:center;align-items:center}.brand-text{flex:1}.brand-name{display:block;font-weight:760;font-size:38rpx;line-height:1.1}.brand-sub{display:block;font-size:19rpx;color:#75686D;letter-spacing:2rpx;margin-top:4rpx}.brand-actions{display:flex;gap:20rpx;align-items:center}.greeting>text:first-child{display:block;font-size:42rpx;font-weight:760;line-height:1.25}.sub{display:block;color:#75686D;font-size:23rpx;margin-top:7rpx}.mode-tabs{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:10rpx}.mode-pill{min-height:61rpx;border:1rpx solid #EADDD8;border-radius:19rpx;background:#FFFDFB;color:#75686D;display:flex;justify-content:center;align-items:center;gap:7rpx;font-size:22rpx}.mode-pill.on{background:#A64D65;color:white;border-color:#A64D65;font-weight:650}.hero{display:flex;align-items:center;justify-content:space-between;gap:15rpx;min-height:305rpx;padding:28rpx;border-radius:37rpx;background:#F5DFE2;overflow:hidden}.hero-info{min-width:0;flex:1}.hero-label{display:block;font-size:23rpx;color:#733047;font-weight:650}.hero-number{font-size:70rpx;font-weight:760;color:#733047;line-height:1.19;margin:14rpx 0 5rpx}.number-unit{font-size:25rpx;margin-left:5rpx}.hero-sub{display:block;font-size:21rpx;color:#75686D;line-height:1.75}.primary{display:flex;align-items:center;justify-content:center;gap:7rpx;background:#A64D65;color:white;font-size:23rpx;font-weight:650;border:0;border-radius:18rpx;margin:16rpx 0 0;padding:12rpx 19rpx;line-height:1.5;width:max-content}.primary:after{border:0}.cycle-ring{width:215rpx;height:215rpx;flex-shrink:0;border-radius:50%;display:grid;place-items:center;position:relative}.ring-inner{position:absolute;inset:16rpx;background:#F5DFE2;border-radius:50%;display:flex;flex-direction:column;align-items:center;justify-content:center;color:#733047}.ring-inner>text{font-size:19rpx}.ring-inner .ring-number{font-size:49rpx;font-weight:760}.panel{background:#FFFDFB;border:1rpx solid #EADDD8;border-radius:32rpx;padding:23rpx 24rpx}.panel-head{display:flex;justify-content:space-between;align-items:center;gap:8rpx;margin-bottom:14rpx}.panel-title{font-size:27rpx;font-weight:720;display:flex;gap:8rpx;align-items:center}.link{color:#A64D65;font-size:22rpx;font-weight:600}.quick-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:9rpx}.quick{display:flex;align-items:center;flex-direction:column;font-size:20rpx;gap:11rpx;text-align:center}.tile{width:68rpx;height:68rpx;background:#F6E2E5;border-radius:21rpx;display:flex;align-items:center;justify-content:center;flex:none}.panel-note,.empty-note{font-size:22rpx;color:#75686D;line-height:1.6;display:block}.progress{height:12rpx;background:#F6E2E5;border-radius:12rpx;margin:12rpx 0;overflow:hidden}.progress view{height:100%;background:#A64D65;border-radius:12rpx}.record-row{display:flex;align-items:center;gap:13rpx;border-bottom:1rpx solid #EADDD8;padding:14rpx 0}.record-row:last-child{border:0;padding-bottom:0}.record-row .tile{width:56rpx;height:56rpx;border-radius:17rpx}.row-text{flex:1;min-width:0;font-weight:650;font-size:23rpx}.row-sub{display:block;font-size:20rpx;font-weight:400;color:#75686D;margin-top:5rpx}.status-dot{width:35rpx;height:35rpx;border:1rpx solid #EADDD8;border-radius:50%;display:grid;place-items:center}.status-dot.done{background:#47785D;border-color:#47785D}.privacy{font-size:19rpx;color:#75686D;display:flex;align-items:center;gap:7rpx}.notice{padding:15rpx;border-radius:15rpx;background:#F4E9DD;color:#865B37;font-size:22rpx}.loading-label{color:#75686D;font-size:21rpx}.banner{height:210rpx;border-radius:17rpx;overflow:hidden}.banner-image{width:100%;height:100%}
</style>
