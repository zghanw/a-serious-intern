<script setup>
import { onBeforeUnmount, onMounted, useTemplateRef } from 'vue'
import { FileText, Search } from '@lucide/vue'
import LogoMark from './LogoMark.vue'

// The PC sidebar (hidden below 768 px, where the page shows its own search field).
defineProps({
  count: { type: Number, required: true },
  lastEditedLabel: { type: String, default: null }, // already formatted, e.g. "5 min ago"
})
const query = defineModel('query', { type: String, required: true })
const search = useTemplateRef('search')

// Ctrl+K (Cmd+K on Mac) jumps to search, as in most apps.
function onKeydown(event) {
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    search.value?.focus()
  }
}
onMounted(() => window.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => window.removeEventListener('keydown', onKeydown))

const groupLabel = 'text-[12px] leading-4 font-medium tracking-[0.06em] text-muted uppercase'
const card = 'rounded-lg border border-line bg-panel shadow-(--shadow-card)'
</script>

<template>
  <aside aria-label="Folio" class="hidden w-[244px] shrink-0 flex-col gap-3 md:flex">
    <!-- workspace card -->
    <div :class="card" class="flex items-center gap-3 p-2.5">
      <span class="flex size-9 shrink-0 items-center justify-center rounded-md bg-ink text-panel">
        <LogoMark />
      </span>
      <span class="min-w-0">
        <span class="block truncate text-sm font-semibold">Folio</span>
        <span class="block truncate text-[13px] leading-[18px] text-muted">Notes workspace</span>
      </span>
    </div>

    <!-- search -->
    <label :class="card" class="flex h-10 items-center gap-2 px-3 text-muted focus-within:text-ink focus-within:outline-2 focus-within:outline-offset-2 focus-within:outline-accent">
      <Search :size="18" aria-hidden="true" />
      <input ref="search" v-model="query" type="search" placeholder="Search notes" aria-label="Search notes"
        aria-keyshortcuts="Control+K Meta+K" class="min-w-0 flex-1 bg-transparent text-sm text-ink outline-none placeholder:text-muted"
        @keydown.escape="query = ''" />
      <span aria-hidden="true" class="flex gap-1">
        <kbd v-for="key in ['Ctrl', 'K']" :key="key"
          class="inline-flex h-5 min-w-5 items-center justify-center rounded-[6px] border border-line bg-panel px-1 font-mono text-[11px] font-medium text-muted shadow-(--shadow-card)">{{ key }}</kbd>
      </span>
    </label>

    <!-- navigation: one view; clicking it clears the search to show every note -->
    <nav aria-label="Notes" class="-mx-3 flex flex-1 flex-col gap-0.5 px-3">
      <div :class="groupLabel" class="px-3 pt-1 pb-1.5">Library</div>
      <div class="relative">
        <button type="button" aria-current="page" @click="query = ''"
          class="flex h-9 w-full cursor-pointer items-center gap-3 rounded-md border border-line bg-panel px-3 text-sm font-medium shadow-(--shadow-card) before:absolute before:inset-y-1.5 before:-left-3 before:w-[3px] before:rounded-r-full before:bg-accent">
          <FileText :size="18" aria-hidden="true" />
          <span class="flex-1 text-left">All notes</span>
          <span class="rounded-full border border-line bg-panel px-2 text-[12px] leading-[18px] font-semibold text-accent tabular-nums">
            {{ count }}<span class="sr-only"> notes</span>
          </span>
        </button>
      </div>
    </nav>

    <!-- last edited -->
    <div :class="card" class="p-3">
      <div :class="groupLabel">Last edited</div>
      <div class="mt-1 text-xl font-semibold">{{ lastEditedLabel ?? 'No notes yet' }}</div>
    </div>
  </aside>
</template>
