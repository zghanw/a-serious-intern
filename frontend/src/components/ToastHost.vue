<script setup>
import { CircleCheck, Info } from '@lucide/vue'
import { toasts } from '../toast.js'
</script>

<template>
  <div aria-live="polite" class="pointer-events-none fixed inset-x-4 bottom-6 z-50 flex flex-col items-center gap-2">
    <TransitionGroup enter-from-class="translate-y-2 opacity-0" leave-to-class="opacity-0"
      enter-active-class="transition duration-200" leave-active-class="transition duration-200">
      <div v-for="t in toasts" :key="t.id"
        class="flex max-w-md items-center gap-2.5 rounded-lg bg-primary py-3 pr-5 pl-4 text-base text-primary-ink shadow-(--shadow-float)">
        <component :is="t.kind === 'info' ? Info : CircleCheck" :size="20" aria-hidden="true" class="shrink-0" />
        <span>{{ t.message }}</span>
      </div>
    </TransitionGroup>
  </div>
</template>
