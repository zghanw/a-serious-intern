import { ref } from 'vue'
import * as api from './api.js'

// The page's notes: the list, whether it has loaded, and the three ways to change it.
// The list changes only after the server says yes (no optimistic updates), so it never shows
// something that wasn't saved.
export function useNotes() {
  const notes = ref([]) // newest edit first, like the API
  const status = ref('loading') // 'loading' | 'ready' | 'error'

  async function load() {
    status.value = 'loading'
    try {
      notes.value = await api.listNotes()
      status.value = 'ready'
    } catch {
      status.value = 'error'
    }
  }

  /** Creates the note when it has no id, otherwise updates it. The saved note moves to the top. */
  async function save({ id, title, content }) {
    try {
      const saved = id ? await api.updateNote(id, { title, content }) : await api.createNote({ title, content })
      notes.value = [saved, ...notes.value.filter((note) => note.id !== saved.id)]
      return saved
    } catch (error) {
      throw dropIfGone(id, error)
    }
  }

  async function remove(note) {
    try {
      await api.deleteNote(note.id)
      notes.value = notes.value.filter((n) => n.id !== note.id)
    } catch (error) {
      throw dropIfGone(note.id, error)
    }
  }

  // A 404 means it was deleted elsewhere (another tab, another person): drop it here too.
  function dropIfGone(id, error) {
    if (error.status !== 404) return error
    notes.value = notes.value.filter((note) => note.id !== id)
    return Object.assign(new Error('This note no longer exists'), { status: 404 })
  }

  return { notes, status, load, save, remove }
}
