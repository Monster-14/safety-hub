<template>
  <p class="state" :class="{ error: kind === 'error', 'is-loading': kind === 'loading' }" :role="kind === 'error' ? 'alert' : 'status'">{{ text }}</p>
</template>

<script setup lang="ts">
defineProps<{ text: string; kind?: 'empty' | 'error' | 'loading' }>()
</script>
