<script setup>
import { FileText } from '@lucide/vue'

defineProps({
  title: { type: String, required: true },
  body: { type: String, default: null },
})
</script>

<template>
  <div class="flex flex-col items-center rounded-lg border border-dashed border-line bg-panel px-6 py-12 text-center">
    <span aria-hidden="true" class="mb-4 flex size-12 items-center justify-center rounded-md border border-line bg-panel text-muted shadow-(--shadow-card)">
      <FileText :size="22" />
    </span>
    <h2 class="text-lg font-semibold break-words">{{ title }}</h2>
    <p v-if="body" class="mt-2 text-base text-muted">{{ body }}</p>
    <div class="mt-5"><slot /></div>
  </div>
</template>
