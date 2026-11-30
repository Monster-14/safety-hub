<template>
  <section class="page">
    <p class="eyebrow">资源</p>
    <h1>{{ id ? '编辑资源' : '新资源' }}</h1>
    <p v-if="status" class="banner">{{ statusLabel[status] }}<span v-if="reviewNote">：{{ reviewNote }}</span></p>
    <form class="form-grid" @submit.prevent="save">
      <label class="field">名称<input v-model="name" required maxlength="200" /></label>
      <label class="field">简介<textarea v-model="summary" rows="3" required></textarea></label>
      <label class="field">分类
        <select v-model="category">
          <option v-for="(label, key) in resourceCategoryLabel" :key="key" :value="key">{{ label }}</option>
        </select>
      </label>
      <label class="field">版本<input v-model="versionLabel" /></label>
      <label class="field">平台<input v-model="platform" /></label>
      <label class="field">来源说明<input v-model="sourceNote" /></label>
      <label class="field">官方或外部链接<input v-model="externalUrl" placeholder="https://" /></label>
      <label class="field">可见范围
        <select v-model="visibility">
          <option value="PUBLIC">公开</option>
          <option value="GROUP">组内</option>
        </select>
      </label>
      <label class="field">附件<input type="file" @change="uploadFile" /></label>
      <p v-if="file">{{ file.name }} <button type="button" @click="clearFile = true; file = null">移除</button></p>
      <p v-if="category === 'SOFTWARE'" class="banner">商业软件请填写官方或学校渠道，不要上传安装包。</p>
      <MdEditor v-model="descriptionMd" language="zh-CN" :preview="false" />
      <StateNote v-if="error" :text="error" kind="error" />
      <div class="split">
        <button v-if="status !== 'PENDING'" class="button primary" type="submit">保存草稿</button>
        <button v-if="id && status !== 'PENDING'" class="button" type="button" @click="submitReview">提交审核</button>
        <button v-if="status === 'PENDING'" class="button" type="button" @click="withdraw">撤回审核</button>
      </div>
    </form>
  </section>
</template>

<script setup lang="ts">
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, HttpError } from '../api/http'
import { resourceCategoryLabel, statusLabel } from '../api/labels'
import type { FileSummary, ResourceDetail } from '../api/types'
import StateNote from '../components/StateNote.vue'

const route = useRoute()
const router = useRouter()
const id = ref(route.params.id ? String(route.params.id) : '')
const name = ref('')
const summary = ref('')
const category = ref('TUTORIAL')
const versionLabel = ref('')
const platform = ref('')
const sourceNote = ref('')
const descriptionMd = ref('')
const externalUrl = ref('')
const visibility = ref('PUBLIC')
const file = ref<FileSummary | null>(null)
const clearFile = ref(false)
const status = ref('')
const reviewNote = ref('')
const error = ref('')

function draft() {
  return {
    name: name.value,
    summary: summary.value,
    category: category.value,
    versionLabel: versionLabel.value,
    platform: platform.value,
    sourceNote: sourceNote.value,
    descriptionMd: descriptionMd.value,
    externalUrl: externalUrl.value,
    visibility: visibility.value,
    fileId: file.value?.id ?? null,
    clearFile: clearFile.value
  }
}

async function uploadFile(event: Event) {
  const input = event.target as HTMLInputElement
  const picked = input.files?.[0]
  if (!picked) return
  const form = new FormData()
  form.append('file', picked)
  try {
    file.value = await api<FileSummary>('/api/files', { method: 'POST', body: form })
    clearFile.value = false
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '上传失败'
  }
}

async function save() {
  error.value = ''
  try {
    const saved = id.value
      ? await api<ResourceDetail>(`/api/me/resources/${id.value}`, { method: 'PUT', body: JSON.stringify(draft()) })
      : await api<ResourceDetail>('/api/me/resources', { method: 'POST', body: JSON.stringify(draft()) })
    apply(saved)
    clearFile.value = false
    if (!route.params.id) await router.replace(`/me/resources/${saved.id}`)
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '保存失败'
  }
}

async function submitReview() {
  try {
    await save()
    apply(await api<ResourceDetail>(`/api/me/resources/${id.value}/submit`, { method: 'POST' }))
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '提交失败'
  }
}

async function withdraw() {
  apply(await api<ResourceDetail>(`/api/me/resources/${id.value}/withdraw`, { method: 'POST' }))
}

function apply(item: ResourceDetail) {
  id.value = String(item.id)
  name.value = item.name
  summary.value = item.summary || ''
  category.value = item.category
  versionLabel.value = item.versionLabel || ''
  platform.value = item.platform || ''
  sourceNote.value = item.sourceNote || ''
  descriptionMd.value = item.descriptionMd || ''
  externalUrl.value = item.externalUrl || ''
  visibility.value = item.visibility
  file.value = item.file
  status.value = item.status
  reviewNote.value = item.reviewNote || ''
}

onMounted(async () => {
  if (id.value) apply(await api<ResourceDetail>(`/api/me/resources/${id.value}`))
})
</script>
