<template>
  <div class="admin-shell" :class="{ compact, 'drawer-open': mobileOpen }">
    <button v-if="mobileOpen" class="desk-backdrop" aria-label="关闭导航" @click="mobileOpen = false"></button>
    <aside class="admin-side" aria-label="后台导航">
      <router-link to="/admin" class="desk-brand" title="Safety Hub 管理台">
        <span class="desk-mark" aria-hidden="true">S</span><strong>Safety Hub</strong>
      </router-link>
      <nav id="desk-navigation">
        <router-link to="/admin" class="nav-item" title="工作台首页"><House /><span>首页</span></router-link>
        <section v-for="group in groups" :key="group.label">
          <button class="nav-item" :title="group.label" :aria-expanded="opened === group.label && !compact"
            @click="toggleGroup(group.label)">
            <component :is="group.icon" /><span>{{ group.label }}</span><ArrowDown class="nav-chevron" :class="{ up: opened === group.label }" />
          </button>
          <div v-if="opened === group.label" class="nav-children">
            <router-link v-for="[path, label] in group.items" :key="path" :to="path">{{ label }}</router-link>
          </div>
        </section>
        <router-link to="/admin/audit" class="nav-item" title="操作日志"><Clock /><span>操作日志</span></router-link>
        <router-link to="/" class="nav-item" title="访问网站"><Position /><span>访问网站</span></router-link>
      </nav>
    </aside>
    <div class="admin-main">
      <header class="admin-top">
        <button class="desk-icon" aria-controls="desk-navigation" aria-label="切换侧栏" @click="toggleNav"><Fold /></button>
        <div class="desk-crumb"><router-link to="/admin">首页</router-link><template v-if="!isHome"> / {{ label }}</template></div>
        <router-link to="/admin/reviews" class="desk-icon" title="待审核内容" aria-label="待审核内容"><Bell /></router-link>
        <router-link to="/" class="desk-icon" title="访问网站" aria-label="访问网站"><Monitor /></router-link>
        <el-dropdown trigger="click" @command="handleAccount">
          <button class="desk-account"><b>{{ name.slice(0, 1) }}</b>{{ name }}<ArrowDown /></button>
          <template #dropdown><el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu></template>
        </el-dropdown>
      </header>
      <nav class="desk-tabs" aria-label="最近打开的页面">
        <router-link v-for="tab in tabs" :key="tab.path" :to="tab.path">{{ tab.label }}</router-link>
      </nav>
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>
<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Bell, Clock, Collection, Fold, House, Monitor, Position, Setting, User } from '@element-plus/icons-vue'
import { api } from '../../api/http'
import { useAuthStore } from '../../stores/auth'

const groups = [
  { label: '内容管理', icon: Collection, items: [['/admin/reviews', '内容审核'], ['/admin/categories', '分类与标签']] },
  { label: '团队管理', icon: User, items: [['/admin/users', '账号管理'], ['/admin/members', '团队成员']] },
  { label: '科研管理', icon: Monitor, items: [['/admin/directions', '研究方向'], ['/admin/projects', '课题项目'], ['/admin/publications', '论文成果']] },
  { label: '网站设置', icon: Setting, items: [['/admin/home', '首页设置']] }
]
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const name = computed(() => auth.user?.displayName || auth.user?.username || '管理员')
const isHome = computed(() => route.path.replace(/\/$/, '') === '/admin')
const group = computed(() => groups.find(g => g.items.some(([path]) => path === route.path)))
const label = computed(() => group.value?.items.find(([path]) => path === route.path)?.[1] || String(route.meta.title || '首页'))
const opened = ref('')
const compact = ref(false)
const mobileOpen = ref(false)
const tabs = ref([{ path: '/admin', label: '首页' }])
watch(() => route.path, (path) => {
  opened.value = group.value?.label || ''
  mobileOpen.value = false
  if (!isHome.value && !tabs.value.some(tab => tab.path === path)) tabs.value.push({ path, label: label.value })
}, { immediate: true })
function toggleNav() {
  if (window.matchMedia('(max-width: 760px)').matches) {
    compact.value = false
    mobileOpen.value = !mobileOpen.value
  } else {
    compact.value = !compact.value
  }
}
function toggleGroup(label: string) {
  opened.value = compact.value || opened.value !== label ? label : ''
  compact.value = false
}
async function handleAccount(command: string) {
  if (command === 'profile') return router.push('/me')
  try {
    await api('/api/auth/logout', { method: 'POST' })
  } finally {
    auth.clear()
    await router.replace('/login')
  }
}
</script>
