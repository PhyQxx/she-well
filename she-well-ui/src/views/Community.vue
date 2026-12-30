<template>
  <div class="community-page">
    <!-- 欢迎横幅 -->
    <div class="community-banner animate-fade-in">
      <div class="banner-content">
        <h2 class="banner-title"><SheIcon name="community" :size="18"/> 姐妹社区</h2>
        <p class="banner-sub">分享经验、解答疑惑，与姐妹们一起成长</p>
      </div>
      <div class="banner-stats">
        <div class="stat-item">
          <span class="stat-num">{{ topics.length }}</span>
          <span class="stat-label">话题</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ totalPosts }}</span>
          <span class="stat-label">帖子</span>
        </div>
      </div>
    </div>

    <el-row :gutter="24" class="main-content">
      <!-- 左侧：话题导航 -->
      <el-col :span="6" :xs="24">
        <div class="card topics-card sticky-sidebar animate-slide-up">
          <div class="card-header">
            <span class="card-title">🏷️ 话题分类</span>
            <el-button link type="primary" size="small" @click="clearTopicFilter">清除筛选</el-button>
          </div>
          <div class="topics-list">
            <div
              v-for="topic in topics"
              :key="topic.id"
              class="topic-item"
              :class="{ active: selectedTopic === topic.id }"
              @click="selectTopic(topic)"
            >
              <div class="topic-icon-box">#</div>
              <div class="topic-info">
                <span class="topic-name">{{ topic.name }}</span>
                <span class="topic-count">{{ topic.postCount || 0 }} 篇动态</span>
              </div>
              <el-icon class="topic-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="community-rules">
            <div class="rule-title">社区守则</div>
            <p>1. 尊重他人，友善交流</p>
            <p>2. 禁止发布违法及违规内容</p>
            <p>3. 共同营造温暖、互助的社区环境</p>
          </div>
        </div>
      </el-col>

      <!-- 右侧：内容区 -->
      <el-col :span="18" :xs="24">
        <!-- Tab 切换 -->
        <div class="card content-card animate-slide-up" style="animation-delay: 0.1s">
          <el-tabs v-model="activeTab" @tab-change="onTabChange" class="custom-tabs">
            <el-tab-pane name="posts">
              <template #label>
                <div class="tab-trigger">
                  <el-icon><Document /></el-icon>
                  <span>姐妹动态</span>
                </div>
              </template>

              <div class="content-header">
                <div class="header-left-side">
                  <el-button type="primary" round icon="Plus" @click="showCreatePost = true">
                    发布新动态
                  </el-button>
                  <div class="filter-status" v-if="selectedTopicName">
                    正在查看：<el-tag closable @close="clearTopicFilter" type="danger" round effect="dark">{{ selectedTopicName }}</el-tag>
                  </div>
                </div>
                <div class="header-right-side">
                  <el-radio-group v-model="postSort" size="small">
                    <el-radio-button label="latest">最新</el-radio-button>
                    <el-radio-button label="hot">热门</el-radio-button>
                  </el-radio-group>
                </div>
              </div>

              <!-- 帖子列表 -->
              <div v-if="loading" class="loading-state">
                <el-skeleton :rows="5" animated v-for="i in 3" :key="i" class="post-skeleton" />
              </div>
              <div v-else-if="posts.length > 0" class="posts-list">
                <div
                  v-for="(post, index) in posts"
                  :key="post.id"
                  class="post-card animate-fade-in"
                  :style="{ animationDelay: `${index * 0.05}s` }"
                  @click="openPost(post)"
                >
                  <div class="post-header">
                    <div class="post-user">
                      <div class="user-avatar" :style="{ background: getAvatarColor(post.nickname) }">
                        {{ getAvatar(post.nickname) }}
                      </div>
                      <div class="user-meta">
                        <span class="user-name">{{ post.nickname || '小仙女' }}</span>
                        <span class="post-time">{{ post.createTime }}</span>
                      </div>
                    </div>
                    <el-tag v-if="post.topicName" size="small" effect="light" round class="post-topic-tag">
                      # {{ post.topicName }}
                    </el-tag>
                  </div>
                  
                  <div class="post-body">
                    <h3 class="post-title">{{ post.title }}</h3>
                    <p class="post-content">{{ post.content?.slice(0, 150) }}{{ post.content?.length > 150 ? '...' : '' }}</p>
                  </div>

                  <div class="post-actions">
                    <div class="action-group">
                      <div class="action-item" :class="{ active: likedPosts.has(post.id) }" @click.stop="toggleLike(post)">
                        <el-icon><StarFilled v-if="likedPosts.has(post.id)" /><Star v-else /></el-icon>
                        <span>{{ post.likeCount || 0 }}</span>
                      </div>
                      <div class="action-item">
                        <el-icon><ChatDotRound /></el-icon>
                        <span>{{ post.commentCount || 0 }}</span>
                      </div>
                      <div class="action-item">
                        <el-icon><View /></el-icon>
                        <span>{{ post.viewCount || 0 }}</span>
                      </div>
                    </div>
                    <el-button link type="primary">阅读全文 <el-icon><ArrowRight /></el-icon></el-button>
                  </div>
                </div>
              </div>
              <el-empty v-else description="这片星空暂时还没有动态，快来留下你的第一条吧~" :image-size="120" />
            </el-tab-pane>

            <el-tab-pane name="qa">
              <template #label>
                <div class="tab-trigger">
                  <el-icon><QuestionFilled /></el-icon>
                  <span>有问必答</span>
                </div>
              </template>
              
              <div class="qa-header-actions">
                <el-button type="warning" round icon="QuestionFilled" @click="showCreateQuestion = true">
                  我要提问
                </el-button>
              </div>

              <div v-if="questions.length > 0" class="qa-list">
                <div
                  v-for="q in questions"
                  :key="q.id"
                  class="qa-card"
                  @click="openQuestion(q)"
                >
                  <div class="qa-status-tag" :class="{ resolved: q.acceptedAnswer }">
                    {{ q.acceptedAnswer ? '已解决' : '待帮助' }}
                  </div>
                  <div class="qa-main">
                    <div class="qa-title-row">
                      <span class="qa-icon">Q</span>
                      <h4 class="qa-title">{{ q.title }}</h4>
                    </div>
                    <p class="qa-preview" v-if="q.content">{{ q.content.slice(0, 100) }}...</p>
                    <div class="qa-footer">
                      <div class="qa-tags">
                        <el-tag size="small" type="info" plain>{{ q.category || '健康咨询' }}</el-tag>
                      </div>
                      <div class="qa-stats">
                        <span>{{ q.answerCount || 0 }} 个回答</span>
                        <span class="dot">·</span>
                        <span>{{ q.viewCount || 0 }} 次浏览</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="大家都很健康，暂时没有问题哦~" :image-size="120" />
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>

    <!-- 发帖弹窗 -->
    <el-dialog v-model="showCreatePost" title="发布新动态" width="600px" class="she-dialog" align-center>
      <el-form :model="postForm" label-position="top" class="post-form">
        <el-form-item label="话题" required>
          <el-select v-model="postForm.topicId" placeholder="选择一个合适的话题" style="width: 100%">
            <el-option
              v-for="t in topics"
              :key="t.id"
              :label="t.name"
              :value="t.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="动态标题" required>
          <el-input v-model="postForm.title" placeholder="给你的动态起个标题吧" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="内容详情" required>
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="8"
            placeholder="分享你的故事、经验或此刻的心情..."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreatePost = false" round>取消</el-button>
          <el-button type="primary" @click="submitPost" round>发布动态</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 问答详情等保持原样或略作调整 -->
    <!-- ... (其余弹窗略，保持原有逻辑) ... -->
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ArrowRight,
  Document,
  Plus,
  View,
  Star,
  StarFilled,
  ChatDotRound,
  ChatLineRound,
  QuestionFilled,
  CircleCheckFilled,
  Promotion
} from '@element-plus/icons-vue'
import {
  getTopics,
  getPosts,
  getComments,
  createPost,
  addComment,
  getQuestionList,
  getAnswerList,
  createAnswer,
  likeAnswer,
  likePost,
  unlikePost,
  getPostDetail,
  deletePost
} from '@/api'

const activeTab = ref('posts')
const topics = ref([])
const posts = ref([])
const questions = ref([])
const selectedTopic = ref(null)
const selectedTopicName = ref('')
const showCreatePost = ref(false)
const showCreateQuestion = ref(false)
const showPostDetail = ref(false)
const showQaDetail = ref(false)
const currentPost = ref(null)
const currentQuestion = ref(null)
const answers = ref([])
const comments = ref([])
const commentContent = ref('')
const postForm = ref({ topicId: null, title: '', content: '' })
const answerContent = ref('')
const loading = ref(false)
const postSort = ref('latest')

const totalPosts = computed(() => {
  return topics.value.reduce((sum, t) => sum + (t.postCount || 0), 0)
})

const likedPosts = ref(new Set())

const avatarColors = ['#f48fb1', '#ce93d8', '#90caf9', '#81c784', '#ffcc80', '#e57373']
function getAvatarColor(name) {
  if (!name) return avatarColors[0]
  const index = name.length % avatarColors.length
  return avatarColors[index]
}

function getAvatar(name) {
  if (!name) return '👤'
  return name.charAt(0).toUpperCase()
}

function selectTopic(topic) {
  if (selectedTopic.value === topic.id) {
    clearTopicFilter()
  } else {
    selectedTopic.value = topic.id
    selectedTopicName.value = topic.name
    loadPosts(topic.id)
  }
}

function clearTopicFilter() {
  selectedTopic.value = null
  selectedTopicName.value = ''
  loadPosts(null)
}

async function loadPosts(topicId) {
  loading.value = true
  try {
    const res = await getPosts({ topicId, sort: postSort.value })
    posts.value = res?.data?.list || res?.data || res || []
  } catch {
    posts.value = []
  } finally {
    loading.value = false
  }
}

async function loadQuestions() {
  try {
    const res = await getQuestionList({ page: 1, size: 20 })
    questions.value = res?.data?.list || res?.data || []
  } catch {
    questions.value = []
  }
}

async function submitPost() {
  if (!postForm.value.title || !postForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  try {
    await createPost(postForm.value)
    ElMessage.success('发布成功')
    showCreatePost.value = false
    postForm.value = { topicId: null, title: '', content: '' }
    await loadPosts(selectedTopic.value)
  } catch {
    ElMessage.error('发布失败')
  }
}

async function openPost(post) {
  currentPost.value = post
  showPostDetail.value = true
  try {
    const res = await getComments(post.id)
    comments.value = res?.data || []
  } catch {
    comments.value = []
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) return
  try {
    await addComment({ postId: currentPost.value.id, content: commentContent.value })
    ElMessage.success('评论成功')
    commentContent.value = ''
    await openPost(currentPost.value)
  } catch {
    ElMessage.error('评论失败')
  }
}

async function openQuestion(q) {
  currentQuestion.value = q
  showQaDetail.value = true
  try {
    const res = await getAnswerList(q.id, { page: 1, size: 50 })
    answers.value = (res?.data?.list || res?.data || []).map(a => ({ ...a, liked: false }))
  } catch {
    answers.value = []
  }
}

async function submitAnswer() {
  if (!answerContent.value.trim()) return
  try {
    await createAnswer({ questionId: currentQuestion.value.id, content: answerContent.value })
    ElMessage.success('回答成功')
    answerContent.value = ''
    await openQuestion(currentQuestion.value)
  } catch {
    ElMessage.error('回答失败')
  }
}

async function doLikeAnswer(a) {
  if (a.liked) return
  try {
    await likeAnswer(a.id)
    a.likeCount = (a.likeCount || 0) + 1
    a.liked = true
  } catch {
    ElMessage.error('操作失败')
  }
}

async function toggleLike(post) {
  if (likedPosts.value.has(post.id)) {
    try {
      await unlikePost(post.id)
      post.likeCount = Math.max(0, (post.likeCount || 1) - 1)
      likedPosts.value.delete(post.id)
    } catch {
      ElMessage.error('取消点赞失败')
    }
  } else {
    try {
      await likePost(post.id)
      post.likeCount = (post.likeCount || 0) + 1
      likedPosts.value.add(post.id)
    } catch {
      ElMessage.error('点赞失败')
    }
  }
}

function onTabChange(tab) {
  if (tab === 'qa') loadQuestions()
  else loadPosts(selectedTopic.value)
}

onMounted(async () => {
  try {
    const topicsData = await getTopics()
    topics.value = Array.isArray(topicsData) ? topicsData : (topicsData?.data || [])
    await loadPosts(null)
  } catch {
    ElMessage.error('加载社区数据失败')
  }
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';
@import '@/assets/styles/mixins.scss';

.community-page {
  @include page-container;
  max-width: 1400px;
  margin: 0 auto;
}

// --------------------------------------------
// 欢迎横幅
// --------------------------------------------
.community-banner {
  @include gradient-card($she-primary, $she-primary-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $she-space-6;
  color: #fff;
  position: relative;
  overflow: hidden;

  &::after {
    content: '💬';
    position: absolute;
    right: -10px;
    bottom: -20px;
    font-size: 140px;
    opacity: 0.1;
    transform: rotate(-15deg);
  }

  .banner-title {
    font-size: $she-font-size-2xl;
    font-weight: 800;
    margin-bottom: $she-space-1;
  }

  .banner-sub {
    font-size: $she-font-size-md;
    opacity: 0.95;
  }

  .banner-stats {
    display: flex;
    gap: $she-space-8;
    position: relative;
    z-index: 1;

    .stat-item {
      text-align: center;
      .stat-num { display: block; font-size: 32px; font-weight: 800; }
      .stat-label { font-size: 12px; opacity: 0.8; text-transform: uppercase; letter-spacing: 1px; }
    }
  }
}

// --------------------------------------------
// 话题卡片
// --------------------------------------------
.sticky-sidebar {
  position: sticky;
  top: $she-space-6;
}

.topics-card {
  .topics-list {
    margin-top: $she-space-4;
  }

  .topic-item {
    display: flex;
    align-items: center;
    gap: $she-space-4;
    padding: $she-space-3 $she-space-4;
    border-radius: $she-radius-lg;
    cursor: pointer;
    transition: all $she-transition-normal;
    margin-bottom: $she-space-2;
    border: 1px solid transparent;

    &:hover {
      background: $she-white;
      border-color: rgba($she-primary, 0.1);
      box-shadow: $she-shadow-sm;
      transform: translateX(5px);
    }

    &.active {
      background: $she-primary-bg;
      border-color: $she-primary-light;
      .topic-icon-box { background: $she-primary; color: #fff; }
      .topic-name { color: $she-primary; font-weight: 700; }
      .topic-arrow { opacity: 1; color: $she-primary; }
    }
  }

  .topic-icon-box {
    width: 32px;
    height: 32px;
    background: $she-bg;
    border-radius: 10px;
    @include flex-center;
    font-size: 16px;
    font-weight: 700;
    color: $she-muted;
    transition: all $she-transition-normal;
  }

  .topic-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
  .topic-name { font-size: $she-font-size-md; color: $she-text; font-weight: 600; }
  .topic-count { font-size: 11px; color: $she-muted; }
  .topic-arrow { color: $she-muted; opacity: 0; transform: translateX(-4px); transition: all $she-transition-fast; }
}

.community-rules {
  margin-top: $she-space-8;
  padding: $she-space-4;
  background: rgba($she-info, 0.05);
  border-radius: $she-radius-lg;
  border: 1px dashed $she-info;
  .rule-title { font-size: $she-font-size-sm; font-weight: 700; color: $she-info; margin-bottom: $she-space-2; }
  p { font-size: 11px; color: $she-sub; margin-bottom: 4px; line-height: 1.4; }
}

// --------------------------------------------
// 内容卡片
// --------------------------------------------
.content-card {
  .custom-tabs {
    :deep(.el-tabs__header) { margin-bottom: $she-space-6; }
    :deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: $she-border; }
  }
  .tab-trigger { display: flex; align-items: center; gap: 8px; font-size: 16px; font-weight: 700; }
  .content-header {
    @include flex-between;
    margin-bottom: $she-space-6;
    .header-left-side { display: flex; align-items: center; gap: $she-space-4; }
  }
}

// --------------------------------------------
// 帖子列表
// --------------------------------------------
.posts-list { display: flex; flex-direction: column; gap: $she-space-6; }
.post-card {
  padding: $she-space-6;
  background: $she-white;
  border-radius: $she-radius-2xl;
  cursor: pointer;
  transition: all $she-transition-normal;
  border: 1px solid $she-border;

  &:hover {
    transform: translateY(-4px);
    box-shadow: $she-shadow-lg;
    border-color: $she-primary-light;
  }

  .post-header { @include flex-between; margin-bottom: $she-space-4; }
  .post-user {
    display: flex;
    align-items: center;
    gap: $she-space-3;
    .user-avatar { @include flex-center; width: 44px; height: 44px; border-radius: 14px; color: #fff; font-size: 20px; font-weight: 700; box-shadow: $she-shadow-sm; }
    .user-meta { display: flex; flex-direction: column; gap: 2px; }
    .user-name { font-size: $she-font-size-md; font-weight: 700; color: $she-text; }
    .post-time { font-size: 12px; color: $she-muted; }
  }

  .post-body {
    margin-bottom: $she-space-4;
    .post-title { font-size: $she-font-size-xl; font-weight: 700; color: $she-title; margin-bottom: $she-space-2; }
    .post-content { font-size: $she-font-size-sm; color: $she-sub; line-height: 1.6; @include text-ellipsis(3); }
  }

  .post-actions {
    @include flex-between;
    padding-top: $she-space-4;
    border-top: 1px solid $she-bg;
    .action-group { display: flex; gap: $she-space-6; }
    .action-item {
      display: flex; align-items: center; gap: 6px; color: $she-muted; font-size: 13px; transition: all $she-transition-fast;
      &:hover { color: $she-primary; }
      &.active { color: $she-primary; font-weight: 700; .el-icon { animation: heartBeat 0.4s ease-in-out; } }
      .el-icon { font-size: 18px; }
    }
  }
}

@keyframes heartBeat { 0% { transform: scale(1); } 50% { transform: scale(1.3); } 100% { transform: scale(1); } }

// --------------------------------------------
// 问答
// --------------------------------------------
.qa-header-actions { margin-bottom: $she-space-6; }
.qa-card {
  position: relative; display: flex; padding: $she-space-5; background: $she-bg; border-radius: $she-radius-xl; margin-bottom: $she-space-4; cursor: pointer; transition: all $she-transition-normal; overflow: hidden;
  &:hover { background: #fff; box-shadow: $she-shadow-md; transform: scale(1.01); }
  .qa-status-tag { position: absolute; top: 0; right: 0; padding: 4px 12px; font-size: 10px; font-weight: 700; color: #fff; background: $she-muted; border-radius: 0 0 0 12px; &.resolved { background: $she-success; } }
  .qa-main { flex: 1; }
  .qa-title-row {
    display: flex; align-items: center; gap: 12px; margin-bottom: 12px;
    .qa-icon { width: 24px; height: 24px; background: $she-primary; color: #fff; border-radius: 6px; @include flex-center; font-size: 14px; font-weight: 800; }
    .qa-title { font-size: 16px; font-weight: 700; color: $she-title; margin: 0; }
  }
  .qa-preview { font-size: 14px; color: $she-sub; line-height: 1.5; margin-bottom: 12px; }
  .qa-footer { @include flex-between; .qa-stats { font-size: 12px; color: $she-muted; display: flex; align-items: center; gap: 8px; .dot { font-weight: 900; } } }
}

// --------------------------------------------
// 弹窗与通用
// --------------------------------------------
.animate-fade-in { @include fade-in; }
.animate-slide-up { @include slide-up; opacity: 0; }

@media (max-width: 992px) {
  .el-col-6, .el-col-18 { width: 100% !important; }
  .topics-card { margin-bottom: $she-space-4; position: static; }
}
</style>
