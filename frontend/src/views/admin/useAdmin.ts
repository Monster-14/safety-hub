import { ElMessageBox } from 'element-plus'
import { ref } from 'vue'
import { HttpError } from '../../api/http'

export function useAdminAction() {
  const error = ref('')
  const loading = ref(false)

  async function run(action: () => Promise<void>) {
    error.value = ''
    try {
      await action()
    } catch (reason) {
      error.value = reason instanceof HttpError ? reason.message : '操作失败'
    }
  }

  async function confirmRemove(name: string) {
    try {
      await ElMessageBox.confirm(`删除「${name}」后不能恢复`, '删除', {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      })
      return true
    } catch {
      return false
    }
  }

  return { error, loading, run, confirmRemove }
}
