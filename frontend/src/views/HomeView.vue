<template>
  <div>
    <StateNote v-if="loading" text="正在加载首页" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <template v-else-if="home">
      <section class="hero" id="home">
        <div class="hero-copy">
          <div class="intro-label">安全科学研究与知识共享</div>
          <h1>理解风险，<br>守护日常。</h1>
          <p>{{ home.intro }}</p>
          <div class="hero-actions">
            <router-link class="button primary" to="/research">探索研究方向 <span>↗</span></router-link>
            <router-link class="text-link" to="/blog">走进知识社区 <span>→</span></router-link>
          </div>
          <div class="hero-note"><span class="line-mark"></span><span>从人的行为，到城市系统的安全。</span></div>
        </div>
        <router-link class="hero-scene" to="/research/transit" aria-label="了解城市轨道交通安全研究">
          <img src="/research-media/transit.jpg" alt="地下车站内进站的地铁列车，研究场景示意" fetchpriority="high" width="1200" height="1800" />
          <div class="scene-caption"><span>城市轨道交通安全</span><strong>让每一程，都更安心。</strong><span class="scene-link">走进研究现场 <span>↗</span></span></div>
          <span class="scene-credit">场景摄影 / Richard Stachmann · Unsplash</span>
        </router-link>
      </section>
      <div class="research-strip">
        <span class="strip-title">围绕真实问题，探索安全边界</span>
        <template v-for="(item, index) in home.directions" :key="item.id">
          <router-link :to="`/research/${item.code}`">{{ item.name }}</router-link>
          <i v-if="index < home.directions.length - 1"></i>
        </template>
      </div>
      <ResearchMediaCarousel :directions="home.directions" />
      <section class="team section">
        <div class="about-scene"><img src="/research-media/management.jpg" alt="工程人员在现场检查与交流，研究场景示意" loading="lazy" /><span>从现场的问题出发</span><small>场景摄影 / RONNAKORN TRIRAGANON · Unsplash</small></div>
        <div class="team-copy">
          <p class="eyebrow">关于课题组</p>
          <h2>严谨求知，<br>也让经验彼此连接。</h2>
          <p>围绕安全管理、人员安全、城市轨道交通安全与建筑安全开展研究。</p>
          <div v-if="home.advisor" class="profile-placeholder">
            <div>
              <strong>{{ home.advisor?.name || '导师介绍' }}</strong>
              <span>{{ advisorLine }}</span>
            </div>
          </div>
          <router-link class="text-link" to="/team">了解课题组 <span>→</span></router-link>
        </div>
      </section>
      <section class="section journal">
        <div class="section-heading">
          <div><p class="eyebrow">知识博客</p><h2>把走过的路，写给后来的人。</h2></div>
          <router-link class="text-link" to="/blog">浏览文章 <span>→</span></router-link>
        </div>
        <StateNote v-if="!featured" text="还没有已发布的文章" />
        <div v-else class="journal-grid">
          <router-link class="featured-post" :to="`/blog/${featured.id}`">
            <PostCover :category="featured.categoryName" />
            <div class="post-content">
              <span class="tag">{{ featured.categoryName || '文章' }}</span>
              <h3>{{ featured.title }}</h3>
              <p>{{ featured.summary }}</p>
              <div class="post-meta"><span>{{ featured.authorName }}</span><span>{{ formatTime(featured.publishedAt) }}</span></div>
            </div>
          </router-link>
          <div class="post-list">
            <router-link v-for="post in morePosts" :key="post.id" class="post-row" :to="`/blog/${post.id}`">
              <span class="tag">{{ post.categoryName || '文章' }}</span>
              <h3>{{ post.title }}</h3>
              <p>{{ post.summary }}</p>
            </router-link>
          </div>
        </div>
      </section>
      <section class="resources section">
        <div class="section-heading">
          <div><p class="eyebrow">资源中心</p><h2>顺手的工具，也是一种助力。</h2></div>
          <router-link class="text-link" to="/resources">查看全部 <span>→</span></router-link>
        </div>
        <StateNote v-if="home.resources.length === 0" text="还没有已发布的资源" />
        <div v-else class="resource-grid">
          <router-link v-for="item in home.resources" :key="item.id" class="resource" :to="`/resources/${item.id}`">
            <ResourceGlyph :category="item.category" />
            <div><span class="resource-kind">{{ resourceCategoryLabel[item.category] || '资源' }}</span><h3>{{ item.name }}</h3><p>{{ item.summary }}</p></div>
            <span>↗</span>
          </router-link>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api/http'
import { formatTime, resourceCategoryLabel } from '../api/labels'
import type { HomeView, PostCard } from '../api/types'
import PostCover from '../components/PostCover.vue'
import ResourceGlyph from '../components/ResourceGlyph.vue'
import StateNote from '../components/StateNote.vue'
import ResearchMediaCarousel from '../components/ResearchMediaCarousel.vue'

const home = ref<HomeView | null>(null)
const loading = ref(true)
const error = ref('')

const featured = computed(() => {
  const selected = home.value?.featuredPosts[0] || home.value?.latestPosts[0]
  if (!selected) return null
  const latest = home.value?.latestPosts.find(post => post.id === selected.id)
  return { ...selected, categoryName: selected.categoryName || latest?.categoryName }
})
const morePosts = computed(() => {
  const latest = home.value?.latestPosts || []
  return latest.filter((post: PostCard) => post.id !== featured.value?.id).slice(0, 3)
})
const advisorLine = computed(() => {
  const advisor = home.value?.advisor
  if (!advisor) return '待补充姓名、职称与所属单位'
  return [advisor.title, advisor.organization].filter(Boolean).join(' · ') || '待补充职称与所属单位'
})

onMounted(async () => {
  try {
    home.value = await api<HomeView>('/api/home')
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : '首页加载失败'
  } finally {
    loading.value = false
  }
})
</script>
