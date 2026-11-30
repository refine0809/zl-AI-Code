<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { message } from 'ant-design-vue'
import { updateMyUser } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'

const loginUserStore = useLoginUserStore()

// 只提交可修改的字段，账号、角色、密码不在这里
const formState = reactive<API.UserUpdateRequest>({
  userName: '',
  userAvatar: '',
  userProfile: '',
})

onMounted(() => {
  const { userName, userAvatar, userProfile } = loginUserStore.loginUser
  formState.userName = userName
  formState.userAvatar = userAvatar
  formState.userProfile = userProfile
})

/**
 * 保存个人信息
 */
const handleSubmit = async () => {
  const res = await updateMyUser({
    userName: formState.userName,
    userAvatar: formState.userAvatar,
    userProfile: formState.userProfile,
  })
  if (res.data.code === 0) {
    // 重新拉取用户信息，顶部栏同步更新
    await loginUserStore.fetchLoginUser()
    message.success('保存成功')
  } else {
    message.error('保存失败，' + res.data.message)
  }
}
</script>

<template>
  <div id="userProfilePage">
    <h2 class="title">个人中心</h2>
    <div class="desc">修改昵称、头像和个人简介</div>
    <a-form :model="formState" layout="vertical" @finish="handleSubmit">
      <a-form-item label="账号">
        <span class="readonly-text">{{ loginUserStore.loginUser.userAccount ?? '-' }}</span>
      </a-form-item>
      <a-form-item
        label="用户名"
        name="userName"
        :rules="[{ required: true, message: '请输入用户名' }]"
      >
        <a-input v-model:value="formState.userName" placeholder="请输入用户名" />
      </a-form-item>
      <a-form-item label="头像地址" name="userAvatar">
        <a-input v-model:value="formState.userAvatar" placeholder="请输入头像图片地址" />
      </a-form-item>
      <a-form-item label="头像预览">
        <a-avatar :size="64" :src="formState.userAvatar || undefined">
          {{ formState.userName?.charAt(0) ?? '无' }}
        </a-avatar>
      </a-form-item>
      <a-form-item label="简介" name="userProfile">
        <a-textarea
          v-model:value="formState.userProfile"
          placeholder="介绍一下自己吧"
          :rows="4"
          :maxlength="512"
          show-count
        />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">保存</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<style scoped>
#userProfilePage {
  max-width: 480px;
  margin: 0 auto;
  padding: 24px 0;
}

.title {
  text-align: center;
  margin-bottom: 16px;
}

.desc {
  text-align: center;
  color: #bbb;
  margin-bottom: 16px;
}

.readonly-text {
  color: rgba(0, 0, 0, 0.45);
}
</style>