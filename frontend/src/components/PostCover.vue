<template>
  <div class="note-cover" :class="tone" aria-hidden="true">
    <div class="note-cover-grid"></div>
    <div class="note-sheet"><span>Safety Hub / 研究手记</span><strong>{{ label }}</strong><svg viewBox="0 0 220 85"><path d="M8 72H212M8 8V72"/><path class="note-plot" d="m15 60 28-9 27 6 29-24 28 9 27-22 29 6 23-18"/><circle cx="99" cy="33" r="4"/><circle cx="154" cy="20" r="4"/></svg><div class="note-lines"></div></div>
    <span class="note-cover-caption">{{ category || '科研方法' }}</span>
  </div>
</template>
<script setup lang="ts">
import { computed } from 'vue'
const props = defineProps<{ category?: string | null }>()
const tone = computed(() => props.category === '科研绘图' || props.category === '实验与仿真' ? 'tone-blue' : props.category === '论文写作' || props.category === '组会笔记' ? 'tone-sand' : 'tone-green')
const label = computed(() => ({ '文献阅读': '从阅读，到理解。', '论文写作': '让思考，有迹可循。', '科研绘图': '把发现，清晰呈现。', '编程实践': '有序积累，持续探索。', '实验与仿真': '记录每一次验证。', '组会笔记': '在交流中，向前一步。' }[props.category || ''] || '研究，始于一个问题。'))
</script>
