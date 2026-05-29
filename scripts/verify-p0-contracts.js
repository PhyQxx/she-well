const fs = require('fs')
const path = require('path')

const root = path.resolve(__dirname, '..')

function read(relativePath) {
  const absolutePath = path.join(root, relativePath)
  return fs.existsSync(absolutePath) ? fs.readFileSync(absolutePath, 'utf8') : null
}

const checks = [
  {
    name: 'backend listens on 8097',
    file: 'she-well-backend/src/main/resources/application.yml',
    test: content => /server:\s*\r?\n\s+port:\s+8097\b/.test(content)
  },
  {
    name: 'project intro documents backend port 8097',
    file: 'REDAME.md',
    test: content => content.includes('| `she-well-backend` | REST API 后端 | Java 17、Spring Boot 3.2.5、MyBatis-Plus、MySQL、Redis | 8097 |') &&
      content.includes('http://localhost:8097/doc.html')
  },
  {
    name: 'mobile auth uses backend sendCode endpoint',
    file: 'she-well-mobile/src/api/index.js',
    test: content => content.includes("request('/api/auth/sendCode'") && !content.includes('/api/auth/send-code')
  },
  {
    name: 'mobile period API uses backend record endpoints',
    file: 'she-well-mobile/src/api/index.js',
    test: content => content.includes("request('/api/period/record/list'") &&
      content.includes("request('/api/period/record', { method: 'POST'") &&
      content.includes("request('/api/period/record/' + id, { method: 'PUT'") &&
      content.includes("request('/api/period/record/' + id, { method: 'DELETE'") &&
      content.includes("request('/api/period/stats'")
  },
  {
    name: 'admin community API uses admin backend endpoints',
    file: 'she-well-admin/src/api/index.ts',
    test: content => content.includes("api.get('/admin/community/post/list'") &&
      content.includes("api.put(`/admin/community/post/${id}/audit`, { action: 'approve' })") &&
      content.includes("api.put(`/admin/community/post/${id}/audit`, { action: 'reject' })") &&
      content.includes("api.delete(`/admin/community/post/${id}`)") &&
      content.includes("api.get('/admin/community/comment/list'") &&
      content.includes("api.delete(`/admin/community/comment/${id}`)")
  },
  {
    name: 'admin question reply uses expert answer endpoint',
    file: 'she-well-admin/src/api/index.ts',
    test: content => content.includes("api.post(`/expert/question/${id}/answer`, { content })") &&
      !content.includes("api.put(`/expert/question/${id}/reply`")
  },
  {
    name: 'analysis task list records P0 work status',
    file: 'PROJECT_ANALYSIS.md',
    test: content => content.includes('## 0. 执行任务清单') &&
      content.includes('- [x] P0-1 统一后端端口为 8097') &&
      content.includes('- [x] P0-2 修正移动端验证码和经期接口路径') &&
      content.includes('- [x] P0-3 修正管理后台社区和专家问答接口路径')
  },
  {
    name: 'mobile common APIs use current backend endpoints',
    file: 'she-well-mobile/src/api/index.js',
    test: content => content.includes("request('/api/checkin/record/list'") &&
      content.includes("request('/api/checkin/record', { method: 'POST'") &&
      content.includes("request('/api/checkin/record/today'") &&
      content.includes("request('/api/period/ovulation/list'") &&
      content.includes("request('/api/period/ovulation', { method: 'POST'") &&
      content.includes('measureDate: data.measureDate || data.recordDate') &&
      content.includes('intercourseDate: data.intercourseDate || data.recordDate') &&
      content.includes("request('/api/pregnancy/record'") &&
      content.includes("request('/api/pregnancy/record', { method: 'POST'") &&
      content.includes("request('/api/pregnancy/diary/list'") &&
      content.includes("detail: (id) => request('/api/health-report/' + id)") &&
      content.includes("history: () => request('/api/health-report/list')") &&
      content.includes("analyzePeriod: (data) => request('/api/ai/cycle-analysis'") &&
      content.includes("chat: (message, context) => request('/api/ai/consult'") &&
      content.includes("healthAdvice: () => request('/api/ai/advice')") &&
      content.includes("models: () => request('/api/ai/models')") &&
      content.includes("activities: () => request('/api/activity/list'") &&
      content.includes("const uploadType = dir === 'post' ? 'post-image' : (dir || 'post-image')")
  },
  {
    name: 'mobile AI page loads models from models endpoint',
    file: 'she-well-mobile/src/pages/ai/chat.vue',
    test: content => content.includes('const modelList = await ai.models()') &&
      !content.includes("const modelList = await ai.chat('', '')")
  },
  {
    name: 'backend supports mobile base64 strip analysis endpoint',
    file: 'she-well-backend/src/main/java/com/shewell/controller/AiController.java',
    test: content => content.includes('@PostMapping("/analyze-strip")') &&
      content.includes('public Result<AiService.StripResult> analyzeStrip(@RequestBody AiStripDTO dto)') &&
      content.includes('private String image;')
  },
  {
    name: 'database init scripts cover backend entity tables',
    file: 'she-well-backend/src/main/resources/db/schema.sql',
    test: content => {
      const entityDir = path.join(root, 'she-well-backend/src/main/java/com/shewell/entity')
      const entityFiles = fs.readdirSync(entityDir).filter(file => file.endsWith('.java'))
      const tableNames = entityFiles.map(file => {
        const entity = fs.readFileSync(path.join(entityDir, file), 'utf8')
        return entity.match(/@TableName\("([^"]+)"\)/)?.[1]
      }).filter(Boolean)
      return tableNames.every(table => content.includes(`CREATE TABLE IF NOT EXISTS \`${table}\``))
    }
  },
  {
    name: 'database seed script provides core system config',
    file: 'she-well-backend/src/main/resources/db/data.sql',
    test: content => content.includes('INSERT INTO `system_config`') &&
      content.includes('ai.default_provider') &&
      content.includes('app.name')
  },
  {
    name: 'system config seed can be rerun safely',
    file: 'she-well-backend/src/main/resources/db/schema.sql',
    test: content => content.includes('UNIQUE KEY `uk_system_config_config_key` (`config_key`)')
  },
  {
    name: 'smoke check command is documented and available',
    file: 'PROJECT_ANALYSIS.md',
    test: content => fs.existsSync(path.join(root, 'scripts/smoke-check.js')) &&
      content.includes('- [x] P0-6 增加最小冒烟验证命令') &&
      content.includes('node scripts/smoke-check.js')
  },
  {
    name: 'activity list filters active string status',
    file: 'she-well-backend/src/main/java/com/shewell/controller/ActivityController.java',
    test: content => content.includes('.eq(Activity::getStatus, "active")') &&
      !content.includes('.eq(Activity::getStatus, 1)')
  },
  {
    name: 'JWT secret and ttl are injected from application config',
    file: 'she-well-backend/src/main/java/com/shewell/util/JwtUtil.java',
    test: content => content.includes('@Component') &&
      content.includes('@Value("${jwt.secret}")') &&
      content.includes('@Value("${jwt.ttl}")') &&
      !content.includes('private static final String SECRET =') &&
      !content.includes('private static final long TTL =')
  }
]

let failed = 0

for (const check of checks) {
  const content = read(check.file)
  if (content !== null && check.test(content)) {
    console.log(`PASS ${check.name}`)
  } else {
    failed += 1
    console.error(`FAIL ${check.name} (${check.file})`)
  }
}

process.exit(failed === 0 ? 0 : 1)
