import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'

type MessageType = 'success' | 'info' | 'warning' | 'error'

const showMessage = (message: string, type: MessageType = 'info') => {
  return ElMessage({
    message,
    type,
    grouping: true,
    duration: 2500,
  })
}

const showNotification = (title: string, message: string, type: MessageType = 'info') => {
  return ElNotification({
    title,
    message,
    type,
    duration: 3500,
  })
}

export const feedback = {
  info: (message: string) => showMessage(message, 'info'),
  success: (message: string) => showMessage(message, 'success'),
  warning: (message: string) => showMessage(message, 'warning'),
  error: (message: string) => showMessage(message, 'error'),
  notify: (title: string, message: string, type: MessageType = 'info') =>
    showNotification(title, message, type),
  confirm: async (
    message: string,
    title = '提示',
    options?: { confirmButtonText?: string; cancelButtonText?: string; type?: MessageType },
  ) => {
    await ElMessageBox.confirm(message, title, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: options?.type ?? 'warning',
      ...options,
    })
  },
}

export const useFeedback = () => feedback
