<template>
  <MdPreview :id="editorId" :model-value="text || ''" language="zh-CN" />
</template>

<script setup lang="ts">
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import 'katex/dist/katex.min.css'

defineProps<{ text: string; editorId: string }>()
</script>
