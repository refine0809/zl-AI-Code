<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  ArrowUpOutlined,
  DownOutlined,
  ExportOutlined,
  PaperClipOutlined,
  ReloadOutlined,
  ThunderboltOutlined,
} from '@ant-design/icons-vue'
import logoUrl from '@/assets/logo.png'
import { API_BASE_URL } from '@/request'
import AppDetailPopover from '@/components/AppDetailPopover.vue'
import {
  deleteApp,
  deleteAppByAdmin,
  deployApp,
  getAppVoById,
} from '@/api/appController.ts'
import { listChatMessages } from '@/api/chatMessageController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { checkAppPreviewAvailable, getAppPreviewUrl } from '@/utils/app'
import { confirmDelete } from '@/utils/confirm'

interface ChatMessage {
  role: 'user' | 'ai'
  content: string
}

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 后端 Long 类型 id 以字符串返回，避免 JS 大数精度丢失
const appId = String(route.params.id)
const appInfo = ref<API.AppVO>()

const messages = ref<ChatMessage[]>([])
const inputMessage = ref('')
const isGenerating = ref(false)
const messageListRef = ref<HTMLElement>()

// 右侧网站预览，生成完成后才展示
const showPreview = ref(false)
const previewVersion = ref(0)

// 部署
const deploying = ref(false)
const deployUrl = ref('')
const deployVisible = ref(false)

const isOwner = computed(() => {
  const userId = loginUserStore.loginUser.id
  return Boolean(userId) && appInfo.value?.userId === userId
})

// 应用详情浮窗
const detailVisible = ref(false)
const isAdmin = computed(() => loginUserStore.loginUser.userRole === 'admin')
const canManage = computed(() => isOwner.value || isAdmin.value)

const goEditApp = () => {
  detailVisible.value = false
  router.push(`/app/edit/${appId}`)
}

const handleDeleteApp = () => {
  confirmDelete({
    title: '确认删除该应用？',
    onOk: async () => {
      // 管理员删除他人的应用调用管理员接口
      const deleteApi = isOwner.value ? deleteApp : deleteAppByAdmin
      const res = await deleteApi({ id: appId })
      if (res.data.code === 0) {
        message.success('删除成功')
        router.push('/')
      } else {
        message.error('删除失败，' + res.data.message)
      }
    },
  })
}

const previewUrl = computed(() => getAppPreviewUrl(appInfo.value, previewVersion.value))

// 获取应用信息
const fetchAppInfo = async () => {
  const res = await getAppVoById({ id: appId })
  if (res.data.code === 0 && res.data.data) {
    appInfo.value = res.data.data
  } else {
    message.error('获取应用信息失败，' + res.data.message)
  }
}

// 加载历史对话（仅创建者和管理员可见）
const fetchHistory = async () => {
  if (!isOwner.value && !isAdmin.value) {
    return
  }
  try {
    const res = await listChatMessages({ appId })
    if (res.data.code === 0 && res.data.data) {
      messages.value = res.data.data.map((item) => ({
        role: item.messageType === 'user' ? 'user' : 'ai',
        content: item.content ?? '',
      }))
      await scrollToBottom()
    }
  } catch {
    // 历史加载失败不影响正常对话
  }
}

const scrollToBottom = async () => {
  await nextTick()
  const container = messageListRef.value
  if (container) {
    container.scrollTop = container.scrollHeight
  }
}

let eventSource: EventSource | null = null

const closeEventSource = () => {
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
}

// 通过 SSE 与 AI 对话生成代码
const sendMessage = (rawContent: string) => {
  const content = rawContent.trim()
  if (!content || isGenerating.value || !appInfo.value) {
    return
  }
  if (!isOwner.value) {
    message.warning('仅应用创建者可以与 AI 对话')
    return
  }
  const aiMessage: ChatMessage = { role: 'ai', content: '' }
  messages.value.push({ role: 'user', content }, aiMessage)
  inputMessage.value = ''
  isGenerating.value = true
  showPreview.value = false
  scrollToBottom()

  const url = `${API_BASE_URL}/app/chat/gen/code?appId=${appId}&message=${encodeURIComponent(content)}`
  const es = new EventSource(url, { withCredentials: true })
  eventSource = es

  es.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data) as { d?: string }
      if (data.d) {
        aiMessage.content += data.d
        scrollToBottom()
      }
    } catch {
      // 忽略非 JSON 数据片段
    }
  }

  // 流式接口全部返回，刷新并展示网站预览
  es.addEventListener('done', () => {
    closeEventSource()
    isGenerating.value = false
    previewVersion.value += 1
    showPreview.value = true
  })

  es.onerror = () => {
    if (es.readyState === EventSource.CLOSED) {
      return
    }
    closeEventSource()
    isGenerating.value = false
    if (!aiMessage.content) {
      aiMessage.content = '生成失败，请稍后重试'
    }
    message.error('生成中断，请检查登录状态后重试')
  }
}

const handleSend = () => {
  sendMessage(inputMessage.value)
}

const handlePressEnter = (event: KeyboardEvent) => {
  if (event.shiftKey) {
    return
  }
  event.preventDefault()
  handleSend()
}

const handleComingSoon = () => {
  message.info('该功能暂未开放')
}

const refreshPreview = () => {
  previewVersion.value += 1
  showPreview.value = true
}

// 探测生成结果是否已存在
const checkPreviewAvailable = () => checkAppPreviewAvailable(appInfo.value)

// 手动预览前先确认网站文件已生成，避免展示 404 页面
const openPreviewPanel = async () => {
  if (!(await checkPreviewAvailable())) {
    message.warning('暂无可预览的网站，请先与 AI 对话生成代码')
    return
  }
  refreshPreview()
}

const openPreviewInNewTab = () => {
  if (previewUrl.value) {
    window.open(previewUrl.value, '_blank')
  }
}

// 部署应用
const handleDeploy = async () => {
  if (!appId) {
    return
  }
  deploying.value = true
  try {
    const res = await deployApp({ appId })
    if (res.data.code === 0 && res.data.data) {
      deployUrl.value = res.data.data
      deployVisible.value = true
    } else {
      message.error('部署失败，' + res.data.message)
    }
  } finally {
    deploying.value = false
  }
}

const copyDeployUrl = async () => {
  try {
    await navigator.clipboard.writeText(deployUrl.value)
    message.success('已复制部署地址')
  } catch {
    message.error('复制失败，请手动复制')
  }
}

onMounted(async () => {
  await fetchAppInfo()
  // 回显历史对话
  await fetchHistory()
  // 已有生成结果时，进入页面直接展示右侧预览
  if (await checkPreviewAvailable()) {
    showPreview.value = true
  }
  // view=1 表示查看详情，不自动发送初始提示词
  const isViewMode = route.query.view === '1'
  // 从主页创建应用后携带的初始提示词，进入页面自动发送
  const initMessage = route.query.message
  if (!isViewMode && typeof initMessage === 'string' && initMessage.trim() && isOwner.value) {
    await router.replace(route.path)
    sendMessage(initMessage)
  }
})

onUnmounted(closeEventSource)
</script>

<template>
  <div id="appChatPage">
    <!-- 顶部栏 -->
    <header class="chat-header">
      <div class="app-info">
        <img class="app-logo" :src="logoUrl" alt="logo" />
        <a-dropdown>
          <span class="app-name">
            {{ appInfo?.appName ?? '加载中...' }}
            <DownOutlined class="app-name-arrow" />
          </span>
          <template #overlay>
            <a-menu>
              <a-menu-item @click="router.push(`/app/edit/${appId}`)">修改应用信息</a-menu-item>
              <a-menu-item @click="router.push('/')">返回主页</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </div>
      <a-space :size="12">
        <AppDetailPopover
          v-model:open="detailVisible"
          :app="appInfo"
          :can-manage="canManage"
          @edit="goEditApp"
          @delete="handleDeleteApp"
        />
        <a-button
          type="primary"
          class="deploy-button"
          :loading="deploying"
          :disabled="!isOwner"
          @click="handleDeploy"
        >
          部署
        </a-button>
      </a-space>
    </header>

    <!-- 核心内容区域 -->
    <div class="chat-body">
      <!-- 左侧对话区域 -->
      <section class="chat-panel">
        <div ref="messageListRef" class="message-list">
          <div v-if="messages.length === 0" class="chat-empty">
            <img class="chat-empty-logo" :src="logoUrl" alt="logo" />
            <p class="chat-empty-title">和我聊聊你想创建的网站</p>
            <p class="chat-empty-desc">描述越详细，生成的页面越符合预期</p>
          </div>

          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="message-item"
            :class="msg.role === 'user' ? 'message-user' : 'message-ai'"
          >
            <a-avatar v-if="msg.role === 'ai'" :size="28" :src="logoUrl" />
            <div class="message-bubble">
              <template v-if="msg.content">{{ msg.content }}</template>
              <span v-else-if="isGenerating && index === messages.length - 1" class="typing">
                正在生成中...
              </span>
            </div>
          </div>
        </div>

        <!-- 用户消息输入框 -->
        <div class="chat-input">
          <a-tooltip :title="isOwner ? '' : '无法在别人的作品下对话哦~'">
            <a-textarea
              v-model:value="inputMessage"
              class="chat-textarea"
              :placeholder="
                isOwner ? '描述越详细，页面越具体，可以一步一步完善生成效果' : '无法在别人的作品下对话哦~'
              "
              :bordered="false"
              :auto-size="{ minRows: 2, maxRows: 5 }"
              :disabled="!isOwner || isGenerating"
              :maxlength="2000"
              @press-enter="handlePressEnter"
            />
          </a-tooltip>
          <div class="chat-input-toolbar">
            <a-space :size="8">
              <a-button size="small" class="tool-button" :disabled="isGenerating" @click="handleComingSoon">
                <template #icon><PaperClipOutlined /></template>
                上传
              </a-button>
              <a-button size="small" class="tool-button" :disabled="isGenerating" @click="handleComingSoon">
                <template #icon><ThunderboltOutlined /></template>
                优化
              </a-button>
            </a-space>
            <a-button
              type="primary"
              shape="circle"
              class="send-button"
              :loading="isGenerating"
              :disabled="!isOwner || !inputMessage.trim()"
              @click="handleSend"
            >
              <template #icon><ArrowUpOutlined /></template>
            </a-button>
          </div>
        </div>
      </section>

      <!-- 右侧网页展示区域 -->
      <section class="preview-panel">
        <template v-if="showPreview">
          <div class="preview-header">
            <span class="preview-title">生成效果</span>
            <a-space :size="8">
              <a-button size="small" @click="refreshPreview">
                <template #icon><ReloadOutlined /></template>
                刷新
              </a-button>
              <a-button size="small" @click="openPreviewInNewTab">
                <template #icon><ExportOutlined /></template>
                新窗口打开
              </a-button>
            </a-space>
          </div>
          <iframe class="preview-frame" :src="previewUrl" title="应用预览" />
        </template>
        <div v-else class="preview-empty">
          <a-spin v-if="isGenerating" size="large" />
          <p class="preview-empty-text">
            {{ isGenerating ? '正在生成网站，请稍候...' : '网站生成完成后将在此展示效果' }}
          </p>
          <a-button v-if="!isGenerating" @click="openPreviewPanel">预览已有网站</a-button>
        </div>
      </section>
    </div>

    <!-- 部署成功弹窗 -->
    <a-modal v-model:open="deployVisible" title="部署成功" :footer="null" :width="560">
      <p class="deploy-tip">应用已部署，可通过以下地址访问：</p>
      <div class="deploy-url">
        <a-input :value="deployUrl" readonly />
        <a-button type="primary" @click="copyDeployUrl">复制</a-button>
      </div>
      <a class="deploy-link" :href="deployUrl" target="_blank" rel="noopener noreferrer">
        在新窗口打开
      </a>
    </a-modal>
  </div>
</template>

<style scoped>
#appChatPage {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 64px);
  background: #fff;
}

/* 顶部栏 */
.chat-header {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 20px;
  border-bottom: 1px solid #f0f0f0;
}

.app-info {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.app-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
}

.app-name {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  overflow: hidden;
  font-size: 15px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.88);
  cursor: pointer;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-name-arrow {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.45);
}

.deploy-button {
  flex-shrink: 0;
}

/* 核心内容 */
.chat-body {
  display: flex;
  flex: 1;
  min-height: 0;
}

/* 左侧对话区 */
.chat-panel {
  display: flex;
  flex: 0 0 40%;
  flex-direction: column;
  min-width: 360px;
  min-height: 0;
  border-right: 1px solid #f0f0f0;
}

.message-list {
  flex: 1;
  min-height: 0;
  padding: 20px;
  overflow-y: auto;
}

.chat-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
}

.chat-empty-logo {
  width: 56px;
  height: 56px;
  border-radius: 14px;
}

.chat-empty-title {
  margin: 16px 0 4px;
  font-size: 16px;
  font-weight: 600;
}

.chat-empty-desc {
  margin: 0;
  font-size: 13px;
  color: rgba(0, 0, 0, 0.45);
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.message-user {
  justify-content: flex-end;
}

.message-bubble {
  max-width: 85%;
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
  border-radius: 12px;
}

.message-ai .message-bubble {
  background: #f7f8fa;
  border: 1px solid #f0f0f0;
  border-top-left-radius: 2px;
}

.message-user .message-bubble {
  background: #e6f4ff;
  border-top-right-radius: 2px;
}

.typing {
  color: rgba(0, 0, 0, 0.45);
}

/* 输入框 */
.chat-input {
  flex-shrink: 0;
  margin: 0 16px 16px;
  padding: 12px 16px 10px;
  border: 1px solid #f0f0f0;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}

.chat-textarea {
  padding: 0;
  box-shadow: none;
}

.chat-textarea:hover,
.chat-textarea:focus {
  box-shadow: none;
}

.chat-input-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.tool-button {
  color: rgba(0, 0, 0, 0.65);
  background: #f5f5f5;
  border: none;
}

.send-button {
  width: 36px;
  height: 36px;
}

/* 右侧预览区 */
.preview-panel {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  background: #f5f5f5;
}

.preview-header {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 16px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.88);
}

.preview-frame {
  flex: 1;
  width: 100%;
  min-height: 0;
  background: #fff;
  border: none;
}

.preview-empty {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.preview-empty-text {
  margin: 0;
  color: rgba(0, 0, 0, 0.45);
}

/* 部署弹窗 */
.deploy-tip {
  margin-bottom: 12px;
  color: rgba(0, 0, 0, 0.65);
}

.deploy-url {
  display: flex;
  gap: 8px;
}

.deploy-link {
  display: inline-block;
  margin-top: 12px;
}

@media (max-width: 900px) {
  .chat-panel {
    flex: 1;
    min-width: 0;
    border-right: none;
  }

  .preview-panel {
    display: none;
  }
}
</style>
