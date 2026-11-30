<template>
  <section class="page resource-page">
    <p class="eyebrow">资源中心</p>
    <h1>顺手的工具，也是一种助力。</h1>
    <p class="page-intro">把常用工具、实用模板与操作经验，整理成随时可以取用的研究工具箱。</p>
    <form class="filters" @submit.prevent="load(1)">
      <input v-model="keyword" aria-label="搜索资源" placeholder="搜索名称或简介" />
      <select v-model="category" aria-label="资源分类">
        <option value="">全部分类</option>
        <option v-for="(label, key) in resourceCategoryLabel" :key="key" :value="key">{{ label }}</option>
      </select>
      <button class="button primary" type="submit">搜索</button>
    </form>
    <p class="muted">商业软件请优先使用官方网站或学校提供的正版渠道。</p>
    <StateNote v-if="loading" text="正在加载资源" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <StateNote v-else-if="records.length === 0" text="没有符合条件的资源" />
    <div v-else class="card-list">
      <router-link v-for="item in records" :key="item.id" class="plain-card" :to="`/resources/${item.id}`">
        <ResourceGlyph :category="item.category" />
        <span class="tag">{{ resourceCategoryLabel[item.category] || item.category }}</span>
        <h3>{{ item.name }}</h3>
        <p>{{ item.summary }}</p>
        <div class="post-meta"><span>{{ item.authorName }}</span><span>{{ item.versionLabel }}</span></div>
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
import { api } from '../api/http'
import { resourceCategoryLabel } from '../api/labels'
import type { Page, ResourceCard } from '../api/types'
import StateNote from '../components/StateNote.vue'
import ResourceGlyph from '../components/ResourceGlyph.vue'

const records = ref<ResourceCard[]>([])
const keyword = ref('')
const category = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const loading = ref(true)
const error = ref('')
const pages = computed(() => Math.max(1, Math.ceil(total.value / size)))

async function load(next = 1) {
  loading.value = true
  error.value = ''
  page.value = next
  const params = new URLSearchParams({ page: String(next), size: String(size) })
  if (keyword.value.trim()) params.set('keyword', keyword.value.trim())
  if (category.value) params.set('category', category.value)
  try {
    const result = await api<Page<ResourceCard>>(`/api/resources?${params}`)
    records.value = result.records
    total.value = result.total
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : '资源加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(() => load(1))
</script>
