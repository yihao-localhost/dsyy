<template>
  <div class="content-factory">
    <el-tabs v-model="activeTab" type="card" class="factory-tabs">

      <!-- ===== Tab 1: AI文案生成 ===== -->
      <el-tab-pane label="✍️ AI文案生成" name="copy">
        <el-row :gutter="20">
          <!-- AI生成区 -->
          <el-col :span="10">
            <el-card shadow="hover">
              <template #header><b>🤖 AI智能文案生成</b></template>
              <el-form :model="genForm" label-width="80px">
                <el-form-item label="商品">
                  <el-select v-model="genForm.productId" placeholder="选择关联商品" clearable filterable style="width:100%">
                    <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="文案类型">
                  <el-select v-model="genForm.contentType" style="width:100%">
                    <el-option label="商品描述" value="PRODUCT_DESC" />
                    <el-option label="广告文案" value="AD_COPY" />
                    <el-option label="社交媒体贴文" value="SOCIAL_POST" />
                    <el-option label="邮件营销" value="EMAIL" />
                  </el-select>
                </el-form-item>
                <el-form-item label="关键词">
                  <el-input v-model="genForm.keywords" placeholder="输入产品卖点关键词，逗号分隔" />
                </el-form-item>
                <el-button type="primary" :loading="generating" @click="generate" style="width:100%">
                  ✨ 生成文案
                </el-button>
              </el-form>

              <div v-if="generatedContent" class="generated-box">
                <div class="gen-header">
                  <span>生成结果</span>
                  <el-button size="small" type="success" @click="saveContent">保存到文案库</el-button>
                </div>
                <div class="gen-text">{{ generatedContent }}</div>
              </div>
            </el-card>
          </el-col>

          <!-- 文案列表 -->
          <el-col :span="14">
            <el-card shadow="hover">
              <template #header>
                <div style="display:flex;justify-content:space-between;align-items:center">
                  <b>📝 文案库</b>
                  <el-select v-model="listQuery.contentType" placeholder="类型筛选" clearable size="small" style="width:160px" @change="loadList">
                    <el-option label="商品描述" value="PRODUCT_DESC" />
                    <el-option label="广告文案" value="AD_COPY" />
                    <el-option label="社交贴文" value="SOCIAL_POST" />
                    <el-option label="邮件营销" value="EMAIL" />
                  </el-select>
                </div>
              </template>

              <div v-for="item in contentList" :key="item.id" class="content-item">
                <div class="content-header">
                  <el-tag size="small" :type="ctColor[item.contentType]">{{ ctMap[item.contentType] }}</el-tag>
                  <span class="content-title">{{ item.title || '无标题' }}</span>
                  <el-tag v-if="item.status==='PUBLISHED'" size="small" type="success">已发布</el-tag>
                  <el-tag v-else size="small" type="info">草稿</el-tag>
                </div>
                <div class="content-body">{{ item.content }}</div>
                <div class="content-footer">
                  <span class="time">{{ item.createdAt }}</span>
                  <span>
                    <el-button v-if="item.status==='DRAFT'" size="small" type="primary" @click="publishContent(item)">发布</el-button>
                    <el-button size="small" @click="copyText(item.content)">复制</el-button>
                    <el-button size="small" type="danger" plain @click="handleDelete(item, 'copy')">删除</el-button>
                  </span>
                </div>
              </div>
              <el-empty v-if="!contentList.length" description="暂无文案" />
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- ===== Tab 2: AI宣传图片生成（新增功能） ===== -->
      <el-tab-pane label="🖼️ AI宣传图片" name="image">
        <el-row :gutter="20">

          <!-- 左侧：生成配置 -->
          <el-col :span="10">
            <el-card shadow="hover">
              <template #header><b>🎨 AI智能宣传图生成</b></template>
              <el-form :model="imgForm" label-width="90px" label-position="left">

                <!-- 关联商品（可选） -->
                <el-form-item label="关联商品">
                  <el-select
                    v-model="imgForm.productId"
                    placeholder="选择商品（可选，自动填充提示词）"
                    clearable filterable style="width:100%"
                    @change="onProductChange"
                  >
                    <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
                  </el-select>
                </el-form-item>

                <!-- 上传产品图片（参考图） -->
                <el-form-item label="参考图片">
                  <el-upload
                    class="product-uploader"
                    :show-file-list="false"
                    :before-upload="beforeUpload"
                    :http-request="handleUpload"
                    accept="image/jpeg,image/png,image/webp"
                    drag
                  >
                    <div v-if="imgForm.uploadedImgUrl" class="upload-preview">
                      <img :src="imgForm.uploadedImgUrl" class="preview-img" />
                      <div class="preview-mask">
                        <el-icon><RefreshRight /></el-icon>
                        <span>重新上传</span>
                      </div>
                    </div>
                    <div v-else class="upload-placeholder">
                      <el-icon class="upload-icon"><UploadFilled /></el-icon>
                      <div class="upload-tip">拖拽或点击上传产品图片</div>
                      <div class="upload-sub">JPG / PNG / WEBP，≤5MB</div>
                    </div>
                  </el-upload>
                  <div v-if="uploading" class="upload-progress">
                    <el-progress :percentage="uploadProgress" :stroke-width="6" />
                  </div>
                </el-form-item>

                <!-- 图片风格快选 -->
                <el-form-item label="图片风格">
                  <div class="style-tags">
                    <el-tag
                      v-for="s in stylePresets"
                      :key="s.label"
                      :type="imgForm.selectedStyle === s.label ? 'primary' : 'info'"
                      class="style-tag"
                      effect="plain"
                      @click="applyStyle(s)"
                    >{{ s.label }}</el-tag>
                  </div>
                </el-form-item>

                <!-- 提示词 -->
                <el-form-item label="提示词">
                  <el-input
                    v-model="imgForm.prompt"
                    type="textarea"
                    :rows="4"
                    placeholder="描述你想要的宣传图效果，例如：高端简约风格的商品展示图，白色背景，专业摄影级别"
                    maxlength="500"
                    show-word-limit
                  />
                </el-form-item>

                <!-- 反向提示词 -->
                <el-form-item label="排除内容">
                  <el-input
                    v-model="imgForm.negativePrompt"
                    placeholder="不想出现的内容，如：模糊、变形、低质量"
                  />
                </el-form-item>

                <!-- 分辨率 -->
                <el-form-item label="图片比例">
                  <el-radio-group v-model="imgForm.resolution" size="small">
                    <el-radio-button value="1024:1024">1:1 方图</el-radio-button>
                    <el-radio-button value="1280:720">16:9 横</el-radio-button>
                    <el-radio-button value="720:1280">9:16 竖</el-radio-button>
                    <el-radio-button value="768:1024">3:4 竖</el-radio-button>
                  </el-radio-group>
                </el-form-item>

                <el-button
                  type="primary"
                  :loading="imgGenerating"
                  @click="generateImage"
                  style="width:100%;margin-top:4px"
                  :disabled="!imgForm.prompt"
                >
                  🎨 生成宣传图
                </el-button>
              </el-form>

              <!-- 生成结果预览 -->
              <div v-if="generatedImageUrl" class="img-result-box">
                <div class="gen-header">
                  <span>生成结果</span>
                  <div style="display:flex;gap:8px">
                    <el-button size="small" @click="downloadImage">⬇ 下载</el-button>
                    <el-button size="small" type="success" @click="saveImage">保存到图库</el-button>
                  </div>
                </div>
                <div class="img-preview-wrap">
                  <img :src="generatedImageUrl" class="result-img" @error="onImgError" />
                </div>
                <div class="img-prompt-hint">Prompt：{{ imgForm.prompt }}</div>
              </div>

              <!-- 生成中骨架屏 -->
              <div v-if="imgGenerating" class="img-skeleton">
                <el-skeleton animated>
                  <template #template>
                    <el-skeleton-item variant="image" style="width:100%;height:280px;border-radius:8px" />
                  </template>
                </el-skeleton>
                <div class="generating-tip">🎨 AI 正在绘制中，约需 10~30 秒...</div>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧：图库列表 -->
          <el-col :span="14">
            <el-card shadow="hover">
              <template #header>
                <div style="display:flex;justify-content:space-between;align-items:center">
                  <b>🖼️ 宣传图库</b>
                  <el-select
                    v-model="imgListQuery.status"
                    placeholder="状态筛选"
                    clearable size="small"
                    style="width:130px"
                    @change="loadImageList"
                  >
                    <el-option label="全部" value="" />
                    <el-option label="草稿" value="DRAFT" />
                    <el-option label="已发布" value="PUBLISHED" />
                  </el-select>
                </div>
              </template>

              <!-- 空状态 -->
              <el-empty v-if="!imageList.length" description="暂无宣传图" :image-size="80">
                <el-button type="primary" size="small" @click="$refs.imgGenForm?.scrollIntoView()">
                  去生成第一张
                </el-button>
              </el-empty>

              <!-- 图片瀑布网格 -->
              <div v-else class="image-grid">
                <div v-for="item in imageList" :key="item.id" class="img-card">
                  <div class="img-wrap">
                    <img
                      :src="item.content"
                      :alt="item.title"
                      class="grid-img"
                      @error="onImgError"
                      @click="previewImg(item)"
                    />
                    <div class="img-overlay">
                      <el-icon @click="previewImg(item)"><ZoomIn /></el-icon>
                    </div>
                    <el-tag
                      class="img-status-tag"
                      :type="item.status === 'PUBLISHED' ? 'success' : 'info'"
                      size="small"
                      effect="dark"
                    >{{ item.status === 'PUBLISHED' ? '已发布' : '草稿' }}</el-tag>
                  </div>
                  <div class="img-info">
                    <div class="img-title" :title="item.title">{{ item.title || '无标题' }}</div>
                    <div class="img-prompt" :title="item.keywords">{{ item.keywords || '-' }}</div>
                    <div class="img-footer">
                      <span class="time">{{ item.createdAt }}</span>
                      <div class="img-actions">
                        <el-button
                          v-if="item.status === 'DRAFT'"
                          size="small" type="primary"
                          @click="publishImage(item)"
                        >发布</el-button>
                        <el-button size="small" @click="downloadImageFromUrl(item.content, item.title)">
                          下载
                        </el-button>
                        <el-button size="small" type="danger" plain @click="handleDelete(item, 'image')">删除</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 分页 -->
              <div v-if="imgTotal > imgPageSize" style="margin-top:16px;text-align:center">
                <el-pagination
                  v-model:current-page="imgPage"
                  :page-size="imgPageSize"
                  :total="imgTotal"
                  layout="prev, pager, next"
                  @current-change="loadImageList"
                />
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>

    <!-- 图片大图预览 dialog -->
    <el-dialog v-model="previewVisible" width="680px" :title="previewItem?.title || '图片预览'" align-center>
      <img :src="previewItem?.content" style="width:100%;border-radius:8px" />
      <div style="margin-top:12px;font-size:13px;color:#606266">
        <b>Prompt：</b>{{ previewItem?.keywords || '-' }}
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button
          v-if="previewItem?.status === 'DRAFT'"
          type="primary"
          @click="publishImage(previewItem); previewVisible = false"
        >发布</el-button>
        <el-button @click="downloadImageFromUrl(previewItem?.content, previewItem?.title)">下载</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, RefreshRight, ZoomIn } from '@element-plus/icons-vue'
import request from '@/utils/request'

// ===================== 公共 =====================
const router = useRouter()
const activeTab = ref('copy')
const products = ref([])

const ctMap = { PRODUCT_DESC: '商品描述', AD_COPY: '广告文案', SOCIAL_POST: '社交贴文', EMAIL: '邮件营销' }
const ctColor = { PRODUCT_DESC: '', AD_COPY: 'danger', SOCIAL_POST: 'warning', EMAIL: 'success' }

onMounted(async () => {
  const res = await request.get('/products', { params: { page: 1, size: 100 } })
  products.value = res.data.records
  loadList()
  loadImageList()
})

// ===================== Tab1：文案 =====================
const genForm = ref({ productId: null, contentType: 'AD_COPY', keywords: '' })
const generating = ref(false)
const generatedContent = ref('')
const contentList = ref([])
const listQuery = ref({ contentType: null })

async function generate() {
  generating.value = true
  generatedContent.value = ''
  try {
    const res = await request.post('/marketing/generate', genForm.value)
    generatedContent.value = res.data
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || 'AI生成失败或超时，请稍后重试')
  } finally {
    generating.value = false
  }
}

async function saveContent() {
  const product = products.value.find(p => p.id === genForm.value.productId)
  await request.post('/marketing', {
    productId: genForm.value.productId,
    contentType: genForm.value.contentType,
    keywords: genForm.value.keywords,
    title: product ? `${product.name} - ${ctMap[genForm.value.contentType]}` : ctMap[genForm.value.contentType],
    content: generatedContent.value,
    status: 'DRAFT',
    aiModel: 'ai-generated',
  })
  ElMessage.success('已保存')
  loadList()
}

async function loadList() {
  const params = { 
    page: 1, 
    size: 50, 
    notContentType: 'PROMO_IMAGE',
    ...listQuery.value 
  }
  const res = await request.get('/marketing', { params })
  contentList.value = res.data.records
}

async function publishContent(item) {
  await request.put(`/marketing/${item.id}/publish`)
  ElMessage.success('文案已发布，即将跳转到平台渠道页面')
  loadList()
  item.status = 'PUBLISHED'
  setTimeout(() => router.push('/channels'), 1200)
}

function copyText(text) {
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制到剪贴板')
}

// ===================== Tab2：图片 =====================
const imgForm = ref({
  productId: null,
  prompt: '',
  negativePrompt: '低质量，模糊，变形，水印，文字，丑陋',
  resolution: '1024:1024',
  uploadedImgUrl: null,
  selectedStyle: '',
})
const imgGenerating = ref(false)
const generatedImageUrl = ref('')
const uploading = ref(false)
const uploadProgress = ref(0)

// 图库列表
const imageList = ref([])
const imgListQuery = ref({ status: '' })
const imgPage = ref(1)
const imgPageSize = ref(12)
const imgTotal = ref(0)

// 预览
const previewVisible = ref(false)
const previewItem = ref(null)

// 风格预设
const stylePresets = [
  { label: '电商白底', prompt: '专业电商产品图，纯白色背景，商品居中，高清细节，商业摄影级别' },
  { label: '场景展示', prompt: '真实生活场景，自然光线，温馨氛围，生活化陈列，高质量摄影' },
  { label: '简约高端', prompt: '极简主义风格，高端大气，浅灰渐变背景，精致光影，奢侈品摄影质感' },
  { label: '活动促销', prompt: '节日促销氛围，活泼鲜艳色彩，喜庆装饰元素，视觉冲击力强' },
  { label: '小红书风', prompt: '小红书博主风格，粉嫩色调，精致布景，ins风，柔和光线，氛围感' },
  { label: '科技感', prompt: '未来科技风格，蓝紫渐变背景，光效粒子，高科技感，数字化视觉' },
]

function applyStyle(s) {
  imgForm.value.selectedStyle = s.label
  // 将风格描述追加/替换到 prompt
  const base = imgForm.value.prompt.split('，风格：')[0]
  imgForm.value.prompt = base ? `${base}，风格：${s.prompt}` : s.prompt
}

function onProductChange(productId) {
  if (!productId) return
  const p = products.value.find(x => x.id === productId)
  if (p) {
    imgForm.value.prompt = `${p.name}产品宣传图，突出${p.tags || '产品特色'}，色彩鲜明醒目，极具视觉吸引力，高质量商业摄影`
  }
}

// 上传前校验
function beforeUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只支持 JPG/PNG/WEBP 格式'); return false }
  if (!isLt5M) { ElMessage.error('图片大小不能超过 5MB'); return false }
  return true
}

// 自定义上传：直接本地预览
function handleUpload({ file }) {
  uploading.value = true
  uploadProgress.value = 0
  const reader = new FileReader()
  // 模拟进度
  const timer = setInterval(() => {
    if (uploadProgress.value < 90) uploadProgress.value += 15
  }, 80)
  
  reader.onload = (e) => {
    clearInterval(timer)
    uploadProgress.value = 100
    imgForm.value.uploadedImgUrl = e.target.result
    uploading.value = false
    ElMessage.success('参考图片已加载，可辅助描述宣传图效果')
    
    if (!imgForm.value.prompt) {
      imgForm.value.prompt = '基于参考图产品，生成高质量电商宣传图，色彩醒目，极具吸引力，光影质感高级，白色背景，专业商品摄影'
    }
  }
  reader.readAsDataURL(file)
}

async function generateImage() {
  if (!imgForm.value.prompt) {
    ElMessage.warning('请输入提示词')
    return
  }
  imgGenerating.value = true
  generatedImageUrl.value = ''
  try {
    const res = await request.post('/marketing/image/generate', {
      prompt: imgForm.value.prompt,
      negativePrompt: imgForm.value.negativePrompt,
      resolution: imgForm.value.resolution,
      base64Image: imgForm.value.uploadedImgUrl 
    })
    generatedImageUrl.value = res.data
    ElMessage.success('图片生成成功！')
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '图片生成失败，请稍后重试')
  } finally {
    imgGenerating.value = false
  }
}

async function saveImage() {
  if (!generatedImageUrl.value) return
  const product = products.value.find(p => p.id === imgForm.value.productId)
  const title = product
    ? `${product.name} - 宣传图`
    : `宣传图_${new Date().toLocaleDateString()}`
  await request.post('/marketing/image/save', {
    productId: imgForm.value.productId,
    title,
    prompt: imgForm.value.prompt,
    imageUrl: generatedImageUrl.value,
  })
  ElMessage.success('已保存到图库')
  loadImageList()
}

function downloadImage() {
  if (generatedImageUrl.value) {
    downloadImageFromUrl(generatedImageUrl.value, `宣传图_${Date.now()}`)
  }
}

async function downloadImageFromUrl(url, filename) {
  if (!url) return
  try {
    const cleanUrl = url.replace(/\\u0026/g, '&')
    
    const res = await request.get('/marketing/image/proxy-download', {
      params: { url: cleanUrl },
      responseType: 'blob'
    })
    
    const blobUrl = URL.createObjectURL(res.data || res)
    const a = document.createElement('a')
    a.href = blobUrl
    a.download = (filename || 'promo_image').replace(/[\\/:*?"<>|]/g, '_') + '.jpg'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(blobUrl)
  } catch (e) {
    console.error('下载失败:', e)
    ElMessage.error('下载失败，请右键图片另存为')
  }
}

async function loadImageList() {
  const params = {
    page: imgPage.value,
    size: imgPageSize.value,
    contentType: 'PROMO_IMAGE',
  }
  if (imgListQuery.value.status) params.status = imgListQuery.value.status
  const res = await request.get('/marketing', { params })
  imageList.value = res.data.records
  imgTotal.value = res.data.total
}

async function publishImage(item) {
  await request.put(`/marketing/image/${item.id}/publish`)
  ElMessage.success('图片已发布，即将跳转到平台渠道页面')
  loadImageList()
  item.status = 'PUBLISHED'
  setTimeout(() => router.push('/channels'), 1200)
}

function previewImg(item) {
  previewItem.value = item
  previewVisible.value = true
}

function onImgError(e) {
  console.error('图片加载失败:', e.target?.src)
  ElMessage.error('图片加载失败：' + (e.target?.src || '未知地址'))
}

async function handleDelete(item, type) {
  try {
    // 弹出确认框
    await ElMessageBox.confirm(
      `确定要删除这条${type === 'copy' ? '文案记录' : '宣传图片'}吗？`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    // 调用后端接口进行删除
    await request.delete(`/marketing/${item.id}`)
    
    ElMessage.success('删除成功')

    // 刷新对应的列表
    if (type === 'copy') {
      loadList() // 刷新文案库
    } else {
      loadImageList() // 刷新图片库
    }
  } catch (e) {
    // 如果用户点击取消，不报错
    if (e !== 'cancel') {
      console.error('删除失败:', e)
      ElMessage.error('删除操作异常')
    }
  }
}
</script>

<style scoped>
.content-factory { padding: 0; }
.factory-tabs :deep(.el-tabs__header) { margin-bottom: 16px; }

/* ===== 上传区 ===== */
.product-uploader { width: 100%; }
.product-uploader :deep(.el-upload) { width: 100%; }
.product-uploader :deep(.el-upload-dragger) {
  width: 100%;
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  padding: 0;
  overflow: hidden;
}
.upload-placeholder { display: flex; flex-direction: column; align-items: center; gap: 6px; color: #909399; }
.upload-icon { font-size: 32px; color: #c0c4cc; }
.upload-tip { font-size: 13px; color: #606266; }
.upload-sub { font-size: 11px; color: #c0c4cc; }
.upload-preview { position: relative; width: 100%; height: 100%; }
.preview-img { width: 100%; height: 140px; object-fit: contain; }
.preview-mask {
  position: absolute; inset: 0;
  background: rgba(0,0,0,.45);
  display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  color: #fff; font-size: 13px; gap: 4px;
  opacity: 0; transition: opacity .2s;
}
.upload-preview:hover .preview-mask { opacity: 1; }
.upload-progress { margin-top: 8px; }

/* ===== 风格标签 ===== */
.style-tags { display: flex; flex-wrap: wrap; gap: 6px; }
.style-tag { cursor: pointer; transition: all .2s; }
.style-tag:hover { opacity: .85; }

/* ===== 生成结果 ===== */
.generated-box { margin-top: 20px; background: #f0f9ff; border-radius: 8px; padding: 16px; }
.gen-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; font-weight: bold; }
.gen-text { line-height: 1.8; color: #303133; font-size: 14px; }

.img-result-box { margin-top: 20px; background: #f5f7ff; border-radius: 10px; padding: 16px; }
.img-preview-wrap { text-align: center; margin: 12px 0; }
.result-img { max-width: 100%; max-height: 320px; border-radius: 8px; box-shadow: 0 4px 16px rgba(0,0,0,.12); }
.img-prompt-hint { font-size: 12px; color: #909399; margin-top: 8px; line-height: 1.5;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

.img-skeleton { margin-top: 20px; }
.generating-tip { text-align: center; color: #909399; font-size: 13px; margin-top: 12px; }

/* ===== 文案列表 ===== */
.content-item { border-bottom: 1px solid #eee; padding: 14px 0; }
.content-item:last-child { border-bottom: none; }
.content-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.content-title { font-weight: 500; flex: 1; }
.content-body { font-size: 13px; color: #606266; line-height: 1.7; margin-bottom: 8px;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.content-footer { display: flex; justify-content: space-between; align-items: center; }
.time { font-size: 12px; color: #c0c4cc; }

/* ===== 图片网格 ===== */
.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}
.img-card {
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #ebeef5;
  transition: box-shadow .2s, transform .2s;
  background: #fafafa;
}
.img-card:hover { box-shadow: 0 6px 20px rgba(0,0,0,.1); transform: translateY(-2px); }
.img-wrap { position: relative; aspect-ratio: 1/1; overflow: hidden; background: #f0f0f0; }
.grid-img { width: 100%; height: 100%; object-fit: cover; cursor: pointer; transition: transform .3s; }
.img-card:hover .grid-img { transform: scale(1.04); }
.img-overlay {
  position: absolute; inset: 0;
  background: rgba(0,0,0,.35);
  display: flex; align-items: center; justify-content: center;
  opacity: 0; transition: opacity .2s; cursor: pointer;
  color: #fff; font-size: 26px;
}
.img-wrap:hover .img-overlay { opacity: 1; }
.img-status-tag { position: absolute; top: 6px; right: 6px; }
.img-info { padding: 10px 10px 8px; }
.img-title { font-size: 13px; font-weight: 500; color: #303133;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 4px; }
.img-prompt { font-size: 11px; color: #909399;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 6px; }
.img-footer { display: flex; flex-direction: column; gap: 6px; }
.img-actions { display: flex; gap: 4px; flex-wrap: wrap; }
</style>