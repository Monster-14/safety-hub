<template>
  <section class="panel">
    <div class="panel-head">
      <h1>研究方向</h1>
      <el-button type="primary" @click="openCreate">新增方向</el-button>
    </div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="code" label="代码" width="140" />
      <el-table-column prop="name" label="名称" width="180" />
      <el-table-column prop="summary" label="摘要" min-width="240" show-overflow-tooltip />
      <el-table-column label="公开" width="80">
        <template #default="{ row }">{{ row.published ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }"><el-button link @click="openEdit(row)">编辑</el-button></template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="form.id ? '编辑方向' : '新增方向'" width="560px" destroy-on-close>
      <el-form label-width="72px">
        <el-form-item label="代码"><el-input v-model="form.code" placeholder="英文标识，如 transit" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="介绍"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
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

interface DirectionRow {
  id?: number
  code: string
  name: string
  summary: string
  description: string
  sortOrder: number
  published: boolean
}

const { error, loading, run } = useAdminAction()
const rows = ref<DirectionRow[]>([])
const open = ref(false)
const form = ref<DirectionRow>(blank())

function blank(): DirectionRow {
  return { code: '', name: '', summary: '', description: '', sortOrder: rows.value.length, published: false }
}

async function load() {
  loading.value = true
  await run(async () => {
    rows.value = await api<DirectionRow[]>('/api/admin/directions')
  })
  loading.value = false
}

function openCreate() {
  form.value = blank()
  open.value = true
}

function openEdit(row: DirectionRow) {
  form.value = { ...row }
  open.value = true
}

async function save() {
  if (!form.value.code.trim() || !form.value.name.trim()) {
    error.value = '请填写方向代码和名称'
    return
  }
  await run(async () => {
    const body = { ...form.value }
    if (!body.id) delete body.id
    await api('/api/admin/directions', { method: 'PUT', body: JSON.stringify(body) })
    open.value = false
    ElMessage.success('方向已保存')
    await load()
  })
}

onMounted(load)
</script>
