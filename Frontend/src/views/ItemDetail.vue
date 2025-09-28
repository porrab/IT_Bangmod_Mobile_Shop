<script setup>
import { ref, watchEffect } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import noPicture from '@/assets/NoPicture.png'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAlertStore } from '@/stores/alertStore'
import { fetchSaleItemByIdv2, removeSaleItem } from '@/api/saleItemService'
import ModalDialog from '@/components/ModalDialog.vue'
import { useQuery } from '@/libs/useQuery.js'

const saleItemStore = useSaleItemStore()
const alertStore = useAlertStore()
const router = useRouter()
const route = useRoute()
const userStr = localStorage.getItem('user')
const user = ref(userStr ? JSON.parse(userStr) : null)
const userType = ref(user.value?.userType || null)
// Reactive state
const item = ref({})
const images = ref([noPicture, noPicture, noPicture, noPicture])
const mainImage = ref(images.value[0])
const confirmDelete = ref(false)

// API URL
const apiUrl = import.meta.env.VITE_API_URL

// Image selection
const selectImage = (image) => {
  mainImage.value = image
}

// Clear last action after 3 seconds
watchEffect(() => {
  if (saleItemStore.lastAction) {
    setTimeout(() => saleItemStore.clearLastAction(), 3000)
  }
})

// Delete modal toggle
const confirmDeleteSaleItem = () => {
  confirmDelete.value = !confirmDelete.value
}

const deleteSaleItem = async () => {
  try {
    await removeSaleItem(route.params.id)
    alertStore.success('The sale item has been successfully deleted.')
    router.replace({ name: 'SaleItems' })
  } catch (e) {
    console.error('Delete error:', e)
    alertStore.error('An operation failed. Please try again.')
  }
}
// Edit sale item
const editSaleItem = () => {
  router.push({ name: 'EditSaleItem', params: { id: item.value.id } })
}

// Fetch sale item data
const { isLoading, isError, error } = useQuery({
  queryKey: ['saleItem', route.params.id],
  queryFn: async () => {
    const result = await fetchSaleItemByIdv2(route.params.id)

    if (!result || Object.keys(result).length === 0) {
      router.replace({ name: 'NotFound' })
      return null
    }

    item.value = result.saleItemDetailDto

    const fetchedImages = (result.saleItemImages || [])
      .map((img) => (img.fileName ? `${apiUrl}/uploads/${img.fileName}` : noPicture))
      .slice(0, 4)

    images.value = [...fetchedImages]

    while (images.value.length < 4) {
      images.value.push(noPicture)
    }

    mainImage.value = images.value[0]

    return result
  },
})

// Utils
const formatPrice = (value) => new Intl.NumberFormat('en-US').format(value)
const formatDateToLocal = (utcDateString) => {
  if (!utcDateString) return '-'
  const date = new Date(utcDateString)
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}
</script>
<template>
  <ModalDialog
    :show="confirmDelete"
    title="Delete Confirmation"
    message="Do you want to delete this sale item?"
    @cancel="confirmDeleteSaleItem"
    @confirm="deleteSaleItem"
  />
  <div class="rounded-2xl container">
    <div class="mb-5 text-sm text-gray-600">
      <RouterLink :to="{ name: 'SaleItems' }"
        ><span class="itbms-home-button text-blue-600 hover:underline">Home</span></RouterLink
      >
      <span class="mx-1">></span>
      {{ item.brandName }} {{ item.model }} {{ item.storageGb }} GB {{ item.color }}
    </div>

    <!-- Main Contentsss -->
    <div class="w-full pt-6 rounded-xl flex flex-col md:flex-row gap-6">
      <!-- Image Section -->
      <div class="w-1/2 flex gap-4 flex-col">
        <div class="flex">
          <!-- Thumbnails -->
          <div class="w-1/4 flex flex-col gap-2 justify-center items-center">
            <div
              v-for="(img, index) in images"
              :key="index"
              @click="selectImage(img)"
              class="cursor-pointer border rounded overflow-hidden aspect-square md:w-4/5 h-full"
              :class="mainImage === img ? 'border-blue-500 border-4' : 'border-gray-300 border-2'"
            >
              <img :src="img" alt="Thumbnail" class="w-full h-full object-cover" />
            </div>
          </div>

          <!-- Main Image -->
          <div
            class="w-3/4 aspect-[4/3] bg-white rounded-xl border-2 shadow overflow-hidden border-gray-400"
          >
            <img :src="mainImage" alt="Product" class="w-full h-full object-contain" />
          </div>
        </div>
      </div>
      <!-- div4: Product Info -->
      <div class="w-1/2 p-4 rounded bg-white">
        <!-- Brand -->
        <div class="text-blue-600 text-xl font-bold">{{ item.brandName || '-' }}</div>
        <div class="text-gray-900 text-5xl font-bold mb-4 mt-4">
          {{ item.model || '-' }}
        </div>
        <div class="flex items-center gap-2 mb-4">
          <span class="text-red-600 text-4xl font-bold">{{ formatPrice(item.price) }}</span>
          <span class="text-red-600 text-4xl font-bold">Baht</span>
        </div>
        <div class="bg-blue-50 p-3 rounded-lg mb-4 border border-blue-100">
          <p class="text-gray-700">{{ item.description || '-' }}</p>
        </div>
        <div class="grid grid-cols-2 gap-4">
          <div class="bg-gray-50 p-4 rounded-md">
            <div class="flex">
              <span class="text-gray-600 w-24">RAM:</span>
              <span class="font-medium">{{ item.ramGb || '-' }}</span>
              <span class="font-medium">GB</span>
            </div>
          </div>
          <div class="bg-gray-50 p-4 rounded-md">
            <div class="flex">
              <span class="text-gray-600 w-24">Screen:</span>
              <span class="font-medium">{{ item.screenSizeInch || '-' }}</span>
              <span class="font-medium">Inches</span>
            </div>
          </div>
          <div class="bg-gray-50 p-4 rounded-md">
            <div class="flex">
              <span class="text-gray-600 w-24">Storage:</span>
              <span class="font-medium">{{ item.storageGb || '-' }}</span>
              <span class="font-medium">GB</span>
            </div>
          </div>
          <div class="bg-gray-50 p-4 rounded-md">
            <div class="flex items-center">
              <span class="text-gray-600 w-24">Color:</span>
              <div class="flex items-center">
                <span class="font-medium">{{ item.color || '-' }}</span>
              </div>
            </div>
          </div>
          <div class="p-4 rounded-md flex items-center gap-2 col-span-2 text-sm">
            <div class="flex items-center">
              <span class="text-gray-600 w-24">CreatedOn: </span>
              <span class="font-medium">{{ formatDateToLocal(item.createdOn) }}</span>
            </div>
            <div class="text-gray-200">|</div>
            <div class="flex items-center gap-2">
              <span class="text-gray-600 w-24">UpdatedOn:</span>
              <span class="font-medium">{{ formatDateToLocal(item.updatedOn) }}</span>
            </div>
          </div>
        </div>
        <div class="mt-4 flex items-center text-green-600 gap-2">
          <div class="w-3 h-3 rounded-full bg-green-500"></div>
          <span>In Stock: {{ item.quantity || '0' }}</span>
          <span>units</span>
        </div>
        <div class="mt-8 flex gap-8" v-if="userType == 'SELLER'">
          <button
            @click="editSaleItem"
            class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition duration-300 ease-in-out"
          >
            edit
          </button>
          <button
            @click="confirmDeleteSaleItem"
            class="px-4 py-2 bg-red-500 text-white rounded hover:bg-gray-600 transition duration-300 ease-in-out"
          >
            delete
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
