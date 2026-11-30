<template>
  <div class="admin-stack">
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <div class="queue-switch" role="group" aria-label="审核队列">
      <button v-for="kind in queues" :key="kind.key" :aria-pressed="queue === kind.key" @click="queue = kind.key">
        {{ kind.name }} <span>{{ totals[kind.key] }}</span>
      </button>
    </div>
    <section v-if="queue === 'posts'" class="panel">
      <div class="panel-head"><h2>待审文章</h2></div>
      <el-table :data="posts" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="240" />
        <el-table-column prop="authorName" label="作者" width="140" />
        <el-table-column label="阅读权限" min-width="145">
          <template #default="{ row }"><span class="review-audience" :class="{ restricted: row.visibility === 'GROUP' }">{{ visibilityLabel[row.visibility] }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link @click="approve('posts', row)">通过</el-button>
            <el-button link @click="reject('posts', row)">退回</el-button>
            <el-button link @click="unpublish('posts', row.id)">下架</el-button>
          </template>
        </el-table-column>
        <template #empty>没有待审核文章</template>
      </el-table>
    </section>
    <section v-else class="panel">
      <div class="panel-head"><h2>待审资源</h2></div>
      <el-table :data="resources" v-loading="loading" stripe>
        <el-table-column prop="name" label="名称" min-width="240" />
        <el-table-column prop="authorName" label="作者" width="140" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link @click="approve('resources', row)">通过</el-button>
            <el-button link @click="reject('resources', row)">退回</el-button>
            <el-button link @click="unpublish('resources', row.id)">下架</el-button>
          </template>
        </el-table-column>
        <template #empty>没有待审核资源</template>
      </el-table>
    </section>
    <el-pagination v-if="totals[queue] > pageSize" :current-page="pages[queue]" :page-size="pageSize"
      :total="totals[queue]" layout="prev, pager, next" @current-change="changePage" />
  </div>
</template>

<script setup lang="ts">
import { ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, HttpError } from '../../api/http'
import type { Page } from '../../api/types'
import { useAdminAction } from './useAdmin'
import { visibilityLabel } from '../../api/labels'

interface ReviewItem {
  id: number
  revisionId: number
  title?: string
  name?: string
  authorName: string
}

const { error, loading, run } = useAdminAction()
const posts = ref<ReviewItem[]>([])
const resources = ref<ReviewItem[]>([])
const queues = [{ key: 'posts', name: '文章' }, { key: 'resources', name: '资源' }] as const
type Queue = typeof queues[number]['key']
const queue = ref<Queue>('posts')
const totals = reactive({ posts: 0, resources: 0 })
const pages = reactive({ posts: 1, resources: 1 })
const pageSize = 20
let requestNumber = 0

async function changePage(page: number) {
  pages[queue.value] = page
  await load()
}

async function load() {
  const request = ++requestNumber
  loading.value = true
  await run(async () => {
    await Promise.all(queues.map(async ({ key }) => {
      const fetchPage = (page: number) => api<Page<ReviewItem>>(`/api/admin/${key}/pending?page=${page}&size=${pageSize}`)
      let result = await fetchPage(pages[key])
      const lastPage = Math.max(1, Math.ceil(result.total / pageSize))
      if (request !== requestNumber) return
      if (pages[key] > lastPage) {
        pages[key] = lastPage
        result = await fetchPage(lastPage)
      }
      if (request !== requestNumber) return
      totals[key] = result.total
      const rows = key === 'posts' ? posts : resources
      rows.value = result.records
    }))
  })
  if (request === requestNumber) loading.value = false
}

async function approve(kind: string, row: ReviewItem) {
  await run(async () => {
    await api(`/api/admin/${kind}/${row.id}/approve`, { method: 'POST', body: JSON.stringify({ revisionId: row.revisionId }) })
    await load()
  })
}

async function reject(kind: string, row: ReviewItem) {
  try {
    const reason = await ElMessageBox.prompt('请填写退回原因', '退回', { confirmButtonText: '退回', cancelButtonText: '取消' })
    await run(async () => {
      await api(`/api/admin/${kind}/${row.id}/reject`, {
        method: 'POST',
        body: JSON.stringify({ revisionId: row.revisionId, reason: reason.value })
      })
      await load()
    })
  } catch (reason) {
    if (reason instanceof HttpError) error.value = reason.message
  }
}

async function unpublish(kind: string, id: number) {
  await run(async () => {
    await api(`/api/admin/${kind}/${id}/publish`, { method: 'POST', body: JSON.stringify({ published: false }) })
    await load()
  })
}

onMounted(load)
</script>
