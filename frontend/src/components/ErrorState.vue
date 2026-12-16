<script setup>
import AppButton from './AppButton.vue'

defineEmits(['retry'])
</script>

<template>
  <div role="alert" class="rounded-lg border border-line bg-panel px-6 py-12 text-center shadow-(--shadow-card)">
    <h2 class="text-lg font-semibold text-danger">Couldn't load your notes</h2>
    <p class="mt-2 text-base text-muted">The server didn't answer. Your notes are safe; try again in a moment.</p>
    <AppButton class="mt-5" @click="$emit('retry')">Retry</AppButton>
  </div>
</template>
