<template>
  <section class="page blog-page">
    <p class="eyebrow">知识博客</p>
    <h1>把走过的路，写给后来的人。</h1>
    <p class="page-intro">阅读、写作、实验与思考。把研究过程中的点滴经验，留在这里。</p>
    <form class="filters" @submit.prevent="load(1)">
      <input v-model="keyword" aria-label="搜索文章" placeholder="搜索标题、摘要或正文" />
      <select v-model="categoryId" aria-label="文章分类">
        <option value="">全部分类</option>
        <option v-for="item in categories" :key="item.id" :value="String(item.id)">{{ item.name }}</option>
      </select>
      <input v-model="tag" aria-label="文章标签" placeholder="标签" />
      <button class="button primary" type="submit">搜索</button>
    </form>
    <StateNote v-if="loading" text="正在加载文章" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <StateNote v-else-if="records.length === 0" text="没有符合条件的文章" />
    <div v-else class="card-list">
      <router-link v-for="post in records" :key="post.id" class="plain-card" :to="`/blog/${post.id}`">
        <PostCover :category="post.categoryName" />
        <div class="catalog-copy"><span class="tag">{{ post.categoryName || '未分类' }}</span>
        <h3>{{ post.title }}</h3>
        <p>{{ post.summary }}</p>
        <div class="post-meta"><span>{{ post.authorName }}</span><span>{{ formatTime(post.publishedAt) }}</span><span v-if="post.visibility === 'GROUP'">组内</span></div>
        </div>
      </router-link>
    </div>
    <div class="pager" v-if="total > size">
      <button type="button" :disabled="page <= 1" @click="load(page - 1)">上一页</button>
      <span>{{ page }} / {{ pages }}</span>
      <button type="button" :disabled="page >= pages" @click="load(page + 1)">下一页</button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/http'
import { formatTime } from '../api/labels'
import type { Category, Page, PostCard } from '../api/types'
import StateNote from '../components/StateNote.vue'
import PostCover from '../components/PostCover.vue'

const route = useRoute()
const records = ref<PostCard[]>([])
const categories = ref<Category[]>([])
const keyword = ref('')
const categoryId = ref('')
const tag = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(true)
const error = ref('')
const pages = computed(() => Math.max(1, Math.ceil(total.value / size)))

async function load(next = page.value) {
  loading.value = true
  error.value = ''
  page.value = next
  const params = new URLSearchParams({ page: String(next), size: String(size) })
  if (keyword.value.trim()) params.set('keyword', keyword.value.trim())
  if (categoryId.value) params.set('categoryId', categoryId.value)
  if (tag.value.trim()) params.set('tag', tag.value.trim())
  try {
    const result = await api<Page<PostCard>>(`/api/posts?${params}`)
    records.value = result.records
    total.value = result.total
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : '文章加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (typeof route.query.tag === 'string') tag.value = route.query.tag
  try {
    categories.value = await api<Category[]>('/api/categories')
  } catch {
    categories.value = []
  }
  await load(1)
})
</script>
