<script setup lang="ts">
// 生成类型标签：短文案用于卡片，长文案用于管理表格
const props = defineProps<{
  codeGenType?: string
  short?: boolean
}>()

const isHtml = () => props.codeGenType === 'html'

const text = () => {
  if (props.short) {
    return isHtml() ? '网页' : '网站'
  }
  return isHtml() ? '原生 HTML' : '原生多文件'
}
</script>

<template>
  <a-tag :color="isHtml() ? 'green' : 'blue'">{{ text() }}</a-tag>
</template>
