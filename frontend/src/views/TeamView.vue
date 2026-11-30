<template>
  <section class="page team-page">
    <p class="eyebrow">关于课题组</p>
    <h1>严谨求知，也让经验彼此连接。</h1>
    <p class="page-intro">围绕安全管理、人员安全、城市轨道交通安全与建筑安全，共同探索人与环境的安全边界。</p>
    <StateNote v-if="loading" text="正在加载课题组" kind="loading" />
    <StateNote v-else-if="error" :text="error" kind="error" />
    <template v-else-if="team">
      <h2>导师</h2>
      <StateNote v-if="team.advisor.length === 0" text="导师信息待补充" />
      <MemberList :members="team.advisor" />
      <h2>在读成员</h2>
      <StateNote v-if="team.current.length === 0" text="还没有公开的在读成员" />
      <MemberList :members="team.current" />
      <h2>毕业成员</h2>
      <StateNote v-if="team.alumni.length === 0" text="还没有公开的毕业成员" />
      <MemberList :members="team.alumni" />
      <h2>论文</h2>
      <StateNote v-if="papers.length === 0" text="还没有公开论文" />
      <div v-else class="card-list">
        <article v-for="paper in papers" :key="paper.id" class="plain-card">
          <h3>{{ paper.title }}</h3>
          <p>{{ paper.authors }} · {{ paper.pubYear }}<span v-if="paper.venue"> · {{ paper.venue }}</span></p>
          <a v-if="paper.url" :href="paper.url" target="_blank" rel="noreferrer">查看链接 ↗</a>
        </article>
      </div>
    </template>
  </section>
</template>

<script setup lang="ts">
import { defineComponent, h, onMounted, ref } from 'vue'
import { api } from '../api/http'
import type { Member, Page, Publication } from '../api/types'
import StateNote from '../components/StateNote.vue'

interface Team {
  advisor: Member[]
  current: Member[]
  alumni: Member[]
}

const team = ref<Team | null>(null)
const papers = ref<Publication[]>([])
const loading = ref(true)
const error = ref('')

const MemberList = defineComponent({
  props: { members: { type: Array as () => Member[], required: true } },
  setup(props) {
    return () => h('div', { class: 'card-list' }, props.members.map((member) => h('article', { class: 'plain-card', key: member.id }, [
      member.photoFileId ? h('img', { src: `/api/files/${member.photoFileId}`, alt: '', style: 'width:72px;height:72px;object-fit:cover;border-radius:50%' }) : null,
      h('h3', member.name),
      h('p', [member.title, member.organization].filter(Boolean).join(' · ')),
      h('p', member.bio || ''),
      h('p', member.researchInterests || '')
    ])))
  }
})

onMounted(async () => {
  try {
    const [teamResult, paperResult] = await Promise.all([
      api<Team>('/api/team'),
      api<Page<Publication>>('/api/publications?size=20')
    ])
    team.value = teamResult
    papers.value = paperResult.records
  } catch (reason) {
    error.value = reason instanceof Error ? reason.message : '课题组加载失败'
  } finally {
    loading.value = false
  }
})
</script>
