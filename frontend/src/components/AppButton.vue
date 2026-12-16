<script setup>
// One button for the whole app, so every button shares the same sizes and states.
// 44 px tall on phones (touch target), 36 px from 768 px.
const props = defineProps({
  variant: { type: String, default: 'primary' }, // primary | outline | ghost | danger
  icon: { type: Boolean, default: false }, // square, icon-only (give it an aria-label)
  type: { type: String, default: 'button' },
})

const variants = {
  primary: 'border-transparent bg-primary text-primary-ink hover:bg-primary/85',
  outline: 'border-line bg-panel shadow-(--shadow-card) hover:bg-bg',
  ghost: 'border-transparent text-muted hover:bg-bg hover:text-ink',
  danger: 'border-line bg-panel text-danger shadow-(--shadow-card) hover:bg-bg',
}
</script>

<template>
  <button :type="props.type"
    class="inline-flex shrink-0 cursor-pointer items-center justify-center gap-2 rounded-md border text-base font-medium whitespace-nowrap transition-[color,background-color,transform] duration-150 ease-out select-none active:scale-[0.97] disabled:pointer-events-none disabled:opacity-50 md:text-sm"
    :class="[variants[props.variant], props.icon ? 'size-11 md:size-9' : 'h-11 px-4 md:h-9 md:px-3']">
    <slot />
  </button>
</template>
