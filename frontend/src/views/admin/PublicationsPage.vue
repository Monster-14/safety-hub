<template>
  <section class="panel">
    <div class="panel-head">
      <h1>论文</h1>
      <el-button type="primary" @click="openCreate">新增论文</el-button>
    </div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="title" label="标题" min-width="240" show-overflow-tooltip />
      <el-table-column prop="authors" label="作者" min-width="180" show-overflow-tooltip />
      <el-table-column prop="pubYear" label="年份" width="90" />
      <el-table-column prop="venue" label="刊物" min-width="160" show-overflow-tooltip />
      <el-table-column label="公开" width="80">
        <template #default="{ row }">{{ row.published ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openEdit(row)">编辑</el-button>
          <el-button link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="form.id ? '编辑论文' : '新增论文'" width="600px" destroy-on-close>
      <el-form label-width="72px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.authors" /></el-form-item>
        <el-form-item label="年份"><el-input v-model.number="form.pubYear" style="width: 140px" /></el-form-item>
        <el-form-item label="刊物"><el-input v-model="form.venue" /></el-form-item>
        <el-form-item label="链接"><el-input v-model="form.url" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="推荐"><el-switch v-model="form.featured" /></el-form-item>
        <el-form-item label="公开"><el-switch v-model="form.published" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, ref } from 'vue'
import { api } from '../../api/http'
import type { Page } from '../../api/types'
import { useAdminAction } from './useAdmin'

interface PaperRow {
  id?: number
  title: string
  authors: string
  pubYear: number | null
  pubType: string
  venue: string
  url: string
  summary: string
  directionId?: number | null
  featured: boolean
  published: boolean
}

const { error, loading, run, confirmRemove } = useAdminAction()
const rows = ref<PaperRow[]>([])
const open = ref(false)
const form = ref<PaperRow>(blank())

function blank(): PaperRow {
  return {
    title: '', authors: '', pubYear: new Date().getFullYear(), pubType: 'PAPER', venue: '', url: '', summary: '',
    featured: false, published: false
  }
}

async function load() {
  loading.value = true
  await run(async () => {
    rows.value = (await api<Page<PaperRow>>('/api/admin/publications?size=50')).records
  })
  loading.value = false
}

function openCreate() {
  form.value = blank()
  open.value = true
}

function openEdit(row: PaperRow) {
  form.value = { ...row }
  open.value = true
}

async function save() {
  if (!form.value.title.trim() || !form.value.authors.trim() || !form.value.pubYear) {
    error.value = '论文需要标题、作者和年份'
    return
  }
  await run(async () => {
    await api('/api/admin/publications', { method: 'PUT', body: JSON.stringify(form.value) })
    open.value = false
    ElMessage.success('论文已保存')
    await load()
  })
}

async function remove(row: PaperRow) {
  if (!row.id || !await confirmRemove(row.title)) return
  await run(async () => {
    await api(`/api/admin/publications/${row.id}`, { method: 'DELETE' })
    await load()
  })
}

onMounted(load)
</script>
