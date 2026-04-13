<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="ch in channelOverview" :key="ch.channel.id">
        <el-card shadow="hover" class="channel-card" :class="{ active: selectedChannel === ch.channel.id }"
          @click="selectChannel(ch.channel.id)">
          
          <div class="edit-icon-btn" @click.stop="openEditChannel(ch)">
            ⚙️ 调整粉丝
          </div>

          <div class="ch-icon">{{ platformEmoji[ch.channel.platform] || '📱' }}</div>
          <div class="ch-name">{{ ch.channel.name }}</div>
          <div class="ch-account">@{{ ch.channel.accountName }}</div>
          <div class="ch-stats">
            <span>粉丝 {{ formatNum(ch.channel.followersCount) }}</span>
            <span>发布 {{ ch.postCount }}篇</span>
          </div>
          <div class="ch-stats">
            <span>浏览 {{ formatNum(ch.totalViews) }}</span>
            <span>转化 {{ ch.totalConversions }}单</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top:20px">
      <template #header>
        <div style="display:flex; justify-content:space-between; align-items:center">
          <span>发布记录</span>
          <div style="display: flex; gap: 10px;">
            <el-button type="success" size="small" plain :disabled="!selectedChannel" @click="goToPublishPage">
              前往发布页面
            </el-button>
            <el-button type="primary" size="small" :disabled="!selectedChannel" @click="openPostDialog">
              新增发布
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="posts" v-loading="loadingPosts" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="viewsCount" label="浏览量" width="90" />
        <el-table-column prop="likesCount" label="点赞" width="80" />
        <el-table-column prop="commentsCount" label="评论" width="80" />
        <el-table-column prop="sharesCount" label="分享" width="80" />
        <el-table-column prop="conversions" label="转化" width="80">
          <template #default="{ row }"><b style="color:#67C23A">{{ row.conversions }}</b></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status==='PUBLISHED' ? 'success' : 'info'">
              {{ row.status==='PUBLISHED' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishedAt" label="发布时间" width="170" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="info" link @click="openDetailDialog(row)">详情</el-button>
            <el-button size="small" type="primary" link @click="openEditPostDialog(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!posts.length && !loadingPosts" description="请选择渠道查看或暂无数据" />
    </el-card>

    <!-- 新增发布弹窗 -->
    <el-dialog v-model="postDialogVisible" title="新增渠道发布记录" width="560px" :close-on-click-modal="false">
      <el-form :model="postForm" :rules="rules" ref="postFormRef" label-width="90px">
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入帖子标题" />
        </el-form-item>
        <el-form-item label="帖子链接">
          <el-input v-model="postForm.postUrl" placeholder="请输入帖子链接（可选）" />
        </el-form-item>
        <el-form-item label="帖子内容">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入帖子正文内容（可选）"
          />
        </el-form-item>
        <el-form-item label="发布状态" prop="status">
          <el-radio-group v-model="postForm.status">
            <el-radio value="DRAFT">草稿</el-radio>
            <el-radio value="PUBLISHED">直接发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="发布时间" prop="publishedAt" v-if="postForm.status === 'PUBLISHED'">
          <el-date-picker
            v-model="postForm.publishedAt"
            type="datetime"
            placeholder="请选择真实发布时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-divider content-position="left">初始数据（可选）</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="浏览量">
              <el-input-number v-model="postForm.viewsCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="点赞数">
              <el-input-number v-model="postForm.likesCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="评论数">
              <el-input-number v-model="postForm.commentsCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分享数">
              <el-input-number v-model="postForm.sharesCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="转化单数">
              <el-input-number v-model="postForm.conversions" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="postDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPost" @click="submitPost">确定提交</el-button>
      </template>
    </el-dialog>

    <!-- 修改发布记录弹窗 -->
    <el-dialog v-model="editPostDialogVisible" title="修改发布记录" width="600px" :close-on-click-modal="false">
      <el-form :model="editPostForm" :rules="rules" ref="editPostFormRef" label-width="90px">
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="editPostForm.title" placeholder="请输入帖子标题" />
        </el-form-item>
        <el-form-item label="帖子链接">
          <el-input v-model="editPostForm.postUrl" placeholder="请输入帖子链接（可选）" />
        </el-form-item>
        <el-form-item label="帖子内容">
          <el-input
            v-model="editPostForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入帖子正文内容（可选）"
          />
        </el-form-item>
        <el-form-item label="发布状态" prop="status">
          <el-radio-group v-model="editPostForm.status">
            <el-radio value="DRAFT">草稿</el-radio>
            <el-radio value="PUBLISHED">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="发布时间" prop="publishedAt" v-if="editPostForm.status === 'PUBLISHED'">
          <el-date-picker
            v-model="editPostForm.publishedAt"
            type="datetime"
            placeholder="请选择真实发布时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-divider content-position="left">各项数据调整</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="浏览量">
              <el-input-number v-model="editPostForm.viewsCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="点赞数">
              <el-input-number v-model="editPostForm.likesCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="评论数">
              <el-input-number v-model="editPostForm.commentsCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分享数">
              <el-input-number v-model="editPostForm.sharesCount" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="转化单数">
              <el-input-number v-model="editPostForm.conversions" :min="0" style="width:100%" controls-position="right"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="editPostDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingEditPost" @click="submitEditPost">保存修改</el-button>
      </template>
    </el-dialog>

    <!-- 调整粉丝弹窗 -->
    <el-dialog v-model="channelDialogVisible" title="调整渠道粉丝数" width="400px" :close-on-click-modal="false">
      <el-form :model="channelForm" label-width="80px" @submit.prevent>
        <el-form-item label="粉丝数">
          <el-input-number v-model="channelForm.followersCount" :min="0" style="width:100%" controls-position="right" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="channelDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingChannel" @click="submitChannelEdit">保存修改</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="发布记录详情" width="520px" :close-on-click-modal="true">
      <el-descriptions :column="2" border size="small" v-if="detailPost">
        <el-descriptions-item label="帖子标题" :span="2">
          {{ detailPost.title || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="帖子链接" :span="2">
          <el-link v-if="detailPost.postUrl" :href="detailPost.postUrl" target="_blank" type="primary">
            {{ detailPost.postUrl }}
          </el-link>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="帖子内容" :span="2">
          <span style="white-space: pre-wrap;">{{ detailPost.content || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="发布状态">
          <el-tag size="small" :type="detailPost.status === 'PUBLISHED' ? 'success' : 'info'">
            {{ detailPost.status === 'PUBLISHED' ? '已发布' : '草稿' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">
          {{ detailPost.publishedAt || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="浏览量">
          <b>{{ formatNum(detailPost.viewsCount) }}</b>
        </el-descriptions-item>
        <el-descriptions-item label="点赞数">
          <b>{{ formatNum(detailPost.likesCount) }}</b>
        </el-descriptions-item>
        <el-descriptions-item label="评论数">
          <b>{{ formatNum(detailPost.commentsCount) }}</b>
        </el-descriptions-item>
        <el-descriptions-item label="分享数">
          <b>{{ formatNum(detailPost.sharesCount) }}</b>
        </el-descriptions-item>
        <el-descriptions-item label="转化单数" :span="2">
          <b style="color:#67C23A; font-size:16px">{{ detailPost.conversions ?? 0 }}</b> 单
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ detailPost.createdAt || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="switchToEdit">去编辑</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const platformEmoji = { WECHAT: '💬', DOUYIN: '🎵', XIAOHONGSHU: '📕', WEIBO: '🔴', BILIBILI: '📺' }
const channelOverview = ref([])
const selectedChannel = ref(null)
const posts = ref([])
const loadingPosts = ref(false)

const rules = {
  title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }],
  publishedAt: [{ required: true, message: '请选择发布时间', trigger: 'change' }]
}

function getCurrentTime() {
  const d = new Date()
  const pad = (n) => n < 10 ? '0' + n : n
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

onMounted(() => {
  loadOverview()
})

async function loadOverview() {
  const res = await request.get('/channels/overview')
  channelOverview.value = res.data
}

async function selectChannel(id) {
  selectedChannel.value = id
  loadingPosts.value = true
  try {
    const res = await request.get(`/channels/${id}/posts`)
    posts.value = res.data
  } finally {
    loadingPosts.value = false
  }
}

function goToPublishPage() {
  const currentCh = channelOverview.value.find(c => c.channel.id === selectedChannel.value)
  if (!currentCh) return
  const urlMap = {
    'XIAOHONGSHU': 'https://creator.xiaohongshu.com/publish/publish',
    'DOUYIN': 'https://creator.douyin.com/creator-micro/home',
    'WECHAT': 'https://mp.weixin.qq.com/',
    'WEIBO': 'https://weibo.com/',
    'BILIBILI': 'https://member.bilibili.com/platform/upload/text/new-article'
  }
  window.open(urlMap[currentCh.channel.platform], '_blank')
}

// ================= 新增发布记录 =================
const postDialogVisible = ref(false)
const savingPost = ref(false)
const postFormRef = ref(null)
const postForm = ref({
  title: '', postUrl: '', content: '', status: 'DRAFT', publishedAt: null,
  viewsCount: 0, likesCount: 0, commentsCount: 0, sharesCount: 0, conversions: 0
})

function openPostDialog() {
  postForm.value = {
    title: '', postUrl: '', content: '', status: 'DRAFT', publishedAt: getCurrentTime(),
    viewsCount: 0, likesCount: 0, commentsCount: 0, sharesCount: 0, conversions: 0
  }
  postDialogVisible.value = true
  if (postFormRef.value) postFormRef.value.clearValidate()
}

async function submitPost() {
  if (!selectedChannel.value) return
  await postFormRef.value.validate()
  savingPost.value = true
  try {
    const payload = { ...postForm.value }
    if (payload.publishedAt) payload.publishedAt = payload.publishedAt.replace('T', ' ')
    if (payload.status === 'DRAFT') payload.publishedAt = null
    await request.post(`/channels/${selectedChannel.value}/posts`, payload)
    ElMessage.success('新增记录成功')
    postDialogVisible.value = false
    selectChannel(selectedChannel.value)
    loadOverview()
    if (payload.status === 'PUBLISHED') {
      setTimeout(() => goToPublishPage(), 600)
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '新增失败，请重试')
  } finally {
    savingPost.value = false
  }
}

// ================= 修改单条发布记录 =================
const editPostDialogVisible = ref(false)
const savingEditPost = ref(false)
const editPostFormRef = ref(null)
const editPostForm = ref({})
let originalPostStatus = ''

function openEditPostDialog(row) {
  editPostForm.value = { ...row }
  if (!editPostForm.value.publishedAt) {
    editPostForm.value.publishedAt = getCurrentTime()
  }
  originalPostStatus = row.status
  editPostDialogVisible.value = true
  if (editPostFormRef.value) editPostFormRef.value.clearValidate()
}

async function submitEditPost() {
  await editPostFormRef.value.validate()
  savingEditPost.value = true
  try {
    const payload = { ...editPostForm.value }
    if (payload.publishedAt) payload.publishedAt = payload.publishedAt.replace('T', ' ')
    if (payload.createdAt)   payload.createdAt   = payload.createdAt.replace('T', ' ')
    if (payload.updatedAt)   payload.updatedAt   = payload.updatedAt.replace('T', ' ')
    if (payload.status === 'DRAFT') payload.publishedAt = null
    await request.put(`/channels/posts/${payload.id}`, payload)
    ElMessage.success('发布记录修改成功')
    editPostDialogVisible.value = false
    selectChannel(selectedChannel.value)
    loadOverview()
    if (originalPostStatus !== 'PUBLISHED' && payload.status === 'PUBLISHED') {
      ElMessage.info('状态已更新为发布，即将跳转网页...')
      setTimeout(() => goToPublishPage(), 800)
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '修改失败，请检查后端接口')
  } finally {
    savingEditPost.value = false
  }
}

// ================= 详情弹窗 =================
const detailDialogVisible = ref(false)
const detailPost = ref(null)

function openDetailDialog(row) {
  detailPost.value = { ...row }
  detailDialogVisible.value = true
}

function switchToEdit() {
  detailDialogVisible.value = false
  openEditPostDialog(detailPost.value)
}

// ================= 修改渠道粉丝数 =================
const channelDialogVisible = ref(false)
const savingChannel = ref(false)
const channelForm = ref({ id: null, followersCount: 0 })

function openEditChannel(chObj) {
  channelForm.value = {
    id: chObj.channel.id,
    followersCount: chObj.channel.followersCount || 0
  }
  channelDialogVisible.value = true
}

async function submitChannelEdit() {
  savingChannel.value = true
  try {
    await request.put(`/channels/${channelForm.value.id}`, channelForm.value)
    ElMessage.success('粉丝数调整成功')
    channelDialogVisible.value = false
    loadOverview()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '保存失败，请检查后端接口是否支持')
  } finally {
    savingChannel.value = false
  }
}

function formatNum(n) {
  if (!n) return '0'
  return n >= 10000 ? (n / 10000).toFixed(1) + 'w' : n.toLocaleString()
}
</script>

<style scoped>
.channel-card { position: relative; cursor: pointer; text-align: center; transition: all 0.3s; margin-bottom: 16px; }
.channel-card:hover, .channel-card.active { border-color: #409EFF; box-shadow: 0 4px 12px rgba(64,158,255,0.2); }

.edit-icon-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 8px;
  border-radius: 12px;
  transition: all 0.2s;
}
.edit-icon-btn:hover {
  color: #409EFF;
  background: #ecf5ff;
}

.ch-icon { font-size: 32px; margin-bottom: 8px; }
.ch-name { font-size: 15px; font-weight: bold; color: #303133; }
.ch-account { font-size: 12px; color: #909399; margin-bottom: 10px; }
.ch-stats { display: flex; justify-content: space-around; font-size: 12px; color: #606266; margin-top: 6px; }
</style>