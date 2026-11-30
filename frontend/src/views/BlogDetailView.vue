<template>
  <section class="page">
    <StateNote v-if="loading" text="正在加载文章" kind="loading" />
    <div v-else-if="error">
      <StateNote :text="error" kind="error" />
      <router-link v-if="offerLogin" class="button primary" :to="{ path: '/login', query: { redirect: route.fullPath } }">成员登录后查看</router-link>
    </div>
    <article v-else-if="post" class="reading">
      <div>
        <router-link class="text-link" to="/blog">返回列表</router-link>
        <p class="eyebrow">{{ post.categoryName || '文章' }}</p>
        <h1>{{ post.title }}</h1>
        <div class="meta-row">
          <span>{{ post.authorName }}</span>
          <span>{{ formatTime(post.publishedAt) }}</span>
          <span>{{ visibilityLabel[post.visibility] || post.visibility }}</span>
          <router-link v-for="item in post.tags" :key="item" :to="`/blog?tag=${encodeURIComponent(item)}`">#{{ item }}</router-link>
        </div>
        <p>{{ post.summary }}</p>
        <MarkdownView :editor-id="`post-${post.id}`" :text="post.contentMd" />
        <h2 v-if="post.attachments.length">附件</h2>
        <ul>
          <li v-for="file in post.attachments" :key="file.id"><a :href="`/api/files/${file.id}`">{{ file.name }}</a></li>
        </ul>
      </div>
      <aside class="toc">
        <p class="toc-title">本篇目录</p>
        <MdCatalog :editor-id="`post-${post.id}`" />
      </aside>
    </article>
  </section>
</template>

<script setup lang="ts">
import { MdCatalog } from 'md-editor-v3'
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api, HttpError } from '../api/http'
import { formatTime, visibilityLabel } from '../api/labels'
import type { PostDetail } from '../api/types'
import MarkdownView from '../components/MarkdownView.vue'
import StateNote from '../components/StateNote.vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const post = ref<PostDetail | null>(null)
const loading = ref(true)
const error = ref('')
const auth = useAuthStore()
const offerLogin = ref(false)

async function load() {
  loading.value = true
  error.value = ''
  offerLogin.value = false
  post.value = null
  try {
    post.value = await api<PostDetail>(`/api/posts/${route.params.id}`)
  } catch (reason) {
    offerLogin.value = !auth.loggedIn && reason instanceof HttpError && [401, 404].includes(reason.status)
    error.value = reason instanceof HttpError ? reason.message : '文章加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(() => route.params.id, load)
</script>
