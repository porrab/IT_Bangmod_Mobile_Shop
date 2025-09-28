<script setup>
import { ref, onMounted } from 'vue'
import { getSellerSaleItems } from '@/api/sellerService'
import { useAuthStore } from '@/stores/authStore'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import GenericList from '../GenericList.vue'
import { useAlertStore } from '@/stores/alertStore'
import ModalDialog from '../ModalDialog.vue'
import { removeSaleItem } from '@/api/saleItemService'

const authStore = useAuthStore()

const errorMessage = ref('')
const router = useRouter()

const isModalVisible = ref(false)
const itemToDelete = ref(null)

const props = defineProps({
  items: {
    type: Array,
    required: true,
  },
})
const emit = defineEmits(['request-edit', 'request-delete'])

// Format number
const formatPrice = (value) => {
  if (value === null || value === undefined || isNaN(Number(value))) return '-'
  return new Intl.NumberFormat('en-US', { style: 'decimal' }).format(value)
}

// Actions
const requestEdit = (item) => {
  emit('request-edit', item)
}

const requestDelete = (item) => {
  emit('request-delete', item)
}

</script>

<template>
  <ModalDialog
    :show="isModalVisible"
    title="Delete Confirmation"
    message="Do you want to delete this sale item?"
    @cancel="isModalVisible = false"
    @confirm="handleDeleteConfirm"
  />
  <div class="mt-10 overflow-x-auto">
    <!-- Loading / Error -->
    <div v-if="isLoading" class="text-center py-10">Loading...</div>
    <div v-else-if="isError" class="text-center py-10 text-red-500">{{ errorMessage }}</div>

    <!-- Table -->
    <table v-else class="table table-zebra w-full">
      <thead>
        <tr>
          <th class="px-4 py-2">Id</th>
          <th class="px-4 py-2">Brand</th>
          <th class="px-4 py-2">Model</th>
          <th class="px-4 py-2 hidden sm:table-cell">Ram (GB)</th>
          <th class="px-4 py-2 hidden md:table-cell">Storage (GB)</th>
          <th class="px-4 py-2 hidden lg:table-cell">Color</th>
          <th class="px-4 py-2 text-right">Price</th>
          <th class="px-4 py-2 text-center">Action</th>
        </tr>
      </thead>
      <tbody>
        <GenericList :items="items">
          <template v-slot:item="{ detail }">
            <tr v-if="detail" class="hover">
              <td>
                <RouterLink
                  :to="{
                    name: 'ItemDetail',
                    params: { id: detail.id },
                  }"
                  class="text-blue-600 hover:underline"
                >
                  {{ detail.id }}
                </RouterLink>
              </td>
              <td>{{ detail.brandName }}</td>
              <td>{{ detail.model }}</td>
              <td class="hidden sm:table-cell text-center">{{ detail.ramGb }}</td>
              <td class="hidden md:table-cell text-center">{{ detail.storageGb }}</td>
              <td class="hidden lg:table-cell">{{ detail.color }}</td>
              <td class="text-right">{{ formatPrice(detail.price) }}</td>
              <td>
                <div class="flex flex-col sm:flex-row justify-center items-center gap-2">
                  <button @click="requestEdit(detail)" class="btn btn-warning btn-sm sm:btn-xs">
                    Edit
                  </button>
                  <button @click="requestDelete(detail)" class="btn btn-error btn-sm sm:btn-xs">
                    Delete
                  </button>
                </div>
              </td>
            </tr>
          </template>
        </GenericList>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.table td,
.table th {
  white-space: nowrap;
}

td {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
}

@media (max-width: 640px) {
  td {
    max-width: 100px;
  }
}
</style>
