<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'

const route = useRoute()

// 主页、应用生成页需要占满整个内容区域，取消默认内边距
const isFullBleed = computed(() => Boolean(route.meta.fullBleed))
// 应用生成页需要占满一屏高度，不展示页脚
const showFooter = computed(() => !route.meta.hideFooter)
</script>

<template>
  <a-layout class="basic-layout">
    <a-layout-header class="basic-layout-header">
      <GlobalHeader />
    </a-layout-header>

    <a-layout-content class="basic-layout-content" :class="{ 'is-full-bleed': isFullBleed }">
      <router-view />
    </a-layout-content>

    <a-layout-footer v-if="showFooter" class="basic-layout-footer">
      <GlobalFooter />
    </a-layout-footer>
  </a-layout>
</template>

<style scoped>
.basic-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #f5f5f5;
}

.basic-layout-header {
  position: sticky;
  top: 0;
  z-index: 10;
  height: 64px;
  padding: 0;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.basic-layout-content {
  flex: 1;
  padding: 24px;
}

/* 主页、对话页等全宽页面 */
.basic-layout-content.is-full-bleed {
  padding: 0;
  min-height: 0;
}

.basic-layout-footer {
  padding: 16px 24px;
  background: transparent;
}

@media (max-width: 768px) {
  .basic-layout-content {
    padding: 16px;
  }
}
</style>