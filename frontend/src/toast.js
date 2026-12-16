import { ref } from 'vue'

// ponytail: one module-level list so any code can call toast(); <ToastHost> renders it.
export const toasts = ref([])
let nextId = 0

/** kind: 'success' (check icon) or 'info' (for things like "This note no longer exists"). */
export function toast(message, kind = 'success') {
  const id = ++nextId
  toasts.value.push({ id, message, kind })
  setTimeout(() => (toasts.value = toasts.value.filter((t) => t.id !== id)), 4000)
}
