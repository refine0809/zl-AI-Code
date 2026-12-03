import { API_BASE_URL } from '@/request'

/** 生成网站的文件访问地址：/static/{codeGenType}_{appId}/ */
export const getAppPreviewUrl = (app?: API.AppVO, version?: number) => {
  if (!app?.id) {
    return ''
  }
  const base = `${API_BASE_URL}/static/${app.codeGenType ?? 'multi_file'}_${app.id}/`
  return version === undefined ? base : `${base}?t=${version}`
}

/** 探测网站文件是否已生成（后端 CORS 未放行 HEAD，这里用 GET 探测） */
export const checkAppPreviewAvailable = async (app?: API.AppVO) => {
  const url = getAppPreviewUrl(app)
  if (!url) {
    return false
  }
  try {
    const res = await fetch(url, { method: 'GET', cache: 'no-store' })
    return res.ok
  } catch {
    return false
  }
}

/** 新窗口打开已部署的网站，地址为 {主机名}/{deployKey}/ */
export const openDeployedApp = (app?: API.AppVO) => {
  if (!app?.deployKey) {
    return
  }
  window.open(
    `${window.location.protocol}//${window.location.hostname}/${app.deployKey}/`,
    '_blank',
  )
}
