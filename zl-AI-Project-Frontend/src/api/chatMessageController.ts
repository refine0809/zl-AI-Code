import request from '@/request'

/** 获取应用对话历史 GET /app/chat/messages */
export async function listChatMessages(
  params: {
    /** 应用 id */
    appId: string
  },
  options?: Record<string, unknown>,
) {
  return request<API.BaseResponseChatMessageList>('/app/chat/messages', {
    method: 'GET',
    params: {
      ...params,
    },
    ...options,
  })
}
