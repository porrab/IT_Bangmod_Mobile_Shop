<script setup>
const props = defineProps({
  currentPage: { type: Number, required: true },
  totalPages: { type: Number, required: true },
})

const emit = defineEmits(['page-changed'])

function goToPage(pageNumber) {
  if (pageNumber >= 0 && pageNumber < props.totalPages) {
    emit('page-changed', pageNumber)
  }
}
</script>

<template>
  <div class="mt-10 flex justify-center items-center gap-1" v-show="totalPages > 1">
    <button @click="goToPage(0)" :disabled="currentPage === 0" class="btn btn-sm itbms-page-first">
      First
    </button>
    <button
      @click="goToPage(currentPage - 1)"
      :disabled="currentPage === 0"
      class="btn btn-sm itbms-page-prev"
    >
      Prev
    </button>
    <span class="px-2 text-sm"> Page {{ currentPage + 1 }} of {{ totalPages }} </span>
    <button
      @click="goToPage(currentPage + 1)"
      :disabled="currentPage >= totalPages - 1"
      class="btn btn-sm itbms-page-next"
    >
      Next
    </button>
    <button
      @click="goToPage(totalPages - 1)"
      :disabled="currentPage >= totalPages - 1"
      class="btn btn-sm itbms-page-last"
    >
      Last
    </button>
  </div>
  <div class="mt-2 flex justify-center gap-1" v-show="totalPages > 1">
    <button
      v-for="pNumber in totalPages"
      :key="pNumber"
      class="btn btn-sm"
      :class="['itbms-page-' + (pNumber - 1), { 'btn-primary': currentPage === pNumber - 1 }]"
      @click="goToPage(pNumber - 1)"
    >
      {{ pNumber }}
    </button>
  </div>
</template>
