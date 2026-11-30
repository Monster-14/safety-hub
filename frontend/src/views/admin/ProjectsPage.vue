<template>
  <section class="panel">
    <div class="panel-head">
      <h1>课题项目</h1>
      <div class="panel-tools">
        <el-select v-model="directionId" placeholder="选择方向" style="width: 220px" @change="loadProjects">
          <el-option v-for="item in directions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-button type="primary" @click="openCreate">新增项目</el-button>
      </div>
    </div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="summary" label="摘要" min-width="260" show-overflow-tooltip />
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

    <el-dialog v-model="open" :title="form.id ? '编辑项目' : '新增项目'" width="560px" destroy-on-close>
      <el-form label-width="72px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="排序"><el-input v-model.number="form.sortOrder" style="width: 120px" /></el-form-item>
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
import { useAdminAction } from './useAdmin'

interface DirectionRow { id: number; name: string }
interface ProjectRow { id?: number; directionId: number; title: string; summary: string; sortOrder: number; published: boolean }

const { error, loading, run, confirmRemove } = useAdminAction()
const directions = ref<DirectionRow[]>([])
const directionId = ref<number | null>(null)
const rows = ref<ProjectRow[]>([])
const open = ref(false)
const form = ref<ProjectRow>({ title: '', summary: '', directionId: 0, sortOrder: 0, published: true })

async function loadProjects() {
  if (!directionId.value) return
  loading.value = true
  await run(async () => {
    rows.value = await api<ProjectRow[]>(`/api/admin/directions/${directionId.value}/projects`)
  })
  loading.value = false
}

function openCreate() {
  if (!directionId.value) {
    error.value = '请先选择研究方向'
    return
  }
  form.value = { directionId: directionId.value, title: '', summary: '', sortOrder: rows.value.length, published: true }
  open.value = true
}

function openEdit(row: ProjectRow) {
  form.value = { ...row }
  open.value = true
}

async function save() {
  if (!form.value.directionId) {
    error.value = '请先选择研究方向'
    return
  }
  if (!form.value.title.trim()) {
    error.value = '请填写项目标题'
    return
  }
  await run(async () => {
    await api('/api/admin/projects', { method: 'PUT', body: JSON.stringify(form.value) })
    open.value = false
    ElMessage.success('项目已保存')
    await loadProjects()
  })
}

async function remove(row: ProjectRow) {
  if (!row.id || !await confirmRemove(row.title)) return
  await run(async () => {
    await api(`/api/admin/projects/${row.id}`, { method: 'DELETE' })
    await loadProjects()
  })
}

onMounted(async () => {
  await run(async () => {
    directions.value = await api<DirectionRow[]>('/api/admin/directions')
    directionId.value = directions.value[0]?.id ?? null
  })
  await loadProjects()
})
</script>
