<script setup>
defineProps({
  show: {
    type: Boolean,
    default: false,
  },
})
</script>

<template>
  <span v-if="show" class="itbms-message text-error text-sm">
    <slot>Invalid input</slot>
  </span>
</template>
