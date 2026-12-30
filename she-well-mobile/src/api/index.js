// SheWell 移动端 API 层
// 基础路径：通过 manifest.json 中配置的域名，或本地调试时使用本地地址
const BASE_URL = 'http://localhost:8097'

// 请求封装
function request(url, options = {}) {
  const token = uni.getStorageSync('sw_token')
  const header = {
    'Content-Type': 'application/json',
    ...(token ? { 'Authorization': 'Bearer ' + token } : {}),
    ...options.header
  }
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url,
      method: options.method || 'GET',
      data: options.data || {},
      header,
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 0 || res.data.code === 200) {
            resolve(res.data.data)
          } else {
            uni.showToast({ title: res.data.message || res.data.msg || '请求失败', icon: 'none' })
            reject(res.data)
          }
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('sw_token')
          uni.reLaunch({ url: '/pages/login/login' })
          reject({ msg: '未登录' })
        } else {
          uni.showToast({ title: '网络错误', icon: 'none' })
          reject(res)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络请求失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ========== 认证 ==========
export const auth = {
  sendCode: (phone) => request('/api/auth/sendCode', { method: 'POST', data: { phone } }),
  login: (phone, code) => request('/api/auth/login', { method: 'POST', data: { phone, code } }),
  logout: () => request('/api/auth/logout', { method: 'POST' }),
}

// ========== 用户 ==========
export const user = {
  getProfile: () => request('/api/user/profile'),
  updateProfile: (data) => request('/api/user/profile', { method: 'PUT', data }),
  getSettings: () => request('/api/settings'),
  updateSettings: (data) => request('/api/settings', { method: 'PUT', data }),
  switchMode: (mode) => request('/api/settings/mode', { method: 'PUT', data: { mode } }),
}

// ========== 经期 ==========
export const period = {
  list: (params) => request('/api/period/record/list', { data: params }),
  create: (data) => request('/api/period/record', { method: 'POST', data }),
  update: (id, data) => request('/api/period/record/' + id, { method: 'PUT', data }),
  delete: (id) => request('/api/period/record/' + id, { method: 'DELETE' }),
  prediction: () => request('/api/period/prediction'),
  stats: () => request('/api/period/stats'),
}

// ========== 习惯（只读列表） ==========
export const habit = { list: () => request('/api/checkin/habit/list') }

// ========== 打卡 ==========
export const checkin = {
  list: (params) => request('/api/checkin/record/list', { data: params }),
  create: (data) => request('/api/checkin/record', { method: 'POST', data }),
  todayStatus: () => request('/api/checkin/record/today'),
  delete: (id) => request('/api/checkin/' + id, { method: 'DELETE' }),
}

// ========== 基础体温 ==========
export const bbt = {
  list: (params) => request('/api/bbt/list', { data: params }),
  create: (data) => request('/api/bbt', { method: 'POST', data: { ...data, measureDate: data.measureDate || data.recordDate } }),
  latest: () => request('/api/bbt/latest'),
  trend: (days) => request('/api/bbt/trend', { data: { days } }),
  delete: (id) => request('/api/bbt/' + id, { method: 'DELETE' }),
}

// ========== 排卵试纸 ==========
export const ovulation = {
  list: () => request('/api/period/ovulation/list'),
  create: (data) => request('/api/period/ovulation', { method: 'POST', data }),
  delete: (id) => request('/api/ovulation/' + id, { method: 'DELETE' }),
}

// ========== 同房记录 ==========
export const intercourse = {
  list: () => request('/api/intercourse/list'),
  create: (data) => request('/api/intercourse', { method: 'POST', data: { ...data, intercourseDate: data.intercourseDate || data.recordDate } }),
  delete: (id) => request('/api/intercourse/' + id, { method: 'DELETE' }),
}

// ========== 怀孕 ==========
export const pregnancy = {
  getRecord: () => request('/api/pregnancy/record'),
  create: (data) => request('/api/pregnancy/record', { method: 'POST', data }),
  update: (id, data) => request('/api/pregnancy/' + id, { method: 'PUT', data }),
  diaryList: () => request('/api/pregnancy/diary/list'),
  createDiary: (data) => request('/api/pregnancy/diary', { method: 'POST', data }),
}

// ========== 宝宝 ==========
export const baby = {
  list: () => request('/api/baby/list'),
  create: (data) => request('/api/baby', { method: 'POST', data }),
  update: (id, data) => request('/api/baby/' + id, { method: 'PUT', data }),
  delete: (id) => request('/api/baby/' + id, { method: 'DELETE' }),
}

// ========== 健康报告 ==========
export const healthReport = {
  generate: (type) => request('/api/health-report/generate?type=' + type, { method: 'POST' }),
  detail: (id) => request('/api/health-report/' + id),
  history: () => request('/api/health-report/list'),
}

// ========== 知识库 ==========
export const knowledge = {
  categories: () => request('/api/knowledge/categories'),
  articles: (params) => request('/api/knowledge/articles', { data: params }),
  article: (id) => request('/api/knowledge/article/' + id),
}

// ========== 社区 ==========
export const community = {
  topics: () => request('/api/community/topics'),
  posts: (params) => request('/api/community/posts', { data: params }),
  createPost: (data) => request('/api/community/post', { method: 'POST', data }),
  like: (postId) => request('/api/community/post/' + postId + '/like', { method: 'POST' }),
  collect: (postId) => request('/api/community/post/' + postId + '/collect', { method: 'POST' }),
}

// ========== AI ==========
export const ai = {
  consult: (question, context) => request('/api/ai/consult', { method: 'POST', data: { question, context } }),
  history: (page, size) => request('/api/ai/history', { data: { page, size } }),
  advice: () => request('/api/ai/advice'),
  chat: (message, context) => request('/api/ai/consult', { method: 'POST', data: { question: message, context } }),
  analyzePeriod: (data) => request('/api/ai/cycle-analysis', { data }),
  analyzeStrip: (imageBase64) => request('/api/ai/analyze-strip', { method: 'POST', data: { image: imageBase64 } }),
  healthAdvice: () => request('/api/ai/advice'),
  models: () => request('/api/ai/models'),
}

// ========== 生育力 / 安全期 / 易孕期 ==========
export const fertility = {
  safePeriod: () => request('/api/fertility/safe-period'),
  fertilePeriod: () => request('/api/fertility/fertile-period'),
  assessment: () => request('/api/fertility/assessment'),
  dailyChance: (params) => request('/api/fertility/daily-chance', { data: params }),
}

// ========== 健康提醒 ==========
export const reminder = {
  list: () => request('/api/reminder/list'),
  create: (data) => request('/api/reminder', { method: 'POST', data }),
  update: (id, data) => request('/api/reminder/' + id, { method: 'PUT', data }),
  delete: (id) => request('/api/reminder/' + id, { method: 'DELETE' }),
  toggle: (id, enabled) => request('/api/reminder/' + id + '/toggle', { method: 'PUT', data: { enabled } }),
}

// ========== 姐妹问答 ==========
export const qa = {
  list: (params) => request('/api/community/question/list', { data: params }),
  detail: (id) => request('/api/community/question/' + id),
  create: (data) => request('/api/community/question', { method: 'POST', data }),
  accept: (questionId, answerId) => request('/api/community/question/' + questionId + '/accept', { method: 'PUT', data: { answerId } }),
  answers: (questionId, params) => request('/api/community/answer/list', { data: { questionId, ...params } }),
  answerCreate: (data) => request('/api/community/answer', { method: 'POST', data }),
  answerLike: (id) => request('/api/community/answer/' + id + '/like', { method: 'POST' }),
}

// ========== 成就 ==========
export const achievement = {
  list: () => request('/api/achievement/list'),
  my: () => request('/api/achievement/my'),
  check: () => request('/api/achievement/check', { method: 'POST' }),
}

// ========== 通知 ==========
export const notification = {
  list: () => request('/api/notification/list'),
  unreadCount: () => request('/api/notification/unread-count'),
  markRead: (id) => request('/api/notification/' + id + '/read', { method: 'PUT' }),
  markAllRead: () => request('/api/notification/read-all', { method: 'PUT' }),
}

// ========== 发现页 ==========
export const discovery = {
  banners: () => request('/api/discovery/banners'),
  activities: () => request('/api/activity/list'),
  recommended: (params) => request('/api/discovery/recommend-articles', { data: params }),
}

// ========== 文件上传 ==========
export const file = {
  upload: (filePath, dir) => {
    return new Promise((resolve, reject) => {
      const token = uni.getStorageSync('sw_token')
      const uploadType = dir === 'post' ? 'post-image' : (dir || 'post-image')
      uni.uploadFile({
        url: BASE_URL + '/api/file/upload/' + uploadType,
        filePath,
        name: 'file',
        header: { 'Authorization': 'Bearer ' + token },
        success: (res) => {
          try {
            const data = JSON.parse(res.data)
            if (data.code === 0 || data.code === 200) resolve(data.data)
            else { uni.showToast({ title: '上传失败', icon: 'none' }); reject(data) }
          } catch (e) { reject(e) }
        },
        fail: (err) => { uni.showToast({ title: '上传失败', icon: 'none' }); reject(err) }
      })
    })
  },
}
