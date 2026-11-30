<template>
  <div class="admin-stack">
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <section class="panel">
      <div class="panel-head">
        <h1>分类</h1>
        <el-button type="primary" @click="openCreate">新增分类</el-button>
      </div>
      <el-table :data="categories" v-loading="loading" stripe>
        <el-table-column prop="name" label="名称" min-width="200" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link @click="openEdit(row)">编辑</el-button>
            <el-button link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
    <section class="panel">
      <div class="panel-head">
        <h1>标签</h1>
        <span class="panel-note">标签在保存文章时生成，这里只删除不再使用的标签。</span>
      </div>
      <el-table :data="tags" v-loading="loading" stripe>
        <el-table-column prop="name" label="名称" min-width="200" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }"><el-button link @click="removeTag(row)">删除</el-button></template>
        </el-table-column>
        <template #empty>还没有标签</template>
      </el-table>
    </section>

    <el-dialog v-model="open" :title="form.id ? '编辑分类' : '新增分类'" width="440px" destroy-on-close>
      <el-form label-width="72px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="排序"><el-input v-model.number="form.sortOrder" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, ref } from 'vue'
import { api } from '../../api/http'
import type { Category } from '../../api/types'
import { useAdminAction } from './useAdmin'

interface TagItem { id: number; name: string }

const { error, loading, run, confirmRemove } = useAdminAction()
const categories = ref<Category[]>([])
const tags = ref<TagItem[]>([])
const open = ref(false)
const form = ref<Category>({ id: 0, name: '', sortOrder: 0 })

async function load() {
  loading.value = true
  await run(async () => {
    categories.value = await api<Category[]>('/api/categories')
    tags.value = await api<TagItem[]>('/api/tags')
  })
  loading.value = false
}

function openCreate() {
  form.value = { id: 0, name: '', sortOrder: categories.value.length }
  open.value = true
}

function openEdit(row: Category) {
  form.value = { ...row }
  open.value = true
}

async function save() {
  if (!form.value.name.trim()) {
    error.value = '请填写分类名称'
    return
  }
  await run(async () => {
    const body = JSON.stringify({ name: form.value.name, sortOrder: form.value.sortOrder })
    if (form.value.id) {
      await api(`/api/admin/categories/${form.value.id}`, { method: 'PUT', body })
    } else {
      await api('/api/admin/categories', { method: 'POST', body })
    }
    open.value = false
    ElMessage.success('分类已保存')
    await load()
  })
}

async function remove(row: Category) {
  if (!await confirmRemove(row.name)) return
  await run(async () => {
    await api(`/api/admin/categories/${row.id}`, { method: 'DELETE' })
    await load()
  })
}

async function removeTag(row: TagItem) {
  if (!await confirmRemove(row.name)) return
  await run(async () => {
    await api(`/api/admin/tags/${row.id}`, { method: 'DELETE' })
    await load()
  })
}

onMounted(load)
</script>
