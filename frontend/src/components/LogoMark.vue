<script setup>
// Folio's mark: a page with a folded corner and two lines of text, drawn in currentColor.
// Decorative by default; pass `label` when it is the only thing naming the app.
defineProps({
  size: { type: Number, default: 20 },
  label: { type: String, default: null },
})
</script>

<template>
  <svg viewBox="0 0 20 20" :width="size" :height="size" class="shrink-0"
    :role="label ? 'img' : undefined" :aria-label="label" :aria-hidden="label ? undefined : 'true'">
    <!-- the page, with the fold and the two text lines cut out (evenodd) -->
    <path fill="currentColor" fill-rule="evenodd"
      d="M4 1.5h8.5l4 4v13H4z M12.5 1.5v4h4z M7 9.5h6.5V11H7z M7 13h4.5v1.5H7z" />
    <!-- the fold, a little lighter -->
    <path fill="currentColor" opacity="0.55" d="M12.5 1.5v4h4z" />
  </svg>
</template>
