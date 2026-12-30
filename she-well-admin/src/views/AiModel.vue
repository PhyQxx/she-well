<template>
  <div class="ai-model-page">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title"><SheIcon name="ai" :size="18"/> AI 模型管理</h2>
        <p class="page-subtitle">配置并管理多家 AI 供应商，支持动态切换默认模型</p>
      </div>
      <el-button type="primary" icon="Plus" @click="handleAdd">添加模型</el-button>
    </div>

    <el-card shadow="never" class="table-card">
      <el-table :data="models" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="模型名称" min-width="150">
          <template #default="{ row }">
            <div class="model-name-cell">
              <span class="provider-icon">{{ getProviderIcon(row.provider) }}</span>
              <span class="name-text">{{ row.name }}</span>
              <el-tag v-if="row.isDefault" size="small" type="success" effect="dark" round class="default-tag">默认</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="provider" label="供应商" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getProviderTag(row.provider)">{{ row.provider.toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="modelName" label="模型标识符" width="150" />
        <el-table-column prop="temperature" label="温度" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" :disabled="row.isDefault === 1" @click="handleSetDefault(row)">设为默认</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑/添加弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑 AI 模型' : '添加 AI 模型'"
      width="600px"
      destroy-on-close
    >
      <el-form :model="form" label-width="120px" ref="formRef" :rules="rules">
        <el-form-item label="模型名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：DeepSeek 生产环境" />
        </el-form-item>
        <el-form-item label="供应商" prop="provider">
          <el-select v-model="form.provider" placeholder="选择供应商" style="width: 100%">
            <el-option label="DeepSeek" value="deepseek" />
            <el-option label="智谱 GLM" value="glm" />
            <el-option label="MiniMax" value="minimax" />
            <el-option label="OpenAI" value="openai" />
            <el-option label="其他 (OpenAI 兼容)" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="API URL" prop="apiUrl">
          <el-input v-model="form.apiUrl" placeholder="https://..." />
          <div class="form-tip">标准 OpenAI 兼容接口地址</div>
        </el-form-item>
        <el-form-item label="API Key" prop="apiKey">
          <el-input v-model="form.apiKey" type="password" show-password placeholder="sk-..." />
        </el-form-item>
        <el-form-item label="模型标识符" prop="modelName">
          <el-input v-model="form.modelName" placeholder="例如：deepseek-chat" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="采样温度" prop="temperature">
              <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大 Tokens" prop="maxTokens">
              <el-input-number v-model="form.maxTokens" :min="100" :max="16000" :step="100" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAiModelList, createAiModel, updateAiModel, deleteAiModel, setAiModelDefault } from '@/api'

const models = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = ref({
  id: null,
  name: '',
  provider: 'deepseek',
  apiKey: '',
  apiUrl: '',
  modelName: '',
  temperature: 0.7,
  maxTokens: 2000,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  provider: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  apiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }],
  apiUrl: [{ required: true, message: '请输入 API URL', trigger: 'blur' }],
  modelName: [{ required: true, message: '请输入模型标识符', trigger: 'blur' }],
}

function getProviderIcon(p) {
  const icons = { deepseek: '🐋', glm: '🧠', minimax: '🚀', openai: '🤖', other: '🔧' }
  return icons[p] || '⚙️'
}

function getProviderTag(p) {
  const tags = { deepseek: 'primary', glm: 'success', minimax: 'warning', openai: 'info' }
  return tags[p] || ''
}

async function loadModels() {
  loading.value = true
  try {
    const res = await getAiModelList()
    models.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.value = { id: null, name: '', provider: 'deepseek', apiKey: '', apiUrl: '', modelName: '', temperature: 0.7, maxTokens: 2000, status: 1 }
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function handleSetDefault(row) {
  try {
    await setAiModelDefault(row.id)
    ElMessage.success('设置成功')
    loadModels()
  } catch {}
}

async function handleStatusChange(row) {
  try {
    await updateAiModel(row)
    ElMessage.success('状态已更新')
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该模型配置吗？', '提示', { type: 'warning' })
    await deleteAiModel(row.id)
    ElMessage.success('已删除')
    loadModels()
  } catch {}
}

async function submitForm() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateAiModel(form.value)
    } else {
      await createAiModel(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadModels()
  } finally {
    submitting.value = false
  }
}

onMounted(loadModels)
</script>

<style lang="scss" scoped>
@import '@/styles/global.scss';
@import '@/styles/mixins.scss';

.ai-model-page {
  padding: $admin-space-4;
}

.page-header {
  @include flex-between;
  margin-bottom: $admin-space-6;
  
  .page-title { font-size: 24px; font-weight: 800; color: #382C32; margin: 0; }
  .page-subtitle { font-size: 14px; color: #999; margin: 4px 0 0; }
}

.table-card {
  border-radius: $admin-radius-lg;
  border: 1px solid $admin-border;
}

.model-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .provider-icon { font-size: 20px; }
  .name-text { font-weight: 600; color: #333; }
  .default-tag { margin-left: 4px; }
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  line-height: 1.2;
}
</style>
