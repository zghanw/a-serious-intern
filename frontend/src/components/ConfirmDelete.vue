<script setup>
import { ref, useTemplateRef, watch } from 'vue'
import AppButton from './AppButton.vue'

// "Delete this note?" in a native <dialog>. `note`: null = closed. `confirm` is awaited; if it throws,
// the message is shown and the dialog stays open.
const props = defineProps({
  note: { type: Object, default: null },
  confirm: { type: Function, required: true },
})
const emit = defineEmits(['close'])

const dialog = useTemplateRef('dialog')
const deleting = ref(false)
const error = ref('')

watch(() => props.note, (note) => {
  if (!note) return dialog.value.close()
  error.value = ''
  dialog.value.showModal()
})

async function confirmDelete() {
  if (deleting.value) return
  deleting.value = true
  try {
    await props.confirm(props.note)
  } catch (e) {
    error.value = e.message
  } finally {
    deleting.value = false
  }
}
</script>

<template>
  <dialog ref="dialog" aria-labelledby="delete-heading" aria-describedby="delete-body" @close="emit('close')"
    class="m-auto w-[calc(100%-2rem)] max-w-sm rounded-lg border border-line bg-panel p-5 text-ink shadow-(--shadow-float) backdrop:bg-(--scrim)">
    <h2 id="delete-heading" class="text-lg font-semibold break-words">Delete "{{ note?.title }}"?</h2>
    <p id="delete-body" class="mt-2 text-base text-muted">This can't be undone.</p>
    <p v-if="error" role="alert" class="mt-3 text-sm text-danger">{{ error }}</p>
    <div class="mt-5 flex justify-end gap-2">
      <AppButton variant="outline" autofocus @click="emit('close')">Cancel</AppButton>
      <AppButton variant="danger" :disabled="deleting" @click="confirmDelete">{{ deleting ? 'Deleting…' : 'Delete' }}</AppButton>
    </div>
  </dialog>
</template>
