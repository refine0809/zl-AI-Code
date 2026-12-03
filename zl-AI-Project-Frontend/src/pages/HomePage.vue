<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { ArrowUpOutlined, PaperClipOutlined, ThunderboltOutlined } from '@ant-design/icons-vue'
import logoUrl from '@/assets/logo.png'
import AppCard from '@/components/AppCard.vue'
import { addApp, listGoodAppVoByPage, listMyAppVoByPage } from '@/api/appController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { openDeployedApp } from '@/utils/app'

const SUGGESTIONS = ['波普风电商页面', '企业网站', '电商运营后台', '暗黑话题社区']
const PAGE_SIZE = 6

const router = useRouter()
const loginUserStore = useLoginUserStore()

const prompt = ref('')
const creating = ref(false)

// 创建应用并跳转到对话页，由对话页自动发送初始提示词
const createApp = async () => {
  const initPrompt = prompt.value.trim()
  if (!initPrompt) {
    message.warning('请先输入应用描述')
    return
  }
  if (!loginUserStore.loginUser.id) {
    router.push({ path: '/user/login', query: { redirect: '/' } })
    return
  }
  creating.value = true
  try {
    const res = await addApp({ initPrompt })
    if (res.data.code === 0 && res.data.data) {
      router.push({ path: `/app/chat/${res.data.data}`, query: { message: initPrompt } })
    } else {
      message.error('创建应用失败，' + res.data.message)
    }
  } finally {
    creating.value = false
  }
}

// 我的应用
const myApps = ref<API.AppVO[]>([])
const myTotal = ref(0)
const myLoading = ref(false)
const myQuery = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: PAGE_SIZE,
  appName: '',
})

const fetchMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    return
  }
  myLoading.value = true
  try {
    const res = await listMyAppVoByPage({ ...myQuery })
    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records ?? []
      myTotal.value = Number(res.data.data.totalRow ?? 0)
    } else {
      message.error('获取我的应用失败，' + res.data.message)
    }
  } finally {
    myLoading.value = false
  }
}

const searchMyApps = () => {
  myQuery.pageNum = 1
  fetchMyApps()
}

const changeMyPage = (page: number) => {
  myQuery.pageNum = page
  fetchMyApps()
}

// 精选应用
const goodApps = ref<API.AppVO[]>([])
const goodTotal = ref(0)
const goodLoading = ref(false)
const goodQuery = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: PAGE_SIZE,
  appName: '',
})

const fetchGoodApps = async () => {
  goodLoading.value = true
  try {
    const res = await listGoodAppVoByPage({ ...goodQuery })
    if (res.data.code === 0 && res.data.data) {
      goodApps.value = res.data.data.records ?? []
      goodTotal.value = Number(res.data.data.totalRow ?? 0)
    } else {
      message.error('获取精选应用失败，' + res.data.message)
    }
  } finally {
    goodLoading.value = false
  }
}

const searchGoodApps = () => {
  goodQuery.pageNum = 1
  fetchGoodApps()
}

const changeGoodPage = (page: number) => {
  goodQuery.pageNum = page
  fetchGoodApps()
}

const openApp = (id?: string) => {
  if (!id) {
    return
  }
  // view=1 表示查看详情，进入对话页时不自动发送初始提示词
  router.push({ path: `/app/chat/${id}`, query: { view: '1' } })
}

const handleComingSoon = () => {
  message.info('该功能暂未开放')
}

onMounted(() => {
  fetchGoodApps()
  fetchMyApps()
})
</script>

<template>
  <div id="homePage">
    <!-- 顶部：标题 + 提示词输入框 -->
    <section class="hero">
      <h1 class="hero-title">
        一句话
        <img class="hero-logo" :src="logoUrl" alt="logo" />
        呈所想
      </h1>
      <p class="hero-subtitle">与 AI 对话轻松创建应用和网站</p>

      <div class="prompt-card">
        <a-textarea
          v-model:value="prompt"
          class="prompt-input"
          placeholder="使用 NoCode 创建一个高效的小工具，帮我计算......"
          :bordered="false"
          :auto-size="{ minRows: 3, maxRows: 6 }"
          :maxlength="2000"
        />
        <div class="prompt-toolbar">
          <a-space :size="8">
            <a-button size="small" class="tool-button" @click="handleComingSoon">
              <template #icon><PaperClipOutlined /></template>
              上传
            </a-button>
            <a-button size="small" class="tool-button" @click="handleComingSoon">
              <template #icon><ThunderboltOutlined /></template>
              优化
            </a-button>
          </a-space>
          <a-button
            type="primary"
            shape="circle"
            class="send-button"
            :loading="creating"
            @click="createApp"
          >
            <template #icon><ArrowUpOutlined /></template>
          </a-button>
        </div>
      </div>

      <div class="suggestions">
        <button
          v-for="item in SUGGESTIONS"
          :key="item"
          class="suggestion"
          type="button"
          @click="prompt = item"
        >
          {{ item }}
        </button>
      </div>
    </section>

    <!-- 我的作品 -->
    <section class="app-section">
      <div class="section-header">
        <h2 class="section-title">我的作品</h2>
        <a-input-search
          v-if="loginUserStore.loginUser.id"
          v-model:value="myQuery.appName"
          class="section-search"
          placeholder="搜索应用名称"
          allow-clear
          @search="searchMyApps"
        />
      </div>

      <a-spin :spinning="myLoading">
        <div v-if="!loginUserStore.loginUser.id" class="section-empty">
          <a-empty description="登录后查看你创建的应用">
            <a-button type="primary" @click="router.push('/user/login')">去登录</a-button>
          </a-empty>
        </div>
        <div v-else-if="myApps.length === 0" class="section-empty">
          <a-empty description="还没有作品，输入一句话开始创建吧" />
        </div>
        <div v-else class="app-grid">
          <AppCard
            v-for="app in myApps"
            :key="app.id"
            :app="app"
            @open="openApp"
            @open-deployed="openDeployedApp"
          />
        </div>
      </a-spin>

      <div v-if="myTotal > (myQuery.pageSize ?? PAGE_SIZE)" class="section-pagination">
        <a-pagination
          :current="myQuery.pageNum"
          :page-size="myQuery.pageSize"
          :total="myTotal"
          size="small"
          @change="changeMyPage"
        />
      </div>
    </section>

    <!-- 精选案例 -->
    <section class="app-section app-section-last">
      <div class="section-header">
        <h2 class="section-title">精选案例</h2>
        <a-input-search
          v-model:value="goodQuery.appName"
          class="section-search"
          placeholder="搜索应用名称"
          allow-clear
          @search="searchGoodApps"
        />
      </div>

      <a-spin :spinning="goodLoading">
        <div v-if="goodApps.length === 0" class="section-empty">
          <a-empty description="暂无精选案例" />
        </div>
        <div v-else class="app-grid">
          <AppCard
            v-for="app in goodApps"
            :key="app.id"
            :app="app"
            show-author
            @open="openApp"
            @open-deployed="openDeployedApp"
          />
        </div>
      </a-spin>

      <div v-if="goodTotal > (goodQuery.pageSize ?? PAGE_SIZE)" class="section-pagination">
        <a-pagination
          :current="goodQuery.pageNum"
          :page-size="goodQuery.pageSize"
          :total="goodTotal"
          size="small"
          @change="changeGoodPage"
        />
      </div>
    </section>
  </div>
</template>

<style scoped>
#homePage {
  min-height: 100%;
  background: #fafafa;
}

/* 顶部横幅 */
.hero {
  padding: 64px 24px 48px;
  text-align: center;
  background: linear-gradient(165deg, #f7f8f8 0%, #eef7f6 30%, #b8ece6 70%, #7fd8e8 100%);
}

.hero-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin: 0;
  font-size: 52px;
  font-weight: 700;
  letter-spacing: 4px;
  color: #1f1f1f;
}

.hero-logo {
  width: 56px;
  height: 56px;
  border-radius: 14px;
}

.hero-subtitle {
  margin: 16px 0 0;
  font-size: 16px;
  color: rgba(0, 0, 0, 0.55);
}

/* 提示词输入卡片 */
.prompt-card {
  max-width: 860px;
  margin: 40px auto 0;
  padding: 20px 24px 16px;
  text-align: left;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
}

.prompt-input {
  padding: 0;
  font-size: 15px;
  box-shadow: none;
}

.prompt-input:hover,
.prompt-input:focus {
  box-shadow: none;
}

.prompt-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
}

.tool-button {
  color: rgba(0, 0, 0, 0.65);
  background: #f5f5f5;
  border: none;
}

.send-button {
  width: 40px;
  height: 40px;
}

/* 推荐提示词 */
.suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
  margin-top: 20px;
}

.suggestion {
  padding: 6px 16px;
  font-size: 14px;
  color: rgba(0, 0, 0, 0.65);
  cursor: pointer;
  background: #fff;
  border: none;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: color 0.2s, box-shadow 0.2s;
}

.suggestion:hover {
  color: #1677ff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

/* 应用列表区域 */
.app-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px 0;
}

.app-section-last {
  padding-bottom: 56px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.section-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
}

.section-search {
  width: 240px;
}

.section-empty {
  padding: 32px 0;
}

.section-pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
}

@media (max-width: 1024px) {
  .app-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .hero {
    padding: 40px 16px 32px;
  }

  .hero-title {
    gap: 10px;
    font-size: 34px;
    letter-spacing: 2px;
  }

  .hero-logo {
    width: 40px;
    height: 40px;
  }

  .app-section {
    padding: 28px 16px 0;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .section-search {
    width: 100%;
  }

  .section-title {
    font-size: 22px;
  }
}

@media (max-width: 640px) {
  .app-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
