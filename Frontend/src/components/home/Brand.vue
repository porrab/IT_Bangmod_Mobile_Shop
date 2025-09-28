<script setup>
import { fetchAllBrandsV1 } from '@/api/brandService'
import GenericList from '../GenericList.vue'
import { onMounted, ref } from 'vue'
const url = import.meta.env.VITE_API_URL
const brands = ref([])
onMounted(async () => {
  try {
    brands.value = await fetchAllBrandsV1()
  } catch (e) {
    console.log(e)
  }
})
</script>

<template>
  <div class="my-6 container relative">
    <div class="overflow-x-auto">
      <div class="flex gap-20 px-4 py-2">
        <GenericList :items="brands">
          <template v-slot:item="{ detail }">
            <div
              class="flex flex-col items-center justify-center shrink-0 w-40 cursor-pointer text-center"
            >
              <img
                src="/src/assets/apple.jpg"
                :alt="detail.name"
                class="w-full h-40 object-contain rounded-md shadow-xl bg-white mb-2"
              />
              <p class="text-sm font-medium">{{ detail.name }}</p>
            </div>
          </template>
        </GenericList>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
