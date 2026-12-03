<script setup lang="ts">
defineProps<{
  open?: boolean
  src?: string
  title?: string
  alt?: string
}>()

const emit = defineEmits<{
  'update:open': [value: boolean]
}>()
</script>

<template>
  <a-modal
    :open="open"
    :title="title ?? '图片预览'"
    :footer="null"
    :width="520"
    centered
    @update:open="emit('update:open', $event)"
  >
    <img v-if="src" class="preview-image" :src="src" :alt="alt ?? '图片'" />
  </a-modal>
</template>

<style scoped>
.preview-image {
  display: block;
  width: 100%;
}
</style>
