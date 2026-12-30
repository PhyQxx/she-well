<template>
  <div class="sw-admin-shell">
    <aside class="sw-admin-side" :class="{collapsed,open:mobileOpen}">
      <router-link to="/dashboard" class="brand"><span class="brandmark"><SheIcon name="brand" :size="27"/></span><span v-if="!collapsed">SheWell<small>运营管理</small></span></router-link>
      <nav aria-label="管理导航">
        <section v-for="group in groups" :key="group.label"><div v-if="!collapsed" class="nav-label">{{group.label}}</div><router-link v-for="item in group.items" :key="item.path" :to="item.path" :title="item.name" class="nav-item" :class="{active:route.path===item.path}" @click="mobileOpen=false"><SheIcon :name="item.icon" :size="19"/><span v-if="!collapsed">{{item.name}}</span></router-link></section>
      </nav>
      <div class="side-footer"><button @click="collapsed=!collapsed" :aria-label="collapsed?'展开导航':'收起导航'"><SheIcon name="chevron" :size="17"/><span v-if="!collapsed">收起导航</span></button><el-dropdown @command="handleCommand"><button class="account"><el-avatar :size="33" class="avatar">{{adminName.slice(0,1)}}</el-avatar><span v-if="!collapsed"><b>{{adminName}}</b><small>管理后台</small></span></button><template #dropdown><el-dropdown-menu><el-dropdown-item command="logout">退出登录</el-dropdown-item></el-dropdown-menu></template></el-dropdown></div>
    </aside>
    <div v-if="mobileOpen" class="backdrop" @click="mobileOpen=false"/>
    <main class="sw-admin-main"><header class="sw-admin-header"><div class="crumb"><button class="mobile-trigger" @click="mobileOpen=true" aria-label="打开菜单"><SheIcon name="home"/></button><span>运营管理</span><span>/</span><strong>{{currentTitle}}</strong></div><div class="header-actions"><span>后台管理</span><button @click="router.push('/config')" title="系统配置" aria-label="系统配置"><SheIcon name="settings"/></button><el-dropdown @command="handleCommand"><button aria-label="账户菜单"><el-avatar :size="32" class="avatar">{{adminName.slice(0,1)}}</el-avatar></button><template #dropdown><el-dropdown-menu><el-dropdown-item command="logout">退出登录</el-dropdown-item></el-dropdown-menu></template></el-dropdown></div></header><div class="sw-admin-content"><router-view/></div></main>
  </div>
</template>
<script setup>
import {computed,ref} from 'vue'
import {useRoute,useRouter} from 'vue-router'
const route=useRoute(),router=useRouter(),collapsed=ref(false),mobileOpen=ref(false)
const adminName=ref(localStorage.getItem('sw_admin_nickname')||'管理员')
const groups=[
 {label:'运营工作台',items:[{path:'/dashboard',name:'数据看板',icon:'chart'}]},
 {label:'内容与社区',items:[{path:'/banner',name:'轮播图管理',icon:'image'},{path:'/article',name:'文章管理',icon:'book'},{path:'/community',name:'社区管理',icon:'community'},{path:'/question',name:'问答管理',icon:'question'},{path:'/activity',name:'活动管理',icon:'gift'}]},
 {label:'用户与配置',items:[{path:'/user',name:'用户管理',icon:'users'},{path:'/expert',name:'专家管理',icon:'expert'},{path:'/ai-model',name:'AI 模型管理',icon:'ai'},{path:'/config',name:'系统配置',icon:'settings'}]}
]
const currentTitle=computed(()=>groups.flatMap(g=>g.items).find(i=>i.path===route.path)?.name||'运营管理')
function handleCommand(v){if(v==='logout'){localStorage.removeItem('sw_admin_token');router.push('/login')}}
</script>
<style scoped>
.sw-admin-shell{display:flex;height:100vh;overflow:hidden;background:var(--sw-bg);font-size:14px}.sw-admin-side{width:208px;min-height:0;flex:none;background:var(--sw-panel);border-right:1px solid var(--sw-border);display:flex;flex-direction:column;gap:19px;padding:22px 14px 12px;transition:width .18s}.sw-admin-side.collapsed{width:70px;padding:18px 8px}.brand{display:flex;gap:10px;align-items:center;text-decoration:none;color:var(--sw-text);font-size:20px;font-weight:760}.brandmark{display:grid;place-items:center;background:#A64D65;color:white;width:42px;height:42px;border-radius:13px;flex:none}.brand small{display:block;font-size:10px;color:var(--sw-muted);letter-spacing:1px}.sw-admin-side nav{min-height:0;flex:1;overflow:auto}.nav-label{font-size:11px;color:var(--sw-muted);font-weight:650;padding:10px 10px 5px}.nav-item{display:flex;gap:11px;align-items:center;padding:10px 11px;color:var(--sw-muted);font-size:13px;text-decoration:none;border-radius:9px;margin:2px 0;white-space:nowrap}.nav-item.active{background:var(--sw-tint);color:#A64D65;font-weight:700}.nav-item:hover{background:#faeff0}.sw-admin-side section{margin-bottom:14px}.side-footer{border-top:1px solid var(--sw-border);padding:9px 0 0;flex:none}.side-footer button,.header-actions button,.mobile-trigger{display:flex;align-items:center;gap:8px;background:none;border:none;color:var(--sw-muted);cursor:pointer;font:inherit;padding:5px;text-align:left;font-size:12px}.account b{color:var(--sw-text);font-size:12px}.account small{display:block;font-size:10px;color:var(--sw-muted);margin-top:3px}.avatar{color:#A64D65;background:var(--sw-tint);font-weight:700}.sw-admin-main{flex:1;min-width:0;display:flex;flex-direction:column}.sw-admin-header{flex:none;height:65px;background:var(--sw-panel);border-bottom:1px solid var(--sw-border);display:flex;align-items:center;justify-content:space-between;padding:0 26px}.crumb,.header-actions{display:flex;align-items:center;gap:12px;color:var(--sw-muted);font-size:12px}.crumb strong{color:var(--sw-text)}.sw-admin-content{flex:1;min-width:0;min-height:0;overflow:auto;padding:0}.mobile-trigger,.backdrop{display:none}.collapsed .brand,.collapsed .nav-item{justify-content:center}.collapsed .account{padding:0}
@media(max-width:760px){.sw-admin-side,.sw-admin-side.collapsed{position:fixed;left:0;top:0;bottom:0;width:208px;transform:translateX(-100%);z-index:1000;transition:transform .2s}.sw-admin-side.open{transform:translateX(0)}.backdrop{display:block;position:fixed;inset:0;background:#382c3250;z-index:999}.mobile-trigger{display:flex}.sw-admin-header{padding:0 12px;height:55px}.header-actions span{display:none}}
</style>
