<template>
  <section v-if="directions.length" id="research" class="section rm-section" aria-labelledby="research-title">
    <div class="rm-heading">
      <div><p class="eyebrow">研究方向</p><h2 id="research-title">关注人的安全，<br class="rm-mobile-break">也关注系统的韧性。</h2></div>
      <div class="rm-intro"><p>从个体到城市，让研究回应真实的安全问题。</p><span>选择一个领域，走进我们的研究。</span></div>
    </div>
    <div ref="rail" class="rm-rail" role="region" aria-label="研究方向媒体卡片" @scroll.passive="syncScroll">
      <article v-for="(item, index) in directions" :key="item.code" class="rm-card" :class="{ 'is-active': active === index }" :data-code="item.code">
        <img v-if="researchMedia[item.code]" class="rm-photo" :src="researchMedia[item.code].image" :alt="researchMedia[item.code].alt" loading="lazy" decoding="async" width="1200" height="900">
        <div class="rm-shade" aria-hidden="true"></div>
        <button class="rm-select" :aria-label="`展开${item.name}`" :aria-pressed="active === index" @click="select(index)" @keydown="onKey($event, index)"></button>
        <span class="rm-card-index" aria-hidden="true">{{ String(index + 1).padStart(2, '0') }}</span>
        <div class="rm-copy">
          <span class="rm-kicker">{{ researchMedia[item.code]?.label || '探索安全科学的实践与方法' }}</span>
          <h3>{{ item.name }}</h3>
          <div class="rm-expanded">
            <p>{{ item.summary }}</p>
            <span class="rm-tags">{{ directionArt[item.code] || '安全科学研究' }}</span>
            <router-link class="rm-detail" :to="`/research/${item.code}`" :tabindex="active === index || mobile ? 0 : -1">了解研究 <span aria-hidden="true">↗</span></router-link>
          </div>
        </div>
        <span class="rm-open" aria-hidden="true">↗</span>
      </article>
    </div>
    <div class="rm-footer">
      <div class="rm-pagination"><span class="rm-count" aria-live="polite">{{ String(active + 1).padStart(2, '0') }} <span>/ {{ String(directions.length).padStart(2, '0') }}</span></span><div class="rm-dots" role="group" aria-label="选择研究方向"><button v-for="(item, index) in directions" :key="item.code" :class="{ 'is-active': active === index }" :aria-label="item.name" :aria-pressed="active === index" @click="select(index)"></button></div></div>
      <div class="rm-arrows"><button aria-label="上一个研究方向" :disabled="directions.length < 2" @click="select((active - 1 + directions.length) % directions.length)">←</button><button aria-label="下一个研究方向" :disabled="directions.length < 2" @click="select((active + 1) % directions.length)">→</button></div>
    </div>
    <p class="rm-credit">照片为研究场景示意。<a v-if="currentMedia" :href="currentMedia.source" target="_blank" rel="noopener noreferrer">{{ currentMedia.author }} / Unsplash ↗</a></p>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import type { Direction } from '../api/types'
import { directionArt } from '../api/labels'
import { researchMedia } from '../data/researchMedia'
import '../styles/research-media.css'

const props = defineProps<{ directions: Direction[] }>()
const active = ref(0)
const mobile = ref(false)
const rail = ref<HTMLElement | null>(null)
const currentMedia = computed(() => researchMedia[props.directions[active.value]?.code || ''])
let query: MediaQueryList | undefined
let frame = 0
let scrollTimer: ReturnType<typeof setTimeout> | undefined
let selecting = false
function scrollToCard(index: number, smooth = true) {
  const track = rail.value
  const card = track?.children[index] as HTMLElement | undefined
  if (!track || !card || !mobile.value) return
  track.scrollTo({ left: card.offsetLeft - (track.children[0] as HTMLElement).offsetLeft, behavior: smooth && !window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'smooth' : 'instant' })
}
function select(index: number, focus = false) {
  active.value = index
  selecting = true
  clearTimeout(scrollTimer)
  scrollToCard(index)
  scrollTimer = setTimeout(() => { selecting = false; syncScroll() }, 600)
  if (focus) (rail.value?.children[index]?.querySelector('.rm-select') as HTMLButtonElement)?.focus({ preventScroll: true })
}
function onKey(event: KeyboardEvent, index: number) {
  const count = props.directions.length
  const target = event.key === 'ArrowRight' ? (index + 1) % count : event.key === 'ArrowLeft' ? (index - 1 + count) % count : event.key === 'Home' ? 0 : event.key === 'End' ? count - 1 : -1
  if (target < 0) return
  event.preventDefault()
  select(target, true)
}
function syncScroll() {
  if (!mobile.value || !rail.value || selecting) return
  cancelAnimationFrame(frame)
  frame = requestAnimationFrame(() => {
    const track = rail.value
    if (!track) return
    const first = (track.children[0] as HTMLElement)?.offsetLeft || 0
    let nearest = 0
    Array.from(track.children).forEach((card, index) => {
      if (Math.abs((card as HTMLElement).offsetLeft - first - track.scrollLeft) < Math.abs((track.children[nearest] as HTMLElement).offsetLeft - first - track.scrollLeft)) nearest = index
    })
    active.value = nearest
  })
}
function updateLayout() {
  mobile.value = !!query?.matches
  nextTick(() => {
    if (mobile.value) scrollToCard(active.value, false)
    else if (rail.value) rail.value.scrollLeft = 0
  })
}
watch(() => props.directions.length, count => { active.value = Math.max(0, Math.min(active.value, count - 1)) })
onMounted(() => { query = window.matchMedia('(max-width: 760px)'); updateLayout(); query.addEventListener('change', updateLayout) })
onBeforeUnmount(() => { query?.removeEventListener('change', updateLayout); cancelAnimationFrame(frame); clearTimeout(scrollTimer) })
</script>
