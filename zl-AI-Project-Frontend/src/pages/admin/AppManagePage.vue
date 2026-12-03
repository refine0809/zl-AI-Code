<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import AppCover from '@/components/AppCover.vue'
import CodeGenTypeTag from '@/components/CodeGenTypeTag.vue'
import ImagePreviewModal from '@/components/ImagePreviewModal.vue'
import {
  deleteAppByAdmin,
  listAppVoByPageByAdmin,
  updateAppByAdmin,
} from '@/api/appController.ts'
import { confirmDelete } from '@/utils/confirm'
import { formatDateTime } from '@/utils/format'

const GOOD_APP_PRIORITY = 99

interface TableColumn {
  title: string
  dataIndex?: string
  key?: string
}

const columns: TableColumn[] = [
  {
    title: 'id',
    dataIndex: 'id',
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
  },
  {
    title: '应用封面',
    dataIndex: 'cover',
  },
  {
    title: '生成类型',
    dataIndex: 'codeGenType',
  },
  {
    title: '部署标识',
    dataIndex: 'deployKey',
  },
  {
    title: '优先级',
    dataIndex: 'priority',
  },
  {
    title: '创建用户',
    dataIndex: 'user',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '操作',
    key: 'action',
  },
]

const router = useRouter()

// 数据
const data = ref<API.AppVO[]>([])
const total = ref(0)

// 搜索表单（输入均为字符串，搜索时再转换类型）
const queryForm = reactive({
  id: '',
  appName: '',
  userId: '',
  deployKey: '',
  codeGenType: undefined as string | undefined,
  priority: undefined as number | undefined,
})

// 查询条件
const searchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

const fetchData = async () => {
  const res = await listAppVoByPageByAdmin({ ...searchParams })
  if (res.data.code === 0 && res.data.data) {
    data.value = res.data.data.records ?? []
    total.value = Number(res.data.data.totalRow ?? 0)
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

onMounted(() => {
  fetchData()
})

// 搜索
const doSearch = () => {
  searchParams.pageNum = 1
  searchParams.id = queryForm.id || undefined
  searchParams.appName = queryForm.appName || undefined
  searchParams.userId = queryForm.userId || undefined
  searchParams.deployKey = queryForm.deployKey || undefined
  searchParams.codeGenType = queryForm.codeGenType
  searchParams.priority = queryForm.priority
  fetchData()
}

// 编辑
const doEdit = (id?: string) => {
  if (!id) {
    return
  }
  router.push(`/app/edit/${id}`)
}

// 删除（需二次确认）
const doDelete = (id?: string) => {
  if (!id) {
    return
  }
  confirmDelete({
    title: '确认删除该应用？',
    onOk: async () => {
      const res = await deleteAppByAdmin({ id })
      if (res.data.code === 0) {
        message.success('删除成功')
        fetchData()
      } else {
        message.error('删除失败，' + res.data.message)
      }
    },
  })
}

// 设为精选（优先级设置为 99）
const doFeature = async (id?: string) => {
  if (!id) {
    return
  }
  const res = await updateAppByAdmin({ id, priority: GOOD_APP_PRIORITY })
  if (res.data.code === 0) {
    message.success('已设为精选')
    fetchData()
  } else {
    message.error('操作失败，' + res.data.message)
  }
}

// 封面大图预览
const previewVisible = ref(false)
const previewSrc = ref('')

const openPreview = (src?: string) => {
  if (!src) {
    return
  }
  previewSrc.value = src
  previewVisible.value = true
}

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    pageSizeOptions: ['10', '20', '50', '100'],
    showTotal: (value: number) => `共 ${value} 条`,
  }
})

const doTableChange = (page: { current?: number; pageSize?: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}
</script>

<template>
  <div id="appManagePage">
    <!-- 搜索表单 -->
    <a-form layout="inline" :model="queryForm" @finish="doSearch">
      <a-form-item label="id">
        <a-input v-model:value="queryForm.id" placeholder="输入 id" />
      </a-form-item>
      <a-form-item label="应用名称">
        <a-input v-model:value="queryForm.appName" placeholder="输入应用名称" />
      </a-form-item>
      <a-form-item label="用户 id">
        <a-input v-model:value="queryForm.userId" placeholder="输入用户 id" />
      </a-form-item>
      <a-form-item label="部署标识">
        <a-input v-model:value="queryForm.deployKey" placeholder="输入部署标识" />
      </a-form-item>
      <a-form-item label="生成类型">
        <a-select
          v-model:value="queryForm.codeGenType"
          style="width: 140px"
          placeholder="全部"
          allow-clear
        >
          <a-select-option value="html">原生 HTML</a-select-option>
          <a-select-option value="multi_file">原生多文件</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="优先级">
        <a-select
          v-model:value="queryForm.priority"
          style="width: 120px"
          placeholder="全部"
          allow-clear
        >
          <a-select-option :value="0">普通</a-select-option>
          <a-select-option :value="99">精选</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
      </a-form-item>
    </a-form>
    <a-divider />
    <!-- 表格 -->
    <a-table
      :columns="columns"
      :data-source="data"
      :pagination="pagination"
      row-key="id"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'cover'">
          <div
            class="cover-cell"
            :class="{ 'cover-clickable': record.cover }"
            @click="openPreview(record.cover)"
          >
            <AppCover :app="record" />
          </div>
        </template>
        <template v-else-if="column.dataIndex === 'codeGenType'">
          <CodeGenTypeTag :code-gen-type="record.codeGenType" />
        </template>
        <template v-else-if="column.dataIndex === 'priority'">
          <a-tag v-if="record.priority === GOOD_APP_PRIORITY" color="gold">精选</a-tag>
          <a-tag v-else>普通</a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'user'">
          {{ record.user?.userName ?? record.userId ?? '-' }}
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ formatDateTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space :size="8">
            <a-button @click="doEdit(record.id)">编辑</a-button>
            <a-button
              :disabled="record.priority === GOOD_APP_PRIORITY"
              @click="doFeature(record.id)"
            >
              精选
            </a-button>
            <a-button danger @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 封面预览弹层 -->
    <ImagePreviewModal v-model:open="previewVisible" :src="previewSrc" title="封面预览" alt="封面" />
  </div>
</template>

<style scoped>
#appManagePage {
  padding: 16px;
}

/* 有封面时鼠标变为手型，提示可点击 */
.cover-clickable {
  cursor: pointer;
}

/* 表格中的封面缩略图 */
.cover-cell {
  width: 96px;
  overflow: hidden;
  border-radius: 6px;
}
</style>
