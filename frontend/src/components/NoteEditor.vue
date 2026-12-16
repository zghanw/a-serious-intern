<script setup>
import { ref, useTemplateRef, watch } from 'vue'
import { X } from '@lucide/vue'
import AppButton from './AppButton.vue'

// Create and edit in one native <dialog>: full screen on phones, a sheet on the right from 768 px.
// `note`: null = closed, {} = new note, a note = edit it. `save` is awaited; if it throws, the
// message is shown here and everything typed stays put.
const props = defineProps({
  note: { type: Object, default: null },
  save: { type: Function, required: true },
})
const emit = defineEmits(['close'])

const dialog = useTemplateRef('dialog')
const title = ref('')
const content = ref('')
const saving = ref(false)
const error = ref('')

watch(() => props.note, (note) => {
  if (!note) return dialog.value.close()
  title.value = note.title ?? ''
  content.value = note.content ?? ''
  error.value = ''
  dialog.value.showModal()
})

async function submit() {
  if (saving.value) return // a second click or Enter while saving must not create a second note
  saving.value = true
  error.value = ''
  try {
    await props.save({ id: props.note.id, title: title.value.trim(), content: content.value })
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}

const field = 'w-full rounded-md border border-line bg-panel px-3 text-base text-ink shadow-(--shadow-card) placeholder:text-muted md:text-sm'
</script>

<template>
  <dialog ref="dialog" aria-labelledby="editor-heading" @close="emit('close')"
    class="m-0 h-dvh max-h-none w-full max-w-none bg-panel p-0 text-ink backdrop:bg-(--scrim) md:top-3 md:right-3 md:bottom-3 md:left-auto md:h-auto md:w-[440px] md:rounded-lg md:border md:border-line md:shadow-(--shadow-float) md:transition-[translate,opacity] md:duration-200 md:starting:open:translate-x-4 md:starting:open:opacity-0">
    <form class="flex h-full flex-col" @submit.prevent="submit">
      <header class="flex items-center gap-3 border-b border-line px-4 py-3 md:px-5">
        <h2 id="editor-heading" class="flex-1 text-lg font-semibold">{{ note?.id ? 'Edit note' : 'New note' }}</h2>
        <AppButton variant="ghost" icon aria-label="Close" @click="emit('close')">
          <X :size="20" aria-hidden="true" />
        </AppButton>
      </header>

      <div class="flex flex-1 flex-col gap-4 overflow-y-auto p-4 md:p-5">
        <label class="flex flex-col gap-1.5 text-sm font-medium">
          Title
          <input v-model="title" required maxlength="120" autofocus autocomplete="off" placeholder="e.g. Groceries"
            :class="field" class="h-11 md:h-10" />
        </label>
        <label class="flex flex-1 flex-col gap-1.5 text-sm font-medium">
          Content
          <textarea v-model="content" maxlength="20000" placeholder="Write anything…"
            :class="field" class="min-h-48 flex-1 resize-none py-2.5 leading-relaxed" />
        </label>
      </div>

      <footer class="flex flex-wrap items-center justify-end gap-2 border-t border-line px-4 py-3 md:px-5">
        <p v-if="error" role="alert" class="mr-auto text-sm text-danger">{{ error }}</p>
        <AppButton variant="outline" @click="emit('close')">Cancel</AppButton>
        <AppButton type="submit" :disabled="saving || !title.trim()">{{ saving ? 'Saving…' : 'Save' }}</AppButton>
      </footer>
    </form>
  </dialog>
</template>
