<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { Plus, Search } from '@lucide/vue'
import AppSidebar from './components/AppSidebar.vue'
import AppButton from './components/AppButton.vue'
import LogoMark from './components/LogoMark.vue'
import NoteCard from './components/NoteCard.vue'
import NoteEditor from './components/NoteEditor.vue'
import ConfirmDelete from './components/ConfirmDelete.vue'
import LoadingCards from './components/LoadingCards.vue'
import EmptyState from './components/EmptyState.vue'
import ErrorState from './components/ErrorState.vue'
import ToastHost from './components/ToastHost.vue'
import { useNotes } from './useNotes.js'
import { matchesQuery, timeAgo } from './notes.js'
import { toast } from './toast.js'

const { notes, status, load, save, remove } = useNotes()
onMounted(load)

const query = ref('')
const shown = computed(() => notes.value.filter((note) => matchesQuery(note, query.value)))

// "5 min ago" labels re-render once a minute.
const now = ref(Date.now())
const ticker = setInterval(() => (now.value = Date.now()), 60_000)
onBeforeUnmount(() => clearInterval(ticker))
const lastEditedLabel = computed(() => (notes.value[0] ? timeAgo(notes.value[0].updatedAt, now.value) : null))

const today = new Date().toLocaleDateString('en-GB', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })

// Which dialog is open: null = closed. editing: {} for a new note, or the note being edited.
const editing = ref(null)
const deleting = ref(null)

async function saveNote(draft) {
  try {
    await save(draft)
    toast(draft.id ? 'Note saved' : 'Note created')
    editing.value = null
  } catch (error) {
    if (error.status !== 404) throw error // the editor shows it and keeps the text
    editing.value = null
    toast(error.message, 'info')
    await focusList() // the card whose Edit button opened the editor is gone
  }
}

async function deleteNote(note) {
  try {
    await remove(note)
    toast('Note deleted')
  } catch (error) {
    if (error.status !== 404) throw error // the dialog shows it
    toast(error.message, 'info')
  }
  deleting.value = null
  await focusList() // the card whose Delete button opened the dialog is gone
}

// When a dialog closes, the browser returns focus to the button that opened it. If that button's card
// was just removed, focus would fall to the top of the page; put it on the notes list instead.
// Wait for Vue to close the dialog first: while a modal is open, the rest of the page can't take focus.
async function focusList() {
  await nextTick()
  document.getElementById('main').focus()
}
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
    <AppSidebar v-model:query="query" :count="notes.length" :last-edited-label="lastEditedLabel" />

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
        <AppButton @click="editing = {}">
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

        <LoadingCards v-if="status === 'loading'" />
        <ErrorState v-else-if="status === 'error'" @retry="load" />
        <EmptyState v-else-if="notes.length === 0" title="No notes yet" body="Create your first note to get started.">
          <AppButton @click="editing = {}">
            <Plus :size="20" aria-hidden="true" /> New note
          </AppButton>
        </EmptyState>
        <EmptyState v-else-if="shown.length === 0" :title="`No notes match &quot;${query.trim()}&quot;`"
          body="Try another word, or clear the search.">
          <AppButton variant="outline" @click="query = ''">Clear search</AppButton>
        </EmptyState>
        <template v-else>
          <p v-if="query.trim()" class="mb-3 text-sm text-muted" aria-live="polite">
            {{ shown.length }} of {{ notes.length }} notes match "{{ query.trim() }}"
          </p>
          <div class="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
            <NoteCard v-for="note in shown" :key="note.id" :note="note" :now="now"
              @edit="editing = note" @delete="deleting = note" />
          </div>
        </template>
      </main>
    </div>
  </div>

  <NoteEditor :note="editing" :save="saveNote" @close="editing = null" />
  <ConfirmDelete :note="deleting" :confirm="deleteNote" @close="deleting = null" />
  <ToastHost />
</template>
