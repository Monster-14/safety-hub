<template>
  <section class="panel">
    <div class="panel-head">
      <h1>课题组成员</h1>
      <el-button type="primary" @click="openCreate">新增成员</el-button>
    </div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="name" label="姓名" width="140" />
      <el-table-column prop="title" label="职称" width="140" />
      <el-table-column prop="organization" label="单位" min-width="180" show-overflow-tooltip />
      <el-table-column label="分组" width="90">
        <template #default="{ row }">{{ groupLabel[row.groupType] || row.groupType }}</template>
      </el-table-column>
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

    <el-dialog v-model="open" :title="form.id ? '编辑成员' : '新增成员'" width="560px" destroy-on-close>
      <el-form label-width="72px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="职称"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="form.organization" /></el-form-item>
        <el-form-item label="分组">
          <el-select v-model="form.groupType" style="width: 180px">
            <el-option label="导师" value="ADVISOR" />
            <el-option label="在读" value="CURRENT" />
            <el-option label="毕业" value="ALUMNI" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="方向"><el-input v-model="form.researchInterests" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.bio" type="textarea" :rows="4" /></el-form-item>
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

interface MemberRow {
  id?: number
  name: string
  title: string
  organization: string
  groupType: string
  bio: string
  researchInterests: string
  email: string
  photoFileId: number | null
  sortOrder: number
  published: boolean
}

const groupLabel: Record<string, string> = { ADVISOR: '导师', CURRENT: '在读', ALUMNI: '毕业' }
const { error, loading, run, confirmRemove } = useAdminAction()
const rows = ref<MemberRow[]>([])
const open = ref(false)
const form = ref<MemberRow>(blank())

function blank(): MemberRow {
  return {
    name: '', title: '', organization: '', groupType: 'CURRENT', bio: '', researchInterests: '', email: '',
    photoFileId: null, sortOrder: rows.value.length, published: false
  }
}

async function load() {
  loading.value = true
  await run(async () => {
    rows.value = await api<MemberRow[]>('/api/admin/team')
  })
  loading.value = false
}

function openCreate() {
  form.value = blank()
  open.value = true
}

function openEdit(row: MemberRow) {
  form.value = { ...row }
  open.value = true
}

async function save() {
  if (!form.value.name.trim()) {
    error.value = '请填写姓名'
    return
  }
  await run(async () => {
    await api('/api/admin/team', { method: 'PUT', body: JSON.stringify(form.value) })
    open.value = false
    ElMessage.success('成员已保存')
    await load()
  })
}

async function remove(row: MemberRow) {
  if (!row.id || !await confirmRemove(row.name)) return
  await run(async () => {
    await api(`/api/admin/team/${row.id}`, { method: 'DELETE' })
    await load()
  })
}

onMounted(load)
</script>
