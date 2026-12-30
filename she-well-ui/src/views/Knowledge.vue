<template>
  <div class="knowledge-page">
    <!-- 沉浸式横幅 -->
    <div class="knowledge-hero animate-fade-in">
      <div class="hero-content">
        <div class="hero-tag">KNOWLEDGE BASE</div>
        <h1 class="hero-title">女性健康知识库</h1>
        <p class="hero-sub">在这里，发现更多关于身体、心理与成长的专业建议</p>
        <div class="hero-search">
          <el-input
            v-model="keyword"
            placeholder="搜索您感兴趣的健康话题..."
            size="large"
            @keyup.enter="searchArticle"
            clearable
          >
            <template #prefix><el-icon><Search /></el-icon></template>
            <template #append>
              <el-button type="primary" @click="searchArticle">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
      <div class="hero-deco"><SheIcon name="book" :size="31"/></div>
    </div>

    <el-row :gutter="24" class="main-content">
      <!-- 左侧：分类与推荐 -->
      <el-col :span="6" :xs="24">
        <div class="card categories-nav animate-slide-up">
          <div class="card-header">
            <span class="card-title">📂 分类检索</span>
          </div>
          <div class="cat-grid">
            <div
              class="cat-item"
              :class="{ active: selectedCat === null }"
              @click="selectCat(null)"
            >
              <div class="cat-icon-box">🌟</div>
              <span class="cat-name">全选</span>
            </div>
            <div
              v-for="c in categories"
              :key="c.id"
              class="cat-item"
              :class="{ active: selectedCat === c.id }"
              @click="selectCat(c.id)"
            >
              <div class="cat-icon-box">{{ c.icon || '📁' }}</div>
              <span class="cat-name">{{ c.name }}</span>
            </div>
          </div>
        </div>

        <div class="card hot-tags-card animate-slide-up" style="animation-delay: 0.1s">
          <div class="card-header">
            <span class="card-title">🏷️ 热门标签</span>
          </div>
          <div class="tags-cloud">
            <span 
              v-for="tag in hotTags" 
              :key="tag" 
              class="tag-pill"
              @click="searchByTag(tag)"
            ># {{ tag }}</span>
          </div>
        </div>
      </el-col>

      <!-- 右侧：发现列表 -->
      <el-col :span="18" :xs="24">
        <div class="content-section animate-slide-up" style="animation-delay: 0.2s">
          <div class="section-header">
            <h2 class="section-title">{{ currentCatName }}</h2>
            <div class="list-layout-switch">
              <el-radio-group v-model="layoutMode" size="small">
                <el-radio-button label="grid"><el-icon><Menu /></el-icon></el-radio-button>
                <el-radio-button label="list"><el-icon><Operation /></el-icon></el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <div v-if="loading" class="loading-grid">
            <el-skeleton v-for="i in 6" :key="i" animated class="skeleton-item">
              <template #template>
                <el-skeleton-item variant="image" style="height: 180px; border-radius: 12px;" />
                <div style="padding: 14px 0">
                  <el-skeleton-item variant="h3" style="width: 80%" />
                  <el-skeleton-item variant="text" style="margin-top: 10px;" />
                </div>
              </template>
            </el-skeleton>
          </div>

          <div v-else-if="articles.length === 0" class="empty-state">
            <el-empty description="暂无相关文章，换个关键词试试吧" :image-size="160" />
          </div>

          <div v-else :class="['discovery-container', layoutMode]">
            <div
              v-for="(article, index) in articles"
              :key="article.id"
              class="article-entry animate-fade-in"
              :style="{ animationDelay: `${index * 0.05}s` }"
              @click="viewArticle(article)"
            >
              <div class="entry-cover-wrapper">
                <el-image :src="article.coverImage" fit="cover" class="entry-cover">
                  <template #error><div class="cover-placeholder"><SheIcon name="book" :size="31"/></div></template>
                </el-image>
                <div class="entry-category" v-if="article.categoryName">{{ article.categoryName }}</div>
              </div>
              <div class="entry-info">
                <h3 class="entry-title">{{ article.title }}</h3>
                <p class="entry-desc">{{ article.summary || article.content?.slice(0, 80) }}...</p>
                <div class="entry-footer">
                  <div class="entry-meta">
                    <span><el-icon><View /></el-icon> {{ article.viewCount || 0 }}</span>
                    <span class="dot">·</span>
                    <span>{{ formatTime(article.publishTime || article.createTime) }}</span>
                  </div>
                  <el-button link type="primary" class="read-btn">阅读全文</el-button>
                </div>
              </div>
            </div>
          </div>

          <div class="pagination-area" v-if="total > pageSize">
            <el-pagination
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              v-model:current-page="page"
              @current-change="loadArticles"
              background
            />
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 沉浸式文章详情 -->
    <el-dialog
      v-model="showArticle"
      width="900px"
      top="5vh"
      class="immersive-article-dialog"
      :show-close="false"
      destroy-on-close
    >
      <div v-if="currentArticle" class="article-reader">
        <div class="reader-header">
          <el-button class="back-btn" @click="showArticle = false" circle :icon="ArrowLeft" />
          <div class="reader-actions">
            <el-button circle :icon="Share" @click="shareArticle" />
            <el-button circle :icon="articleLiked ? StarFilled : Star" :class="{ liked: articleLiked }" @click="toggleArticleLike" />
          </div>
        </div>

        <div class="reader-content">
          <div class="article-info-top">
            <el-tag v-if="currentArticle.categoryName" round effect="dark" type="danger">{{ currentArticle.categoryName }}</el-tag>
            <h1 class="article-title">{{ currentArticle.title }}</h1>
            <div class="article-meta-row">
              <span class="author">作者：{{ currentArticle.author || 'SheWell 官方' }}</span>
              <span class="divider">|</span>
              <span class="time">{{ currentArticle.publishTime || currentArticle.createTime }}</span>
              <span class="divider">|</span>
              <span class="views"><el-icon><View /></el-icon> {{ currentArticle.viewCount || 0 }} 阅读</span>
            </div>
          </div>

          <div class="article-body" v-html="currentArticle.content"></div>
          
          <div class="article-tags" v-if="currentArticle.tags">
            <el-tag v-for="t in currentArticle.tags.split(',')" :key="t" size="small" plain type="info" class="tag"># {{ t }}</el-tag>
          </div>

          <div class="article-end">
            <div class="end-line"></div>
            <div class="end-text">THE END</div>
          </div>

          <div class="disclaimer-box">
            <el-alert title="健康声明" type="warning" :closable="false" show-icon>
              本文内容仅供健康科普参考，不作为诊断及医疗依据。如有具体健康问题请务必咨询专业医生。
            </el-alert>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, View, Star, StarFilled, Calendar, ArrowRight, ArrowLeft, Share, Menu, Operation } from '@element-plus/icons-vue'
import { getCategories, getArticles } from '@/api'
import dayjs from 'dayjs'

const categories = ref([])
const articles = ref([])
const selectedCat = ref(null)
const keyword = ref('')
const loading = ref(false)
const showArticle = ref(false)
const currentArticle = ref(null)
const articleLiked = ref(false)
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const layoutMode = ref('grid')

const hotTags = ['经期护理', '备孕经验', '孕期营养', '心理健康', '产后康复', '两性科普']

const currentCatName = computed(() => {
  if (keyword.value) return `搜索结果: "${keyword.value}"`
  if (!selectedCat.value) return '全部精选内容'
  const cat = categories.value.find(c => c.id === selectedCat.value)
  return cat ? cat.name : '精选内容'
})

function formatTime(t) {
  if (!t) return ''
  return dayjs(t).format('YYYY-MM-DD')
}

async function selectCat(id) {
  selectedCat.value = id
  page.value = 1
  keyword.value = ''
  await loadArticles()
}

async function searchArticle() {
  page.value = 1
  await loadArticles()
}

async function searchByTag(tag) {
  keyword.value = tag
  page.value = 1
  await loadArticles()
}

async function loadArticles() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize.value }
    if (selectedCat.value) params.categoryId = selectedCat.value
    if (keyword.value) params.keyword = keyword.value

    let res = await getArticles(params)
    let data = res?.data || res || []
    if (Array.isArray(data)) {
      articles.value = data
      total.value = data.length
    } else {
      articles.value = data.records || data.list || []
      total.value = data.total || articles.value.length
    }
  } catch {
    articles.value = []
  } finally {
    loading.value = false
  }
}

async function viewArticle(a) {
  currentArticle.value = a
  articleLiked.value = false
  showArticle.value = true
}

function toggleArticleLike() {
  articleLiked.value = !articleLiked.value
  ElMessage.success(articleLiked.value ? '已收藏到我的点赞' : '已取消点赞')
}

function shareArticle() {
  ElMessage.success('链接已成功复制，快去分享给姐妹吧')
}

onMounted(async () => {
  try {
    const catsRes = await getCategories()
    categories.value = catsRes?.data || []
  } catch {}
  await loadArticles()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.knowledge-page {
  @include page-container;
  max-width: 1300px;
  margin: 0 auto;
}

// --------------------------------------------
// Hero Section
// --------------------------------------------
.knowledge-hero {
  height: 340px;
  background: linear-gradient(135deg, #382C32 0%, #16213e 100%);
  border-radius: $she-radius-2xl;
  margin-bottom: $she-space-10;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  padding: 0 80px;
  color: #fff;

  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0; bottom: 0;
    background-image: radial-gradient(circle at 2px 2px, rgba(255,255,255,0.05) 1px, transparent 0);
    background-size: 32px 32px;
  }

  .hero-content {
    position: relative;
    z-index: 1;
    max-width: 600px;
  }

  .hero-tag { font-size: 12px; font-weight: 700; color: $she-primary; letter-spacing: 2px; margin-bottom: 16px; }
  .hero-title { font-size: 44px; font-weight: 800; margin-bottom: 12px; }
  .hero-sub { font-size: 18px; opacity: 0.8; margin-bottom: 40px; }

  .hero-search {
    width: 500px;
    :deep(.el-input-group__append) { background: $she-primary; border: none; color: #fff; }
    :deep(.el-input__wrapper) { border-radius: 12px 0 0 12px; height: 52px; font-size: 16px; }
  }

  .hero-deco {
    position: absolute;
    right: 60px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 180px;
    opacity: 0.1;
    pointer-events: none;
  }
}

// --------------------------------------------
// 分类网格
// --------------------------------------------
.cat-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 16px;
}

.cat-item {
  background: #f8f9fb;
  border-radius: 16px;
  padding: 16px;
  @include flex-center;
  flex-direction: column;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;

  &:hover { background: #fff; border-color: rgba($she-primary, 0.2); transform: translateY(-3px); box-shadow: $she-shadow-sm; }
  &.active { background: $she-primary-bg; border-color: $she-primary; .cat-name { color: $she-primary; font-weight: 700; } }

  .cat-icon-box { font-size: 28px; }
  .cat-name { font-size: 13px; color: $she-sub; }
}

.tags-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
  .tag-pill {
    font-size: 12px; padding: 6px 14px; background: $she-bg; border-radius: 40px; cursor: pointer; color: $she-muted; transition: all 0.2s;
    &:hover { background: $she-primary; color: #fff; }
  }
}

// --------------------------------------------
// 内容列表
// --------------------------------------------
.section-header {
  @include flex-between;
  margin-bottom: 24px;
  .section-title { font-size: 22px; font-weight: 800; color: $she-title; }
}

.discovery-container {
  &.grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
  &.list { display: flex; flex-direction: column; gap: 20px; .article-entry { display: flex; height: 180px; .entry-cover-wrapper { width: 280px; height: 100%; flex-shrink: 0; } .entry-info { flex: 1; display: flex; flex-direction: column; justify-content: center; } } }
}

.article-entry {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid $she-border;

  &:hover { transform: translateY(-6px); box-shadow: $she-shadow-lg; border-color: $she-primary-light; .entry-cover { transform: scale(1.05); } }

  .entry-cover-wrapper {
    height: 180px; position: relative; overflow: hidden;
    .entry-cover { width: 100%; height: 100%; transition: transform 0.5s; }
    .cover-placeholder { width: 100%; height: 100%; background: $she-bg; @include flex-center; font-size: 40px; }
    .entry-category { position: absolute; top: 12px; left: 12px; background: rgba(0,0,0,0.5); backdrop-filter: blur(4px); color: #fff; padding: 2px 10px; border-radius: 20px; font-size: 11px; }
  }

  .entry-info {
    padding: 20px;
    .entry-title { font-size: 16px; font-weight: 700; color: $she-title; margin: 0 0 10px; @include text-ellipsis(2); line-height: 1.4; }
    .entry-desc { font-size: 13px; color: $she-muted; line-height: 1.6; margin-bottom: 20px; height: 42px; overflow: hidden; }
  }

  .entry-footer {
    @include flex-between;
    .entry-meta { font-size: 12px; color: $she-muted; @include flex-center; gap: 8px; .dot { font-weight: 800; } }
    .read-btn { font-weight: 700; font-size: 13px; }
  }
}

.pagination-area { margin-top: 40px; @include flex-center; }

// --------------------------------------------
// 文章阅读器样式
// --------------------------------------------
.immersive-article-dialog {
  :deep(.el-dialog__header) { display: none; }
  :deep(.el-dialog__body) { padding: 0; border-radius: $she-radius-2xl; overflow: hidden; }
}

.article-reader {
  height: 85vh;
  display: flex;
  flex-direction: column;
  background: #fff;

  .reader-header {
    height: 72px; padding: 0 40px; border-bottom: 1px solid $she-border; @include flex-between; flex-shrink: 0;
    .back-btn { background: $she-bg; border: none; &:hover { background: #eee; } }
    .reader-actions { display: flex; gap: 12px; .liked { color: $she-primary; } }
  }

  .reader-content {
    flex: 1; overflow-y: auto; padding: 60px 100px; @include custom-scrollbar;
  }

  .article-info-top {
    text-align: center; margin-bottom: 60px;
    .article-title { font-size: 36px; font-weight: 800; color: $she-title; margin: 24px 0 20px; line-height: 1.3; }
    .article-meta-row { font-size: 14px; color: $she-muted; @include flex-center; gap: 16px; .divider { opacity: 0.3; } }
  }

  .article-body {
    font-size: 18px; line-height: 1.8; color: #333;
    :deep(p) { margin-bottom: 24px; }
    :deep(img) { max-width: 100%; border-radius: 20px; margin: 20px 0; box-shadow: $she-shadow-md; }
    :deep(h2) { font-size: 24px; font-weight: 800; margin: 40px 0 20px; color: $she-title; border-left: 6px solid $she-primary; padding-left: 16px; }
  }

  .article-tags { margin-top: 60px; display: flex; gap: 10px; .tag { border-radius: 20px; } }

  .article-end {
    margin: 80px 0 40px; text-align: center; position: relative;
    .end-line { height: 1px; background: $she-border; width: 100%; position: absolute; top: 50%; }
    .end-text { position: relative; background: #fff; display: inline-block; padding: 0 20px; font-size: 12px; font-weight: 700; color: #ccc; letter-spacing: 2px; }
  }
}

.animate-fade-in { @include fade-in; }
.animate-slide-up { @include slide-up; opacity: 0; }

@media (max-width: 992px) {
  .knowledge-hero { padding: 0 40px; height: 280px; .hero-title { font-size: 32px; } .hero-search { width: 100%; } .hero-deco { display: none; } }
  .discovery-container.grid { grid-template-columns: 1fr 1fr; }
  .article-reader .reader-content { padding: 40px 24px; }
}

@media (max-width: 768px) {
  .discovery-container.grid { grid-template-columns: 1fr; }
}
</style>
