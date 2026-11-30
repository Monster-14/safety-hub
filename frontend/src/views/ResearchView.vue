<template>
  <section class="page research-page">
    <p class="eyebrow">研究方向</p>
    <h1>{{ current?.name || '研究方向' }}</h1>
    <StateNote v-if="loading" text="正在加载研究方向" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <template v-else-if="current">
      <figure v-if="researchMedia[current.code]" class="direction-photo"><img :src="researchMedia[current.code].image" :alt="researchMedia[current.code].alt" /><figcaption>研究场景示意 · <a :href="researchMedia[current.code].source" target="_blank" rel="noopener noreferrer">{{ researchMedia[current.code].author }} / Unsplash</a></figcaption></figure>
      <p>{{ current.description || current.summary }}</p>
      <div class="filters">
        <router-link v-for="item in directions" :key="item.code" class="button" :class="{ primary: item.code === current.code }" :to="`/research/${item.code}`">{{ item.name }}</router-link>
      </div>
      <StateNote v-if="current.projects.length === 0" text="这个方向还没有公开项目" />
      <div v-else class="card-list">
        <article v-for="project in current.projects" :key="project.id" class="plain-card">
          <h3>{{ project.title }}</h3>
          <p>{{ project.summary }}</p>
        </article>
      </div>
    </template>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/http'
import type { Direction } from '../api/types'
import StateNote from '../components/StateNote.vue'
import { researchMedia } from '../data/researchMedia'

const route = useRoute()
const directions = ref<Direction[]>([])
const current = ref<Direction | null>(null)
const loading = ref(true)
const error = ref('')

const code = computed(() => String(route.params.code || ''))

async function load() {
  loading.value = true
  error.value = ''
  try {
    if (directions.value.length === 0) {
      directions.value = await api<Direction[]>('/api/directions')
    }
    const target = code.value || directions.value[0]?.code
    current.value = target ? await api<Direction>(`/api/directions/${target}`) : null
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : '研究方向加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(code, load)
</script>
