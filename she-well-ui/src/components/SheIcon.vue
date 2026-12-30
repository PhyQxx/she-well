<script setup>
import { computed } from 'vue'
const props = defineProps({ name: { type: String, required: true }, size: { type: [Number, String], default: 20 } })
// 图标内容仅来自编译时本地 SVG，不接受外部 HTML。
const icons = import.meta.glob('../assets/icons/*.svg', { eager: true, as: 'raw' })
const markup = computed(() => icons['../assets/icons/' + props.name + '.svg'] || icons['../assets/icons/heart.svg'])
</script>
<template><span class="she-icon" :style="{ width: size + 'px', height: size + 'px' }" v-html="markup" aria-hidden="true"/></template>
<style scoped>.she-icon{display:inline-flex;align-items:center;justify-content:center;vertical-align:middle;flex:none;line-height:1}.she-icon :deep(svg){width:100%;height:100%;display:block}</style>
