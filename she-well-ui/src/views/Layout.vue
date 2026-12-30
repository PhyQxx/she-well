<template>
  <div class="sw-shell">
    <aside class="sw-side" :class="{ collapsed, open: mobileOpen }">
      <router-link to="/home" class="sw-brand"><span class="brandmark"><SheIcon name="brand" :size="28"/></span><span v-if="!collapsed">SheWell<small>她好 · HEALTH</small></span></router-link>
      <button class="mode-box" @click="editingMode = !editingMode" :aria-expanded="editingMode" title="切换健康模式"><SheIcon :name="modeIcon" :size="22"/><span v-if="!collapsed"><small>当前健康模式</small><b>{{ app.modeLabel }}</b></span><SheIcon v-if="!collapsed" name="chevron" :size="15"/></button>
      <div v-if="editingMode" class="mode-options"><button v-for="m in modes" :key="m.value" @click="setMode(m.value)" :class="{selected:app.mode===m.value}" :title="m.label"><SheIcon :name="m.icon" :size="18"/><span v-if="!collapsed">{{m.label}}</span></button></div>
      <nav class="sw-nav" aria-label="主要导航">
        <section v-for="group in groups" :key="group.label">
          <div v-if="!collapsed" class="nav-label">{{group.label}}</div>
          <router-link v-for="item in group.items" :key="item.path" :to="item.path" :title="item.name" @click="mobileOpen=false" class="nav-item" :class="{active:route.path===item.path}"><SheIcon :name="item.icon" :size="19"/><span v-if="!collapsed">{{item.name}}</span></router-link>
        </section>
      </nav>
      <div class="side-footer"><button class="collapse" @click="collapsed=!collapsed" :aria-label="collapsed?'展开导航':'收起导航'"><SheIcon name="chevron" :size="16"/><span v-if="!collapsed">收起导航</span></button><el-dropdown trigger="click"><button class="account"><el-avatar :size="33" :src="auth.avatar" class="sw-avatar">{{(auth.nickname||'用户').slice(0,1)}}</el-avatar><span v-if="!collapsed"><b>{{auth.nickname||'用户'}}</b><small>我的健康空间</small></span></button><template #dropdown><el-dropdown-menu><el-dropdown-item @click="router.push('/settings')">个人设置</el-dropdown-item><el-dropdown-item divided @click="logout">退出登录</el-dropdown-item></el-dropdown-menu></template></el-dropdown></div>
    </aside>
    <div v-if="mobileOpen" class="backdrop" @click="mobileOpen=false"/>
    <main class="sw-main">
      <header class="sw-header"><div class="crumb"><button class="mobile-trigger" aria-label="打开导航" @click="mobileOpen=true"><SheIcon name="home"/></button><span>我的健康</span><span>/</span><strong>{{route.meta.title||'SheWell'}}</strong></div><div class="header-actions"><span class="privacy"><SheIcon name="shield" :size="18"/>个人健康记录</span><button aria-label="通知" title="通知" @click="router.push('/notification')"><SheIcon name="bell" :size="21"/></button><button aria-label="个人设置" @click="router.push('/settings')"><el-avatar :size="32" :src="auth.avatar" class="sw-avatar">{{(auth.nickname||'用户').slice(0,1)}}</el-avatar></button></div></header>
      <div class="sw-content"><router-view/></div>
    </main>
  </div>
</template>
<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {useAuthStore} from '@/stores/auth'
import {useAppStore} from '@/stores/app'
const route=useRoute(), router=useRouter(), auth=useAuthStore(), app=useAppStore()
const collapsed=ref(false),mobileOpen=ref(false),editingMode=ref(false)
const modes=[{value:'period',label:'经期管理',icon:'period'},{value:'trying',label:'备孕中',icon:'trying'},{value:'pregnant',label:'怀孕中',icon:'pregnancy'},{value:'nursing',label:'妈妈模式',icon:'baby'}]
const modeIcon=computed(()=>modes.find(v=>v.value===app.mode)?.icon||'period')
const groups=[
 {label:'健康工作台',items:[{path:'/home',name:'首页',icon:'home'},{path:'/period',name:'经期管理',icon:'period'},{path:'/pregnancy',name:'备孕 / 怀孕',icon:'pregnancy'},{path:'/health',name:'健康数据',icon:'heart'},{path:'/fertility',name:'生育力评估',icon:'trying'},{path:'/reminder',name:'健康提醒',icon:'bell'}]},
 {label:'学习与交流',items:[{path:'/ai',name:'AI 健康助手',icon:'ai'},{path:'/discovery',name:'发现',icon:'discover'},{path:'/knowledge',name:'知识库',icon:'book'},{path:'/community',name:'姐妹社区',icon:'community'}]},
 {label:'我的空间',items:[{path:'/achievement',name:'成就',icon:'award'},{path:'/notification',name:'通知',icon:'bell'},{path:'/settings',name:'设置',icon:'settings'}]}
]
function setMode(mode:string){app.setMode(mode);editingMode.value=false}
function logout(){auth.logout();router.push('/login')}
onMounted(()=>{if(auth.isLoggedIn)auth.fetchProfile()})
</script>
<style scoped>
.sw-shell{height:100vh;display:flex;overflow:hidden;background:var(--sw-bg);font-size:14px}.sw-side{width:218px;flex:none;display:flex;flex-direction:column;gap:12px;background:var(--sw-panel);border-right:1px solid var(--sw-border);padding:21px 14px 12px;min-height:0;transition:width .18s}.sw-side.collapsed{width:74px;padding:15px 9px}.sw-brand{color:var(--sw-text);text-decoration:none;display:flex;align-items:center;gap:10px;font-weight:760;letter-spacing:-.4px;font-size:20px;flex:none;padding:0 4px}.sw-brand small{display:block;font-size:10px;color:var(--sw-muted);letter-spacing:1.4px;margin-top:2px}.brandmark{background:#A64D65;color:white;display:grid;place-items:center;width:42px;height:42px;border-radius:13px;flex:none}.mode-box{display:flex;width:100%;padding:12px 10px;gap:8px;align-items:center;border:0;background:var(--sw-tint);color:#733047;border-radius:13px;text-align:left;cursor:pointer;flex:none}.mode-box>span:not(.she-icon){flex:1;min-width:0;white-space:nowrap}.mode-box>.she-icon{flex:none}.mode-box small,.account small{display:block;font-size:10px;color:var(--sw-muted)}.mode-box b{font-size:12px}.mode-options{border:1px solid var(--sw-border);border-radius:10px;padding:4px}.mode-options button{display:flex;gap:7px;align-items:center;width:100%;padding:6px;border:0;background:transparent;cursor:pointer;color:var(--sw-muted);font:inherit;font-size:12px;border-radius:7px}.mode-options .selected{background:var(--sw-tint);color:#A64D65}.sw-nav{overflow:auto;min-height:0;flex:1}.sw-nav section{margin:0 0 10px}.nav-label{font-size:11px;color:var(--sw-muted);font-weight:650;padding:8px 10px 4px}.nav-item{display:flex;align-items:center;gap:10px;padding:9px 11px;color:var(--sw-muted);text-decoration:none;border-radius:8px;font-size:13px;line-height:1.4;margin:2px 0;white-space:nowrap}.nav-item.active{background:var(--sw-tint);color:#A64D65;font-weight:700}.nav-item:hover{background:#f9edef}.side-footer{flex:none;border-top:1px solid var(--sw-border);padding-top:8px}.side-footer button{display:flex;align-items:center;gap:9px;border:0;background:none;color:var(--sw-muted);cursor:pointer;text-align:left;font:inherit;font-size:12px}.collapse{padding:4px 6px 8px}.account{padding:5px}.account b{color:var(--sw-text)}.sw-avatar{background:var(--sw-tint);color:#A64D65;font-weight:700}.sw-main{flex:1;min-width:0;display:flex;flex-direction:column}.sw-header{height:65px;flex:none;background:var(--sw-panel);border-bottom:1px solid var(--sw-border);display:flex;align-items:center;justify-content:space-between;padding:0 28px}.crumb,.header-actions{display:flex;align-items:center;gap:12px;font-size:12px;color:var(--sw-muted)}.crumb strong{color:var(--sw-text)}.header-actions{gap:18px}.header-actions button,.mobile-trigger{border:0;background:none;color:var(--sw-muted);cursor:pointer}.privacy{display:flex;align-items:center;gap:6px}.privacy .she-icon{color:#A64D65}.sw-content{flex:1;min-height:0;min-width:0;overflow:auto}.mobile-trigger,.backdrop{display:none}.collapsed .mode-box,.collapsed .nav-item{justify-content:center}.collapsed .account{padding:5px 0}.collapsed .sw-brand{justify-content:center;padding:0}
@media(max-width:760px){.sw-side,.sw-side.collapsed{position:fixed;left:0;top:0;bottom:0;transform:translateX(-100%);z-index:1000;width:218px;transition:transform .2s}.sw-side.open{transform:translateX(0)}.backdrop{display:block;position:fixed;inset:0;background:#382c3250;z-index:999}.mobile-trigger{display:inline-flex}.sw-header{padding:0 14px;height:56px}.privacy{display:none}.header-actions{gap:10px}.sw-content{max-width:100vw}}
</style>
