import router from '@/router'
import { useLoginUserStore } from '@/stores/loginUser'
import ACCESS_ENUM from './accessEnum'
import checkAccess from './checkAccess'

// 是否已完成首次自动登录
let firstFetchLoginUser = true

router.beforeEach(async (to) => {
  const loginUserStore = useLoginUserStore()
  // 页面刷新后，首次导航时先等后端返回用户信息，再做权限判断
  if (firstFetchLoginUser) {
    await loginUserStore.fetchLoginUser()
    firstFetchLoginUser = false
  }
  const loginUser = loginUserStore.loginUser
  const needAccess = (to.meta?.access as string) ?? ACCESS_ENUM.NOT_LOGIN
  // 要跳转的页面不需要登录，直接放行
  if (needAccess === ACCESS_ENUM.NOT_LOGIN) {
    return true
  }
  // 需要登录但没有登录，跳转登录页并记录来源
  if (!loginUser || !loginUser.userRole || loginUser.userRole === ACCESS_ENUM.NOT_LOGIN) {
    return {
      path: '/user/login',
      query: { redirect: to.fullPath },
    }
  }
  // 已登录但权限不足，跳转无权限页面
  if (!checkAccess(loginUser, needAccess)) {
    return '/noAuth'
  }
  return true
})