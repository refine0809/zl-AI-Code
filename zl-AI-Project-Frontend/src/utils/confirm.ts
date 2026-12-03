import { Modal } from 'ant-design-vue'

interface ConfirmDeleteOptions {
  title: string
  content?: string
  onOk: () => Promise<void> | void
}

/** 删除操作的统一二次确认弹窗 */
export const confirmDelete = ({ title, content, onOk }: ConfirmDeleteOptions) => {
  Modal.confirm({
    title,
    content: content ?? '删除后不可恢复，确定要删除吗？',
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    onOk,
  })
}
