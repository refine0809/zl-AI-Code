<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { getAppPreviewUrl } from '@/utils/app'

const props = defineProps<{
  app: API.AppVO
}>()

// iframe 按 1280x800 渲染，再按卡片实际宽度等比缩放，实现网站缩略图效果
const DESIGN_WIDTH = 1280
const DESIGN_HEIGHT = 800

const coverRef = ref<HTMLElement>()
const scale = ref(0)
let resizeObserver: ResizeObserver | null = null

const previewUrl = () => getAppPreviewUrl(props.app)

onMounted(() => {
  if (!coverRef.value) {
    return
  }
  resizeObserver = new ResizeObserver((entries) => {
    const width = entries[0]?.contentRect.width
    if (width) {
      scale.value = width / DESIGN_WIDTH
    }
  })
  resizeObserver.observe(coverRef.value)
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <div ref="coverRef" class="app-cover">
    <img v-if="app.cover" class="app-cover-image" :src="app.cover" :alt="app.appName" />
    <iframe
      v-else-if="app.id"
      class="app-cover-frame"
      :src="previewUrl()"
      :style="{
        width: `${DESIGN_WIDTH}px`,
        height: `${DESIGN_HEIGHT}px`,
        transform: `scale(${scale})`,
      }"
      title="应用预览"
      loading="lazy"
      scrolling="no"
      tabindex="-1"
    />
    <span v-else class="app-cover-placeholder">{{ app.appName }}</span>
  </div>
</template>

<style scoped>
.app-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: linear-gradient(135deg, #e6f4ff 0%, #f2f3f5 100%);
}

.app-cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.app-cover-frame {
  position: absolute;
  top: 0;
  left: 0;
  border: none;
  transform-origin: top left;
  pointer-events: none;
}

.app-cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 0 20px;
  font-size: 20px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.45);
  text-align: center;
  word-break: break-all;
}
</style>
