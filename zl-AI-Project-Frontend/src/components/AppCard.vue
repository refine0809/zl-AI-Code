<script setup lang="ts">
import AppCover from '@/components/AppCover.vue'
import CodeGenTypeTag from '@/components/CodeGenTypeTag.vue'
import { formatRelativeTime } from '@/utils/format'

defineProps<{
  app: API.AppVO
  // 是否展示作者信息（精选案例使用）
  showAuthor?: boolean
}>()

const emit = defineEmits<{
  open: [id?: string]
  'open-deployed': [app: API.AppVO]
}>()
</script>

<template>
  <article class="app-card" @click="emit('open', app.id)">
    <div class="cover-wrapper">
      <AppCover :app="app" />
      <div class="cover-actions" @click.stop>
        <a-button
          v-if="app.deployKey"
          class="cover-action cover-action-dark"
          @click="emit('open-deployed', app)"
        >
          查看作品
        </a-button>
        <a-button class="cover-action" @click="emit('open', app.id)">查看对话</a-button>
      </div>
    </div>

    <div class="app-card-body">
      <div v-if="showAuthor" class="app-author">
        <a-avatar :size="32" :src="app.user?.userAvatar || undefined">
          {{ app.user?.userName?.charAt(0) ?? '无' }}
        </a-avatar>
        <h3 class="app-name">{{ app.appName }}</h3>
        <CodeGenTypeTag class="app-tag" :code-gen-type="app.codeGenType" short />
      </div>
      <h3 v-else class="app-name">{{ app.appName }}</h3>
      <p class="app-meta">
        {{
          showAuthor
            ? (app.user?.userName ?? '匿名用户')
            : `创建于 ${formatRelativeTime(app.createTime)}`
        }}
      </p>
    </div>
  </article>
</template>

<style scoped>
.app-card {
  overflow: hidden;
  cursor: pointer;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 16px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.app-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

/* 封面悬浮操作按钮：查看作品 / 查看对话 */
.cover-wrapper {
  position: relative;
}

.cover-actions {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: rgba(0, 0, 0, 0.2);
  opacity: 0;
  transition: opacity 0.2s;
}

.app-card:hover .cover-actions {
  opacity: 1;
}

.cover-action {
  min-width: 132px;
  height: 36px;
  font-weight: 500;
  color: #1f1f1f;
  background: #fff;
  border: none;
  border-radius: 18px;
}

.cover-action:hover {
  color: #1f1f1f;
  background: #f0f0f0;
}

.cover-action-dark,
.cover-action-dark:hover {
  color: #fff;
  background: #2b2b2b;
}

.cover-action-dark:hover {
  background: #000;
}

.app-card-body {
  padding: 16px;
}

.app-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.app-name {
  flex: 1;
  min-width: 0;
  margin: 0;
  overflow: hidden;
  font-size: 16px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-tag {
  flex-shrink: 0;
  margin-inline-end: 0;
}

.app-meta {
  margin: 8px 0 0;
  font-size: 13px;
  color: rgba(0, 0, 0, 0.45);
}
</style>
