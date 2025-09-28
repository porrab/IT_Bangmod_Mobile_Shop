<template>
  <div class="fixed top-[10%] left-[50%] transform -translate-x-1/2 z-50 w-auto max-w-sm">
    <div v-if="visible" role="alert" :class="[alertClasses, 'itbms-message']">
      <div>{{ icon }}</div>
      <span>{{ message }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, defineProps, ref, onMounted } from 'vue'

const props = defineProps({
  message: String,
  type: {
    type: String,
    default: 'info', // 'success' | 'error' | 'warning' | 'info'
  },
})

const visible = ref(true)

const alertClasses = computed(() => {
  const base = [
    'flex',
    'items-center',
    'gap-2',
    'rounded-md',
    'p-4',
    'text-white',
    'shadow-lg',
    'transition-opacity',
    'duration-300',
  ]

  switch (props.type) {
    case 'success':
      return [...base, 'bg-green-500']
    case 'error':
      return [...base, 'bg-red-500']
    case 'warning':
      return [...base, 'bg-yellow-500', 'text-black']
    case 'info':
    default:
      return [...base, 'bg-blue-500']
  }
})

const icon = computed(() => {
  switch (props.type) {
    case 'success':
      return '✅'
    case 'error':
      return '❌'
    case 'warning':
      return '⚠️'
    case 'info':
    default:
      return 'ℹ️'
  }
})

onMounted(() => {
  setTimeout(() => {
    visible.value = false
  }, 3000)
})
</script>
