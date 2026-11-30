<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import type { MenuProps } from 'ant-design-vue'
import logoUrl from '@/assets/logo.png'

interface MenuItem {
  key: string
  label: string
}

const SITE_TITLE = '个人 AI 零代码生成平台'

/**
 * 导航菜单配置，key 即对应路由地址
 */
const items: MenuItem[] = [
  { key: '/', label: '首页' },
  { key: '/about', label: '关于' },
]

const router = useRouter()

// 当前选中菜单，初始值取当前路由，保证刷新页面时高亮正确
const selectedKeys = ref<string[]>([router.currentRoute.value.path])

// 监听路由变化，同步更新菜单高亮
router.afterEach((to) => {
  selectedKeys.value = [to.path]
})

// 处理菜单点击
const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  selectedKeys.value = [key]
  // 跳转到对应页面
  if (key.startsWith('/')) {
    router.push(key)
  }
}
</script>

<template>
  <div class="global-header">
    <router-link class="header-left" to="/">
      <img class="header-logo" :src="logoUrl" alt="logo" />
      <span class="header-title">{{ SITE_TITLE }}</span>
    </router-link>

    <a-menu
      class="header-menu"
      v-model:selectedKeys="selectedKeys"
      mode="horizontal"
      :items="items"
      @click="handleMenuClick"
    />

    <div class="header-right">
      <a-button type="primary">登录</a-button>
    </div>

    <a-dropdown class="header-mobile-menu" trigger="click" placement="bottomRight">
      <a-button>菜单</a-button>
      <template #overlay>
        <a-menu
          v-model:selectedKeys="selectedKeys"
          :items="items"
          @click="handleMenuClick"
        />
      </template>
    </a-dropdown>
  </div>
</template>

<style scoped>
.global-header {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 100%;
  padding: 0 24px;
}

.header-left {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}

.header-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.88);
  white-space: nowrap;
}

.header-menu {
  flex: 1;
  min-width: 0;
  border-bottom: none;
  background: transparent;
}

.header-right {
  flex-shrink: 0;
  margin-left: auto;
}

.header-mobile-menu {
  display: none;
  flex-shrink: 0;
  margin-left: auto;
}

@media (max-width: 768px) {
  .global-header {
    padding: 0 16px;
  }

  .header-menu {
    display: none;
  }

  .header-mobile-menu {
    display: inline-block;
  }

  .header-title {
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

@media (max-width: 576px) {
  .header-title {
    display: none;
  }
}
</style>