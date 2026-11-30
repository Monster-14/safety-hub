<template>
  <section class="page resource-detail-page">
    <StateNote v-if="loading" text="正在加载资源" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <article v-else-if="item">
      <router-link class="text-link" to="/resources">返回列表</router-link>
      <p class="eyebrow">{{ resourceCategoryLabel[item.category] || item.category }}</p>
      <h1>{{ item.name }}</h1>
      <div class="meta-row">
        <span>{{ item.authorName }}</span>
        <span v-if="item.versionLabel">版本 {{ item.versionLabel }}</span>
        <span v-if="item.platform">{{ item.platform }}</span>
        <span>{{ visibilityLabel[item.visibility] }}</span>
      </div>
      <p>{{ item.summary }}</p>
      <p v-if="item.sourceNote">{{ item.sourceNote }}</p>
      <p v-if="item.category === 'SOFTWARE'" class="banner">商业软件请优先使用官方网站或学校提供的正版渠道。</p>
      <div class="download-actions"><a v-if="item.externalUrl" class="button primary" :href="item.externalUrl" target="_blank" rel="noreferrer">访问官方或外部链接 ↗</a>
      <a v-if="item.file" class="button primary" :href="`/api/files/${item.file.id}`">下载 {{ item.file.name }} ↓</a></div>
      <MarkdownView :editor-id="`resource-${item.id}`" :text="item.descriptionMd" />
    </article>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api, HttpError } from '../api/http'
import { resourceCategoryLabel, visibilityLabel } from '../api/labels'
import type { ResourceDetail } from '../api/types'
import MarkdownView from '../components/MarkdownView.vue'
import StateNote from '../components/StateNote.vue'

const route = useRoute()
const item = ref<ResourceDetail | null>(null)
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    item.value = await api<ResourceDetail>(`/api/resources/${route.params.id}`)
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '资源加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(() => route.params.id, load)
</script>
