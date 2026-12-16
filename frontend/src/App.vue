<script setup>
import { ref } from 'vue'
import { Plus, Search } from '@lucide/vue'
import AppSidebar from './components/AppSidebar.vue'
import AppButton from './components/AppButton.vue'
import LogoMark from './components/LogoMark.vue'

const query = ref('')
const today = new Date().toLocaleDateString('en-GB', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })

function newNote() {}
</script>

<template>
  <!-- keyboard users can skip past the sidebar; visible only while focused -->
  <a href="#main"
    class="sr-only z-50 rounded-md bg-panel px-4 py-3 font-medium focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:shadow-(--shadow-float)">
    Skip to notes
  </a>

  <!-- From 768 px: the sidebar sits on the grey window and the page lives in one white panel.
       Below 768 px: a header, then the page on the grey background. -->
  <div class="flex h-dvh md:gap-3 md:bg-[image:var(--wash)] md:p-3">
    <AppSidebar v-model:query="query" :count="0" :last-edited-label="null" />

    <div
      class="flex min-w-0 flex-1 flex-col md:overflow-hidden md:rounded-lg md:border md:border-line md:bg-panel md:shadow-(--shadow-card)">
      <header class="flex min-h-14 items-center gap-3 border-b border-line bg-panel px-4 md:min-h-[72px] md:px-6">
        <span class="flex size-9 shrink-0 items-center justify-center rounded-md bg-ink text-panel md:hidden">
          <LogoMark label="Folio" />
        </span>
        <div class="min-w-0 flex-1">
          <h1 class="truncate text-[22px] leading-7 font-semibold">All notes</h1>
          <p class="truncate text-[13px] leading-[18px] text-muted max-md:hidden">{{ today }}</p>
        </div>
        <AppButton @click="newNote">
          <Plus :size="20" aria-hidden="true" /> New note
        </AppButton>
      </header>

      <!-- tabindex -1: focus target for the skip link only, not in the Tab order -->
      <main id="main" tabindex="-1" class="flex-1 overflow-y-auto p-4 outline-none md:p-6">
        <!-- phones have no sidebar, so search lives at the top of the page -->
        <label
          class="mb-4 flex h-11 items-center gap-2 rounded-md border border-line bg-panel px-3 text-muted shadow-(--shadow-card) focus-within:text-ink focus-within:outline-2 focus-within:outline-offset-2 focus-within:outline-accent md:hidden">
          <Search :size="18" aria-hidden="true" />
          <input v-model="query" type="search" placeholder="Search notes" aria-label="Search notes"
            class="min-w-0 flex-1 bg-transparent text-base text-ink outline-none placeholder:text-muted" />
        </label>
      </main>
    </div>
  </div>
</template>
