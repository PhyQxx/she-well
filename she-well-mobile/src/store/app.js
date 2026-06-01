import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  const mode = ref(uni.getStorageSync('sw_mode') || 'period')
  
  const modeLabel = computed(() => {
    const map = {
      period: '经期',
      trying: '备孕',
      pregnancy: '怀孕',
      nursing: '妈妈'
    }
    return map[mode.value] || '经期'
  })

  function setMode(newMode) {
    mode.value = newMode
    uni.setStorageSync('sw_mode', newMode)
    // 在移动端，我们通常在根节点应用类名
  }

  return { mode, modeLabel, setMode }
})
