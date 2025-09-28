<script setup>
defineProps({
  items: {
    type: Array,
    required: true,
  },
})
</script>

<template>
  <template v-for="(item, index) in items" :key="item.id || index">
    <slot name="item" :detail="item"></slot>
  </template>
</template>
