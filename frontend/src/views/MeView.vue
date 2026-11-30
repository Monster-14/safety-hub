<template>
  <section class="page">
    <div class="split">
      <div>
        <p class="eyebrow">个人中心</p>
        <h1>{{ auth.user?.displayName }}</h1>
      </div>
      <div>
        <router-link v-if="auth.admin" class="button" to="/admin">管理后台</router-link>
        <button class="button" type="button" @click="logout">退出</button>
      </div>
    </div>
    <form class="form-grid" @submit.prevent="saveProfile">
      <label class="field">显示名<input v-model="displayName" required /></label>
      <label class="field">邮箱<input v-model="email" type="email" /></label>
      <label class="field">简介<textarea v-model="bio" rows="3"></textarea></label>
      <button class="button primary" type="submit">保存资料</button>
    </form>
    <form class="form-grid" @submit.prevent="changePassword">
      <h2>修改密码</h2>
      <label class="field">当前密码<input v-model="oldPassword" type="password" required /></label>
      <label class="field">新密码<input v-model="newPassword" type="password" minlength="8" required /></label>
      <button class="button" type="submit">更新密码</button>
      <StateNote v-if="message" :text="message" />
      <StateNote v-if="error" :text="error" kind="error" />
    </form>
    <div class="split"><h2>我的文章</h2><router-link class="button primary" to="/me/posts/new">写文章</router-link></div>
    <StateNote v-if="posts.length === 0" text="还没有文章" />
    <div class="card-list">
      <router-link v-for="item in posts" :key="item.id" class="plain-card" :to="`/me/posts/${item.id}`">
        <h3>{{ item.title }}</h3>
        <p>{{ statusLabel[item.status] }} · {{ visibilityLabel[item.visibility] }}<span v-if="item.published"> · 已发布</span></p>
        <p v-if="item.reviewNote">退回原因：{{ item.reviewNote }}</p>
      </router-link>
    </div>
    <div class="split"><h2>我的资源</h2><router-link class="button primary" to="/me/resources/new">提交资源</router-link></div>
    <StateNote v-if="resources.length === 0" text="还没有资源" />
    <div class="card-list">
      <router-link v-for="item in resources" :key="item.id" class="plain-card" :to="`/me/resources/${item.id}`">
        <h3>{{ item.name }}</h3>
        <p>{{ statusLabel[item.status] }} · {{ visibilityLabel[item.visibility] }}</p>
        <p v-if="item.reviewNote">退回原因：{{ item.reviewNote }}</p>
      </router-link>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, HttpError } from '../api/http'
import { statusLabel, visibilityLabel } from '../api/labels'
import type { MineCard, Page, UserView } from '../api/types'
import { useAuthStore } from '../stores/auth'
import StateNote from '../components/StateNote.vue'

const auth = useAuthStore()
const router = useRouter()
const displayName = ref(auth.user?.displayName || '')
const email = ref(auth.user?.email || '')
const bio = ref(auth.user?.bio || '')
const oldPassword = ref('')
const newPassword = ref('')
const posts = ref<MineCard[]>([])
const resources = ref<MineCard[]>([])
const message = ref('')
const error = ref('')

async function saveProfile() {
  error.value = ''
  try {
    const user = await api<UserView>('/api/me', {
      method: 'PUT',
      body: JSON.stringify({ displayName: displayName.value, email: email.value, bio: bio.value })
    })
    if (auth.user) auth.user = user
    message.value = '资料已保存'
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '保存失败'
  }
}

async function changePassword() {
  error.value = ''
  try {
    const result = await api<{ token: string; user: UserView }>('/api/auth/password', {
      method: 'PUT',
      body: JSON.stringify({ oldPassword: oldPassword.value, newPassword: newPassword.value })
    })
    auth.setSession(result.token, result.user)
    oldPassword.value = ''
    newPassword.value = ''
    message.value = '密码已更新，旧登录已失效'
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '修改密码失败'
  }
}

async function logout() {
  try {
    await api('/api/auth/logout', { method: 'POST' })
  } finally {
    auth.clear()
    await router.replace('/')
  }
}

onMounted(async () => {
  const [postPage, resourcePage] = await Promise.all([
    api<Page<MineCard>>('/api/me/posts'),
    api<Page<MineCard>>('/api/me/resources')
  ])
  posts.value = postPage.records
  resources.value = resourcePage.records
})
</script>
