import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  const mode = ref(localStorage.getItem('sw_mode') || 'period') // period, trying, pregnant, nursing
  
  const modeLabel = computed(() => {
    const map: Record<string, string> = {
      period: '经期管理',
      trying: '备孕中',
      pregnant: '怀孕中',
      nursing: '妈妈模式'
    }
    return map[mode.value] || '经期管理'
  })

  function setMode(newMode: string) {
    mode.value = newMode
    localStorage.setItem('sw_mode', newMode)
    applyTheme(newMode)
  }

  function applyTheme(newMode: string) {
    document.documentElement.className = `theme-${newMode}`
  }

  // 初始化主题
  applyTheme(mode.value)

  return { mode, modeLabel, setMode }
})
