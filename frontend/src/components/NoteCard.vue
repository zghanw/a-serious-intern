<script setup>
import { Pencil, Trash2 } from '@lucide/vue'
import AppButton from './AppButton.vue'
import { timeAgo } from '../notes.js'

defineProps({
  note: { type: Object, required: true },
  now: { type: Number, required: true }, // ticks every minute so "5 min ago" stays true
})
defineEmits(['edit', 'delete'])
</script>

<template>
  <article
    class="flex flex-col gap-2 rounded-lg border border-line bg-panel p-4 shadow-(--shadow-card) transition-shadow duration-200 hover:shadow-(--shadow-float) md:p-5">
    <h2 class="line-clamp-2 text-base font-semibold break-words">{{ note.title }}</h2>
    <!-- plain text: Vue escapes it, and pre-wrap keeps the user's line breaks -->
    <p v-if="note.content" class="line-clamp-3 text-sm leading-relaxed break-words whitespace-pre-wrap text-muted">
      {{ note.content }}</p>
    <div class="mt-auto flex items-center gap-1 pt-2">
      <span class="flex-1 text-[13px] text-muted">Edited {{ timeAgo(note.updatedAt, now) }}</span>
      <AppButton variant="ghost" icon :aria-label="`Edit &quot;${note.title}&quot;`" @click="$emit('edit')">
        <Pencil :size="18" aria-hidden="true" />
      </AppButton>
      <AppButton variant="ghost" icon :aria-label="`Delete &quot;${note.title}&quot;`" class="hover:text-danger" @click="$emit('delete')">
        <Trash2 :size="18" aria-hidden="true" />
      </AppButton>
    </div>
  </article>
</template>
