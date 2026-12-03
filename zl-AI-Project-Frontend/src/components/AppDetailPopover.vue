<script setup lang="ts">
import { DeleteOutlined, EditOutlined, InfoCircleOutlined } from '@ant-design/icons-vue'
import { formatDateTime } from '@/utils/format'

defineProps<{
  app?: API.AppVO
  // 是否展示修改/删除操作（创建者或管理员）
  canManage?: boolean
  open?: boolean
}>()

const emit = defineEmits<{
  'update:open': [value: boolean]
  edit: []
  delete: []
}>()
</script>

<template>
  <a-popover :open="open" trigger="click" placement="bottomRight" @update:open="emit('update:open', $event)">
    <template #title>
      <div class="detail-title">应用详情</div>
    </template>
    <template #content>
      <div class="detail-content">
        <div class="detail-row">
          <span class="detail-label">创建者：</span>
          <div class="detail-user">
            <a-avatar :size="24" :src="app?.user?.userAvatar || undefined">
              {{ app?.user?.userName?.charAt(0) ?? '无' }}
            </a-avatar>
            <span>{{ app?.user?.userName ?? '未知用户' }}</span>
          </div>
        </div>
        <div class="detail-row">
          <span class="detail-label">创建时间：</span>
          <span>{{ formatDateTime(app?.createTime) }}</span>
        </div>
        <template v-if="canManage">
          <a-divider class="detail-divider" />
          <a-space :size="12">
            <a-button type="primary" @click="emit('edit')">
              <template #icon><EditOutlined /></template>
              修改
            </a-button>
            <a-button danger @click="emit('delete')">
              <template #icon><DeleteOutlined /></template>
              删除
            </a-button>
          </a-space>
        </template>
      </div>
    </template>
    <a-button>
      <template #icon><InfoCircleOutlined /></template>
      应用详情
    </a-button>
  </a-popover>
</template>

<style scoped>
.detail-title {
  font-size: 15px;
  font-weight: 600;
}

.detail-content {
  width: 264px;
  padding-top: 4px;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  color: rgba(0, 0, 0, 0.75);
}

.detail-label {
  flex-shrink: 0;
  color: rgba(0, 0, 0, 0.45);
}

.detail-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-divider {
  margin: 12px 0;
}
</style>
