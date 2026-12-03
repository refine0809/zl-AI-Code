<script setup lang="ts">
import { computed, h, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { MenuProps } from 'ant-design-vue'
import { HomeOutlined, LogoutOutlined, UserOutlined } from '@ant-design/icons-vue'
import logoUrl from '@/assets/logo.png'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout } from '@/api/userController.ts'
import checkAccess from '@/access/checkAccess'

const SITE_TITLE = '个人 AI 零代码生成平台'

// 菜单配置项
const originItems: MenuProps['items'] = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '主页',
    title: '主页',
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/admin/appManage',
    label: '应用管理',
    title: '应用管理',
  },
  {
    key: '/about',
    label: '关于',
    title: '关于',
  },
]

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 过滤菜单项：根据路由 meta 的 hideInMenu 和 access 自动控制显隐
const filterMenus = (menus: MenuProps['items'] = []) => {
  return menus?.filter((menu) => {
    const menuKey = menu?.key as string
    const route = router.resolve(menuKey)
    if (route.meta?.hideInMenu) {
      return false
    }
    return checkAccess(loginUserStore.loginUser, route.meta?.access as string)
  })
}

// 展示在菜单的路由数组
const menuItems = computed<MenuProps['items']>(() => filterMenus(originItems))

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

// 用户注销
const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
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
      :items="menuItems"
      @click="handleMenuClick"
    />

    <div class="header-right">
      <div class="user-login-status">
        <div v-if="loginUserStore.loginUser.id">
          <a-dropdown>
            <a-space>
              <a-avatar :src="loginUserStore.loginUser.userAvatar || undefined">
                {{ loginUserStore.loginUser.userName?.charAt(0) ?? '无' }}
              </a-avatar>
              {{ loginUserStore.loginUser.userName ?? '无名' }}
            </a-space>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="router.push('/user/profile')">
                  <UserOutlined />
                  个人中心
                </a-menu-item>
                <a-menu-divider />
                <a-menu-item @click="doLogout">
                  <LogoutOutlined />
                  退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
        <div v-else>
          <a-button type="primary" href="/user/login">登录</a-button>
        </div>
      </div>
    </div>

    <a-dropdown class="header-mobile-menu" trigger="click" placement="bottomRight">
      <a-button>菜单</a-button>
      <template #overlay>
        <a-menu
          v-model:selectedKeys="selectedKeys"
          :items="menuItems"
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

.user-login-status {
  display: flex;
  align-items: center;
  white-space: nowrap;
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