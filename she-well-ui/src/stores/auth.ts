import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('sw_token') || '')
  const userId = ref<number | null>(null)
  const nickname = ref(localStorage.getItem('sw_nickname') || '')
  const avatar = ref(localStorage.getItem('sw_avatar') || '')

  const isLoggedIn = computed(() => !!token.value)

  async function login(phone: string, code: string) {
    const res: any = await api.post('/auth/login', { phone, code })
    if (res.success) {
      token.value = res.data.token
      userId.value = res.data.userId
      nickname.value = res.data.nickname
      avatar.value = res.data.avatar
      localStorage.setItem('sw_token', res.data.token)
      localStorage.setItem('sw_nickname', res.data.nickname || '')
      localStorage.setItem('sw_avatar', res.data.avatar || '')
    } else {
      throw new Error(res.message || '登录失败')
    }
    return res
  }

  async function fetchProfile() {
    if (!token.value) return
    try {
      const res: any = await api.get('/user/profile')
      if (res.success) {
        nickname.value = res.data.nickname
        avatar.value = res.data.avatar
        localStorage.setItem('sw_nickname', res.data.nickname || '')
        localStorage.setItem('sw_avatar', res.data.avatar || '')
      }
    } catch (error) {
      console.error('Failed to fetch profile:', error)
    }
  }

  function logout() {
    token.value = ''
    userId.value = null
    nickname.value = ''
    avatar.value = ''
    localStorage.removeItem('sw_token')
    localStorage.removeItem('sw_nickname')
    localStorage.removeItem('sw_avatar')
  }

  return { token, userId, nickname, avatar, isLoggedIn, login, logout, fetchProfile }
})
