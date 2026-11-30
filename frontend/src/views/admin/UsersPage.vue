<template>
  <section class="panel">
    <div class="panel-head">
      <h1>账号</h1>
      <el-button type="primary" @click="openCreate">新增账号</el-button>
    </div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="username" label="用户名" width="160" />
      <el-table-column prop="displayName" label="显示名" width="160" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column label="角色" width="110">
        <template #default="{ row }">{{ row.role === 'ADMIN' ? '管理员' : '成员' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.enabled ? '启用' : '停用' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openEdit(row)">编辑</el-button>
          <el-button link @click="toggleUser(row)">{{ row.enabled ? '停用' : '启用' }}</el-button>
          <el-button link @click="toggleRole(row)">{{ row.role === 'ADMIN' ? '改为成员' : '改为管理员' }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="open" :title="mode === 'create' ? '新增账号' : '编辑账号'" width="480px" destroy-on-close>
      <el-form label-width="88px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="mode === 'edit'" />
        </el-form-item>
        <el-form-item v-if="mode === 'create'" label="初始密码">
          <el-input v-model="form.password" show-password placeholder="至少 8 位" />
        </el-form-item>
        <el-form-item label="显示名"><el-input v-model="form.displayName" /></el-form-item>
        <el-form-item v-if="mode === 'edit'" label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 180px">
            <el-option label="成员" value="MEMBER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="mode === 'edit'" label="启用"><el-switch v-model="form.enabled" /></el-form-item>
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
import type { Page, UserView } from '../../api/types'
import { useAdminAction } from './useAdmin'

const { error, loading, run } = useAdminAction()
const users = ref<UserView[]>([])
const open = ref(false)
const mode = ref<'create' | 'edit'>('create')
const form = ref({ id: 0, username: '', password: '', displayName: '', email: '', role: 'MEMBER' as 'MEMBER' | 'ADMIN', enabled: true })

async function load() {
  loading.value = true
  await run(async () => {
    users.value = (await api<Page<UserView>>('/api/admin/users?size=50')).records
  })
  loading.value = false
}

function openCreate() {
  mode.value = 'create'
  form.value = { id: 0, username: '', password: '', displayName: '', email: '', role: 'MEMBER', enabled: true }
  open.value = true
}

function openEdit(row: UserView) {
  mode.value = 'edit'
  form.value = { id: row.id, username: row.username, password: '', displayName: row.displayName, email: row.email || '', role: row.role, enabled: row.enabled }
  open.value = true
}

async function save() {
  if (mode.value === 'create') {
    if (!form.value.username.trim() || !form.value.displayName.trim() || form.value.password.length < 8) {
      error.value = '请填写用户名、显示名，密码至少 8 位'
      return
    }
    await run(async () => {
      await api('/api/admin/users', {
        method: 'POST',
        body: JSON.stringify({
          username: form.value.username,
          password: form.value.password,
          displayName: form.value.displayName,
          role: form.value.role
        })
      })
      open.value = false
      ElMessage.success('账号已创建')
      await load()
    })
    return
  }
  if (!form.value.displayName.trim()) {
    error.value = '请填写显示名'
    return
  }
  await run(async () => {
    await api(`/api/admin/users/${form.value.id}`, {
      method: 'PATCH',
      body: JSON.stringify({
        displayName: form.value.displayName,
        email: form.value.email,
        role: form.value.role,
        enabled: form.value.enabled
      })
    })
    open.value = false
    ElMessage.success('账号已保存')
    await load()
  })
}

async function toggleUser(row: UserView) {
  await run(async () => {
    await api(`/api/admin/users/${row.id}`, { method: 'PATCH', body: JSON.stringify({ enabled: !row.enabled }) })
    await load()
  })
}

async function toggleRole(row: UserView) {
  await run(async () => {
    await api(`/api/admin/users/${row.id}`, { method: 'PATCH', body: JSON.stringify({ role: row.role === 'ADMIN' ? 'MEMBER' : 'ADMIN' }) })
    await load()
  })
}

onMounted(load)
</script>
