<script setup>
defineProps({ name: { type:String, required:true }, size:{type:[Number,String],default:40}, tone:{type:String,default:'brand'} })
</script>
<template><image class="she-icon" :src="'/static/ui/' + (tone === 'white' ? 'white/' : '') + name + '.png'" :style="{width:size+'rpx',height:size+'rpx'}" mode="aspectFit" aria-hidden="true"/></template>
<style scoped>.she-icon{display:inline-block;vertical-align:middle;flex-shrink:0}</style>
