<template>
  <section class="page">
    <p class="eyebrow">文章</p>
    <h1>{{ id ? '编辑文章' : '新文章' }}</h1>
    <p v-if="status" class="banner" :class="{ warn: status === 'REJECTED' || status === 'PENDING' }">
      {{ statusLabel[status] }}<span v-if="reviewNote">：{{ reviewNote }}</span>
      <span v-if="status === 'APPROVED'">。保存后会生成待审核修订，已发布版本保持不变。</span>
    </p>
    <form class="form-grid" @submit.prevent="save">
      <label class="field">标题<input v-model="title" required maxlength="200" /></label>
      <label class="field">摘要<textarea v-model="summary" rows="3"></textarea></label>
      <label class="field">分类
        <select v-model="categoryId">
          <option value="">请选择</option>
          <option v-for="item in categories" :key="item.id" :value="String(item.id)">{{ item.name }}</option>
        </select>
      </label>
      <fieldset class="audience-picker" :disabled="status === 'PENDING'">
        <legend>谁可以阅读这篇文章？</legend>
        <div class="audience-options">
          <label><input type="radio" v-model="visibility" name="audience" value="PUBLIC" />
            <span><strong>公开阅读</strong><small>所有访客均可阅读。</small></span>
          </label>
          <label><input type="radio" v-model="visibility" name="audience" value="GROUP" />
            <span><strong>仅课题组成员可见</strong><small>成员登录后可阅读正文、查看配图和下载附件。</small></span>
          </label>
        </div>
      </fieldset>
      <label class="field">标签<input v-model="tags" placeholder="用逗号分隔，最多 8 个" /></label>
      <MdEditor v-model="contentMd" language="zh-CN" :preview="false" :on-upload-img="uploadImage" />
      <label class="field">附件<input type="file" @change="uploadAttachment" /></label>
      <ul>
        <li v-for="file in attachments" :key="file.id">{{ file.name }} <button type="button" @click="removeAttachment(file.id)">移除</button></li>
      </ul>
      <StateNote v-if="error" :text="error" kind="error" />
      <div class="split">
        <button v-if="status !== 'PENDING'" :disabled="busy" class="button" type="submit">保存草稿</button>
        <button v-if="status !== 'PENDING'" :disabled="busy" class="button primary" type="button" @click="submitReview">保存并提交审核</button>
        <button v-if="status === 'PENDING'" class="button" type="button" @click="withdraw">撤回审核</button>
      </div>
    </form>
    <h2>预览</h2>
    <MarkdownView editor-id="post-editor-preview" :text="contentMd" />
  </section>
</template>

<script setup lang="ts">
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, HttpError } from '../api/http'
import { statusLabel } from '../api/labels'
import type { Category, FileSummary, PostDetail } from '../api/types'
import MarkdownView from '../components/MarkdownView.vue'
import StateNote from '../components/StateNote.vue'

const route = useRoute()
const router = useRouter()
const id = ref(route.params.id ? String(route.params.id) : '')
const title = ref('')
const summary = ref('')
const contentMd = ref('')
const categoryId = ref('')
const visibility = ref('PUBLIC')
const tags = ref('')
const attachments = ref<FileSummary[]>([])
const categories = ref<Category[]>([])
const status = ref('')
const reviewNote = ref('')
const error = ref('')
const busy = ref(false)

function draft() {
  return {
    title: title.value,
    summary: summary.value,
    contentMd: contentMd.value,
    categoryId: categoryId.value ? Number(categoryId.value) : null,
    visibility: visibility.value,
    tags: tags.value.split(/[,，]/).map((item) => item.trim()).filter(Boolean),
    attachmentIds: attachments.value.map((file) => file.id)
  }
}

async function uploadImage(files: File[], callback: (urls: string[]) => void) {
  const urls: string[] = []
  for (const file of files) {
    const form = new FormData()
    form.append('file', file)
    const saved = await api<FileSummary>('/api/files', { method: 'POST', body: form })
    urls.push(`/api/files/${saved.id}`)
  }
  callback(urls)
}

async function uploadAttachment(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  const form = new FormData()
  form.append('file', file)
  try {
    attachments.value.push(await api<FileSummary>('/api/files', { method: 'POST', body: form }))
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '附件上传失败'
  } finally {
    input.value = ''
  }
}

function removeAttachment(fileId: number) {
  attachments.value = attachments.value.filter((file) => file.id !== fileId)
}

async function save() {
  return persist(false)
}

async function persist(submit: boolean) {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    const saved = id.value
      ? await api<PostDetail>(`/api/me/posts/${id.value}`, { method: 'PUT', body: JSON.stringify(draft()) })
      : await api<PostDetail>('/api/me/posts', { method: 'POST', body: JSON.stringify(draft()) })
    apply(saved)
    if (!route.params.id) await router.replace(`/me/posts/${saved.id}`)
    if (submit) {
      apply(await api<PostDetail>(`/api/me/posts/${saved.id}/submit`, { method: 'POST' }))
    }
  } catch (reason) {
    error.value = reason instanceof HttpError ? reason.message : '操作失败，请重试'
  } finally {
    busy.value = false
  }
}

async function submitReview() {
  await persist(true)
}

async function withdraw() {
  apply(await api<PostDetail>(`/api/me/posts/${id.value}/withdraw`, { method: 'POST' }))
}

function apply(post: PostDetail) {
  id.value = String(post.id)
  title.value = post.title
  summary.value = post.summary || ''
  contentMd.value = post.contentMd || ''
  categoryId.value = post.categoryId ? String(post.categoryId) : ''
  visibility.value = post.visibility
  tags.value = post.tags.join(', ')
  attachments.value = post.attachments || []
  status.value = post.status
  reviewNote.value = post.reviewNote || ''
}

onMounted(async () => {
  categories.value = await api<Category[]>('/api/categories')
  if (id.value) apply(await api<PostDetail>(`/api/me/posts/${id.value}`))
})
</script>
