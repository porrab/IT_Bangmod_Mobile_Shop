<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

defineProps({
  filter_type: {
    type: String,
    required: true,
  },
  label: {
    type: String,
    default: 'Filter',
  },
  items: {
    type: Array,
    default: () => [],
  },
})

const emit = defineEmits(['item-selected'])

const isOpen = ref(false)
const dropdownRef = ref(null)
const lower = ref(0)
const upper = ref(99999999)

const toggleDropdown = () => {
  isOpen.value = !isOpen.value
}

const selectItem = (item) => {
  emit('item-selected', item)
  isOpen.value = false
}

const selectPriceRange = (range) => {
  emit('item-selected', range)
  isOpen.value = false
}

const selectStorageSize = (size) => {
  emit('item-selected', size)
  isOpen.value = false
}

const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('mousedown', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('mousedown', handleClickOutside)
})
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <!-- Dropdown Button -->
    <button
      class="itbms-brand-filter-button p-2 rounded-xl border-2 border-gray-400 flex items-center justify-center gap-2"
      @click="toggleDropdown"
      aria-haspopup="true"
      :aria-expanded="isOpen"
    >
      {{ label }}
      <svg
        xmlns="http://www.w3.org/2000/svg"
        class="h-4 w-4 transition-transform duration-200 ease-in-out"
        :class="{ 'rotate-180': isOpen }"
        fill="none"
        viewBox="0 0 24 24"
        stroke="currentColor"
      >
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
      </svg>
    </button>

    <!-- Dropdown Menu -->
    <div v-if="isOpen" class="absolute z-10 mt-2">
      <!-- Brands -->
      <ul
        class="p-4 w-52 rounded-md bg-white shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none"
        role="listbox"
      >
        <li v-if="items.length === 0" class="px-4 py-2 text-sm text-gray-500">
          No items to filter
        </li>
        <li
          v-for="item in items"
          :key="item.id"
          class="p-2 text-gray-900 cursor-pointer select-none hover:bg-gray-100 rounded-md"
          @click="selectItem(item)"
          role="option"
        >
          {{ item.name }}
        </li>
        <li
          v-if="filter_type === 'prices'"
          @click="selectItem('selectPrice')"
          role="option"
          class="p-2 text-gray-900 cursor-pointer select-none hover:bg-gray-100 rounded-md"
        >
          Custom Price
        </li>
      </ul>
    </div>
  </div>
</template>
