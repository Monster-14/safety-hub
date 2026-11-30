<template>
  <div class="site">
    <a class="skip-link" href="#main-content">跳到正文</a>
    <header class="header" @keydown.esc="menuOpen = false">
      <router-link class="brand" to="/">
        <span class="brand-icon safety-mark" aria-hidden="true">
          <svg viewBox="0 0 32 36"><path d="M16 2 28 7v11c0 8-12 15-12 15S4 26 4 18V7Z" /><path d="m10 17 4 4 8-9" /></svg>
        </span>
        Safety Hub<span class="brand-sub">安全科学研究</span>
      </router-link>
      <nav id="main-navigation" :class="{ open: menuOpen }" aria-label="主导航">
        <router-link to="/" :class="{ active: route.path === '/' }" @click="menuOpen = false">首页</router-link>
        <router-link to="/research" :class="{ active: route.path.startsWith('/research') }" @click="menuOpen = false">研究方向</router-link>
        <router-link to="/team" :class="{ active: route.path.startsWith('/team') }" @click="menuOpen = false">关于课题组</router-link>
        <router-link to="/blog" :class="{ active: route.path.startsWith('/blog') }" @click="menuOpen = false">知识博客</router-link>
        <router-link to="/resources" :class="{ active: route.path.startsWith('/resources') }" @click="menuOpen = false">资源中心</router-link>
      </nav>
      <router-link v-if="!auth.loggedIn" class="login" to="/login">成员入口 <span>↗</span></router-link>
      <div v-else class="account">
        <router-link v-if="auth.admin" to="/admin">后台</router-link>
        <router-link class="who" to="/me">{{ auth.user?.displayName || '个人中心' }}</router-link>
        <button type="button" @click="logout">退出</button>
      </div>
      <button class="menu" :aria-label="menuOpen ? '收起导航' : '展开导航'" aria-controls="main-navigation" :aria-expanded="menuOpen" @click="menuOpen = !menuOpen">{{ menuOpen ? '×' : '☰' }}</button>
    </header>
    <main id="main-content">
      <router-view />
    </main>
    <footer>
      <div><router-link class="brand" to="/">Safety Hub<span class="footer-dot">.</span></router-link><p>{{ footer }}</p></div>
      <div class="footer-links"><router-link to="/research">探索研究</router-link><router-link to="/blog">阅读手记</router-link><router-link to="/resources">共享资源</router-link><small>让知识流动，让研究向前。</small></div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api/http'
import type { HomeView } from '../api/types'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const menuOpen = ref(false)
const footer = ref('安全科学研究与知识共享')

watch(() => route.path, () => {
  menuOpen.value = false
})

async function logout() {
  try {
    await api('/api/auth/logout', { method: 'POST' })
  } finally {
    auth.clear()
    menuOpen.value = false
    await router.replace('/')
  }
}

onMounted(async () => {
  try {
    const home = await api<HomeView>('/api/home')
    if (home.footerNote) footer.value = home.footerNote
  } catch {
    footer.value = '安全科学研究与知识共享'
  }
})
</script>
