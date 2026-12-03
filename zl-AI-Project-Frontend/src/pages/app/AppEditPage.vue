<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  getAppVoById,
  getAppVoByIdByAdmin,
  updateApp,
  updateAppByAdmin,
} from '@/api/appController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 后端 Long 类型 id 以字符串返回，避免 JS 大数精度丢失
const appId = String(route.params.id)
const appInfo = ref<API.AppVO>()
const loading = ref(false)
const saving = ref(false)

// 管理员可编辑封面、优先级，普通用户只能修改自己的应用名称
const isAdmin = computed(() => loginUserStore.loginUser.userRole === 'admin')

const formState = reactive({
  appName: '',
  priority: 0 as number | string | undefined,
})

const fetchAppInfo = async () => {
  if (!appId) {
    message.error('应用不存在')
    router.replace('/')
    return
  }
  loading.value = true
  try {
    const res = isAdmin.value
      ? await getAppVoByIdByAdmin({ id: appId })
      : await getAppVoById({ id: appId })
    if (res.data.code !== 0 || !res.data.data) {
      message.error('获取应用信息失败，' + res.data.message)
      return
    }
    const app = res.data.data
    // 普通用户只能编辑自己的应用
    if (!isAdmin.value && app.userId !== loginUserStore.loginUser.id) {
      message.error('只能编辑自己的应用')
      router.replace('/')
      return
    }
    appInfo.value = app
    formState.appName = app.appName ?? ''
    formState.priority = app.priority ?? 0
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formState.appName.trim()) {
    message.warning('请输入应用名称')
    return
  }
  saving.value = true
  try {
    const res = isAdmin.value
      ? await updateAppByAdmin({
          id: appId,
          appName: formState.appName.trim(),
          priority:
            formState.priority === undefined || formState.priority === ''
              ? undefined
              : Number(formState.priority),
        })
      : await updateApp({ id: appId, appName: formState.appName.trim() })
    if (res.data.code === 0) {
      message.success('保存成功')
      router.push(isAdmin.value ? '/admin/appManage' : '/')
    } else {
      message.error('保存失败，' + res.data.message)
    }
  } finally {
    saving.value = false
  }
}

onMounted(fetchAppInfo)
</script>

<template>
  <div id="appEditPage">
    <h2 class="title">应用信息修改</h2>
    <div class="desc">
      {{ isAdmin ? '管理员可修改任意应用的应用名称和优先级' : '普通用户只能修改自己的应用名称' }}
    </div>

    <a-spin :spinning="loading">
      <a-form :model="formState" layout="vertical" @finish="handleSubmit">
        <a-form-item label="初始提示词">
          <a-textarea :value="appInfo?.initPrompt" :rows="3" readonly />
        </a-form-item>
        <a-form-item
          label="应用名称"
          name="appName"
          :rules="[{ required: true, message: '请输入应用名称' }]"
        >
          <a-input v-model:value="formState.appName" placeholder="请输入应用名称" :maxlength="50" />
        </a-form-item>

        <template v-if="isAdmin">
          <a-form-item label="优先级" extra="优先级为 99 的应用会展示在首页精选案例中">
            <a-input-number v-model:value="formState.priority" :min="0" :max="99" style="width: 100%" />
          </a-form-item>
        </template>

        <a-form-item>
          <a-space :size="16">
            <a-button type="primary" html-type="submit" :loading="saving">保存</a-button>
            <a-button @click="router.back()">取消</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-spin>
  </div>
</template>

<style scoped>
#appEditPage {
  max-width: 560px;
  margin: 0 auto;
  padding: 24px 0;
}

.title {
  text-align: center;
  margin-bottom: 16px;
}

.desc {
  text-align: center;
  color: #bbb;
  margin-bottom: 16px;
}
</style>
