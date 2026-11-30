<template>
  <section class="panel narrow">
    <div class="panel-head"><h1>首页文案</h1></div>
    <el-alert v-if="error" :title="error" type="error" show-icon class="panel-alert" />
    <el-form label-width="88px">
      <el-form-item label="首页介绍"><el-input v-model="intro" type="textarea" :rows="5" /></el-form-item>
      <el-form-item label="页脚"><el-input v-model="footerNote" /></el-form-item>
      <el-form-item label="推荐文章"><el-input v-model="featureIds" placeholder="文章编号，逗号分隔" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form-item>
    </el-form>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, ref } from 'vue'
import { api } from '../../api/http'
import type { HomeView } from '../../api/types'
import { useAdminAction } from './useAdmin'

const { error, run } = useAdminAction()
const intro = ref('')
const footerNote = ref('')
const featureIds = ref('')

async function load() {
  await run(async () => {
    const home = await api<HomeView>('/api/home')
    intro.value = home.intro
    footerNote.value = home.footerNote
    featureIds.value = home.featuredPosts.map((post) => post.id).join(',')
  })
}

async function save() {
  await run(async () => {
    const postIds = featureIds.value.split(/[,，]/).map((item) => Number(item.trim())).filter((item) => item > 0)
    await api('/api/admin/home', { method: 'PUT', body: JSON.stringify({ intro: intro.value, footerNote: footerNote.value, postIds }) })
    ElMessage.success('首页文案已保存')
  })
}

onMounted(load)
</script>
