<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div id="noAuthPage">
    <h2 class="title">无权限访问</h2>
    <div class="desc">抱歉，你没有权限访问该页面</div>
    <a-button type="primary" @click="router.push('/')">返回主页</a-button>
  </div>
</template>

<style scoped>
#noAuthPage {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 120px 0;
}

.title {
  margin: 0;
}

.desc {
  color: #bbb;
}
</style>