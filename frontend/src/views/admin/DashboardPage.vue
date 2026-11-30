<template>
  <div class="hub-dashboard">
    <div class="welcome-row">
      <section class="work-card welcome-card">
        <div class="welcome-head"><span class="profile-tile" aria-hidden="true">{{ name.slice(0, 1) }}</span>
          <div><h1>{{ greeting }}，{{ name }}</h1><p>在这里查看课题组动态，处理内容审核与网站事务。</p></div>
        </div>
        <div class="desk-time"><time>{{ now.toLocaleTimeString('zh-CN', { hour12: false }) }}</time>
          <span>{{ now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }) }}</span>
        </div>
      </section>
      <section class="feature-card" aria-label="内容工具">
        <Collection class="feature-art" aria-hidden="true" />
        <router-link :to="slides[slide].path"><strong>{{ slides[slide].title }}</strong><span>{{ slides[slide].text }}</span></router-link>
        <div class="feature-controls"><div class="slide-marks" aria-hidden="true"><i v-for="(_, i) in slides" :key="i" :class="{ on: i === slide }"></i></div>
          <button aria-label="上一项" @click="changeSlide(-1)"><ArrowLeft /></button>
          <button aria-label="下一项" @click="changeSlide(1)"><ArrowRight /></button>
        </div>
      </section>
    </div>
    <div v-if="failed" role="alert" class="dash-error">部分数据加载失败。<button @click="load" :disabled="loading">重新加载</button></div>
    <div class="metric-grid" aria-label="管理概览">
      <router-link v-for="metric in metrics" :key="metric.label" :to="metric.path" class="work-card metric">
        <span class="color-icon" :class="metric.color"><component :is="metric.icon" /></span>
        <div><strong>{{ metric.value ?? '—' }}</strong><span>{{ metric.label }}</span></div>
      </router-link>
    </div>
    <div class="dashboard-pair">
      <section class="work-card dash-panel">
        <h2>快捷入口</h2>
        <nav class="shortcut-grid" aria-label="快捷入口">
          <router-link v-for="entry in shortcuts" :key="entry.path" :to="entry.path">
            <i class="color-icon" :class="entry.color"><component :is="entry.icon" /></i>{{ entry.label }}
          </router-link>
        </nav>
      </section>
      <section class="work-card dash-panel">
        <header><h2>最近操作</h2><router-link to="/admin/audit">全部日志 ›</router-link></header>
        <ol v-if="logs?.length" class="desk-timeline">
          <li v-for="log in logs" :key="log.id"><time>{{ formatTime(log.createdAt) }}</time>
            <strong>{{ actionNames[log.action] || log.action }}</strong><small v-if="log.detail">{{ log.detail }}</small>
          </li>
        </ol>
        <p v-else class="dash-note">{{ loading ? '正在读取日志…' : logs ? '暂无操作记录。内容审核和资料维护记录将出现在这里。' : '日志暂时不可用。' }}</p>
      </section>
    </div>
    <section class="work-card dash-panel">
      <header><h2>研究方向</h2><router-link to="/admin/directions">管理方向 ›</router-link></header>
      <div v-if="directions?.length" class="field-grid"><div v-for="dir in directions" :key="dir.id">
        <strong>{{ dir.name }}</strong><p>{{ dir.summary }}</p>
      </div></div>
      <p v-else class="dash-note">{{ loading ? '正在读取研究方向…' : directions ? '可在「管理方向」中添加研究方向。' : '研究方向暂时不可用。' }}</p>
    </section>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ArrowLeft, ArrowRight, Collection, Compass, Document, FolderOpened, Reading, Setting, Tickets, User } from '@element-plus/icons-vue'
import { api } from '../../api/http'
import type { Page } from '../../api/types'
import { formatTime } from '../../api/labels'
import { useAuthStore } from '../../stores/auth'

interface Log { id: number; action: string; detail: string | null; createdAt: string }
interface Direction { id: number; name: string; summary: string }
const auth = useAuthStore()
const name = computed(() => auth.user?.displayName || auth.user?.username || '管理员')
const now = ref(new Date())
const greeting = computed(() => now.value.getHours() < 12 ? '上午好' : now.value.getHours() < 18 ? '下午好' : '晚上好')
let timer: number
const slides = [
  { title: '课题组知识博客', text: '记录研究方法，分享组会笔记', path: '/me/posts/new' },
  { title: '共享研究资源', text: '上传工具、模板与学习资料', path: '/me/resources/new' },
  { title: '维护网站首页', text: '编辑课题组介绍与推荐内容', path: '/admin/home' }
]
const slide = ref(0)
function changeSlide(step: number) { slide.value = (slide.value + step + slides.length) % slides.length }
const users = ref<number>()
const papers = ref<number>()
const queue = ref<number>()
const directions = ref<Direction[]>()
const logs = ref<Log[]>()
const loading = ref(true)
const failed = ref(false)
const metrics = computed(() => [
  { label: '账号总数', value: users.value, path: '/admin/users', icon: User, color: 'slate' },
  { label: '研究方向', value: directions.value?.length, path: '/admin/directions', icon: Compass, color: 'mint' },
  { label: '论文成果', value: papers.value, path: '/admin/publications', icon: Reading, color: 'blue' },
  { label: '待审核内容', value: queue.value, path: '/admin/reviews', icon: Tickets, color: 'amber' }
])
const shortcuts = [
  { label: '账号管理', path: '/admin/users', icon: User, color: 'slate' },
  { label: '团队成员', path: '/admin/members', icon: Collection, color: 'mint' },
  { label: '内容审核', path: '/admin/reviews', icon: Tickets, color: 'blue' },
  { label: '首页设置', path: '/admin/home', icon: Setting, color: 'violet' },
  { label: '课题项目', path: '/admin/projects', icon: FolderOpened, color: 'coral' },
  { label: '论文成果', path: '/admin/publications', icon: Document, color: 'cyan' }
]
const actionNames: Record<string, string> = {
  CREATE_USER: '创建账号', CHANGE_ROLE: '调整账号角色', ENABLE_USER: '启用账号', DISABLE_USER: '停用账号',
  SAVE_CATEGORY: '更新分类', DELETE_CATEGORY: '删除分类', DELETE_TAG: '删除标签', SAVE_DIRECTION: '更新研究方向',
  SAVE_PROJECT: '更新课题项目', DELETE_PROJECT: '删除课题项目', SAVE_MEMBER: '更新成员资料', DELETE_MEMBER: '删除成员资料',
  SAVE_PUBLICATION: '更新论文成果', DELETE_PUBLICATION: '删除论文成果', SAVE_HOME: '更新网站首页',
  APPROVE_POST: '文章审核通过', REJECT_POST: '退回文章', PUBLISH_POST: '发布文章', UNPUBLISH_POST: '下架文章',
  APPROVE_RESOURCE: '资源审核通过', REJECT_RESOURCE: '退回资源', PUBLISH_RESOURCE: '发布资源', UNPUBLISH_RESOURCE: '下架资源'
}
async function total(endpoint: string) {
  return (await api<Page<unknown>>('/api/admin/' + endpoint + '?size=1')).total
}
async function load() {
  loading.value = true
  failed.value = false
  const results = await Promise.allSettled([
    total('users').then(value => { users.value = value }),
    api<Direction[]>('/api/admin/directions').then(value => { directions.value = value }),
    total('publications').then(value => { papers.value = value }),
    Promise.all([total('posts/pending'), total('resources/pending')]).then(([posts, resources]) => { queue.value = posts + resources }),
    api<Page<Log>>('/api/admin/audit-logs?size=4').then(value => { logs.value = value.records })
  ])
  failed.value = results.some(result => result.status === 'rejected')
  loading.value = false
}
onMounted(() => {
  timer = window.setInterval(() => { now.value = new Date() }, 1000)
  void load()
})
onUnmounted(() => window.clearInterval(timer))
</script>
