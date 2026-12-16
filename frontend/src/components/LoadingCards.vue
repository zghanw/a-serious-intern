<template>
  <!-- card-shaped placeholders, so the page doesn't jump when the notes arrive -->
  <div role="status" aria-label="Loading notes" class="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
    <div v-for="n in 6" :key="n" class="flex animate-pulse flex-col gap-3 rounded-lg border border-line bg-panel p-5 shadow-(--shadow-card)">
      <div class="h-4 w-2/5 rounded-sm bg-bg" />
      <div class="h-3 w-full rounded-sm bg-bg" />
      <div class="h-3 w-4/5 rounded-sm bg-bg" />
      <div class="mt-3 h-3 w-1/4 rounded-sm bg-bg" />
    </div>
  </div>
</template>
