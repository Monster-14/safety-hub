<template>
  <section class="page login-page">
    <p class="eyebrow">成员入口</p>
    <h1>欢迎回到<br>Safety Hub。</h1>
    <p>账号由管理员创建，这里不开放注册。</p>
    <form class="form-grid" @submit.prevent="submit">
      <label class="field">用户名<input v-model="username" autocomplete="username" required /></label>
      <label class="field">密码<input v-model="password" type="password" autocomplete="current-password" required /></label>
      <StateNote v-if="error" :text="error" kind="error" />
      <button class="button primary" type="submit" :disabled="loading">{{ loading ? '正在登录' : '登录' }}</button>
    </form>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, HttpError } from '../api/http'
import type { UserView } from '../api/types'
import { useAuthStore } from '../stores/auth'
import StateNote from '../components/StateNote.vue'

const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const result = await api<{ token: string; user: UserView }>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    auth.setSession(result.token, result.user)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/me'
    await router.replace(redirect)
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>
