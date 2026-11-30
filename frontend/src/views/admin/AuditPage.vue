<template>
  <section class="panel">
    <div class="panel-head"><h1>操作日志</h1></div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="createdAt" label="时间" width="180" />
      <el-table-column prop="action" label="动作" width="180" />
      <el-table-column prop="targetType" label="对象" width="140" />
      <el-table-column prop="targetId" label="编号" width="90" />
      <el-table-column prop="detail" label="说明" min-width="220" show-overflow-tooltip />
    </el-table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../../api/http'
import type { Page } from '../../api/types'
import { useAdminAction } from './useAdmin'

interface AuditRow {
  id: number
  action: string
  targetType: string
  targetId: number
  detail: string | null
  createdAt: string
}

const { error, loading, run } = useAdminAction()
const rows = ref<AuditRow[]>([])

onMounted(async () => {
  loading.value = true
  await run(async () => {
    rows.value = (await api<Page<AuditRow>>('/api/admin/audit-logs?size=50')).records
  })
  loading.value = false
})
</script>
