<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span style="font-weight:600"><SheIcon name="settings" :size="18"/> 系统配置</span>
        <span class="tip-text">AI 相关配置请前往“AI 模型管理”进行设置</span>
      </div>
    </template>
    
    <el-form label-width="160px" style="max-width:640px">
      <el-divider content-position="left">基础配置</el-divider>
      <el-form-item label="应用名称">
        <el-input v-model="config['app.name']" placeholder="SheWell" />
      </el-form-item>
      <el-form-item label="应用版本">
        <el-input v-model="config['app.version']" placeholder="1.0.0" />
      </el-form-item>
      <el-form-item label="联系邮箱">
        <el-input v-model="config['app.contact_email']" placeholder="support@shewell.com" />
      </el-form-item>

      <el-divider content-position="left">存储与短信</el-divider>
      <el-form-item label="FTP 服务前缀">
        <el-input v-model="config['ftp.url_prefix']" placeholder="http://..." />
      </el-form-item>
      <el-form-item label="短信签名">
        <el-input v-model="config['sms.signature']" placeholder="【SheWell】" />
      </el-form-item>

      <el-divider content-position="left">安全设置</el-divider>
      <el-form-item label="允许新用户注册">
        <el-switch
          v-model="config['auth.allow_register']"
          active-value="true"
          inactive-value="false"
        />
      </el-form-item>
      <el-form-item label="验证码有效时长 (分)">
        <el-input-number v-model="smsTtl" :min="1" :max="60" />
      </el-form-item>

      <el-form-item style="margin-top: 40px">
        <el-button type="primary" size="large" :loading="saving" @click="saveConfig" style="width: 120px">
          保存配置
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfig, saveConfig as saveConfigApi } from '../api'

const config = ref({
  'app.name': '',
  'app.version': '',
  'app.contact_email': '',
  'ftp.url_prefix': '',
  'sms.signature': '',
  'sms.code_ttl': '5',
  'auth.allow_register': 'true'
})

const saving = ref(false)

const smsTtl = computed({
  get: () => Number(config.value['sms.code_ttl']) || 5,
  set: (v) => config.value['sms.code_ttl'] = String(v)
})

async function loadConfig() {
  try {
    const res = await getConfig()
    if (res.data) {
      Object.keys(config.value).forEach(key => {
        if (res.data[key] !== undefined) {
          config.value[key] = res.data[key]
        }
      })
    }
  } catch (e) {
    ElMessage.error('加载配置失败')
  }
}

async function saveConfig() {
  saving.value = true
  try {
    await saveConfigApi(config.value)
    ElMessage.success('配置已保存')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.tip-text {
  font-size: 12px;
  color: #999;
  font-weight: 400;
}
</style>
