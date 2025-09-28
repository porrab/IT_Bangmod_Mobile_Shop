<script setup>
import { computed, onMounted, ref } from 'vue'
import { deleteItemById, getItems } from '@/libs/fetchUtils.js'
import Loading from '@/components/Loading.vue'
import { useRouter } from 'vue-router'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAlertStore } from '@/stores/alertStore'
import { fetchAllSaleItems } from '@/api/saleItemService'
import { fetchAllBrandsV1, removeBrand } from '@/api/brandService'
import ModalDialog from '@/components/ModalDialog.vue'
import GenericList from '@/components/GenericList.vue'

const router = useRouter()
const brands = ref([])
const isLoading = ref(false)
const alertStore = useAlertStore()

const showDeleteModal = ref(false)
const brandToDeleteId = ref(null)
const brandToDeleteName = ref('')

const showWarningDialog = ref(false)
const warningDialogMessage = ref('')

onMounted(async () => {
  isLoading.value = true
  try {
    const fetchedBrands = await fetchAllBrandsV1()
    brands.value = fetchedBrands.sort((a, b) => {
      if (a.id === null || a.id === undefined) return 1
      if (b.id === null || b.id === undefined) return -1
      return a.id - b.id
    })
  } catch (e) {
    alertStore.error('Failed to load brands. Please try again.')
  } finally {
    isLoading.value = false
  }
})

const checkBrands = computed(() => {
  return brands.value.length > 0
})

function handleAddBrand() {
  router.push({ name: 'AddBrand' })
}

function handleEditBrand(brandId) {
  if (brandId !== undefined && brandId !== null) {
    router.push({ name: 'EditBrand', params: { id: brandId } })
  } else {
    alertStore.error('Invalid brand ID for editing.')
  }
}

async function requestDeleteBrand(brand) {
  if (!brand || brand.id === undefined || brand.name === undefined) {
    alertStore.error('Invalid brand data provided.')
    return
  }

  isLoading.value = true
  const brandNameToCompare = brand.name

  try {
    const allSaleItems = await fetchAllSaleItems()
    const haveItem =
      allSaleItems &&
      allSaleItems.some(
        (item) =>
          item.brandName &&
          brandNameToCompare &&
          item.brandName.toLowerCase() === brandNameToCompare.toLowerCase(),
      )

    if (haveItem) {
      warningDialogMessage.value = `Delete ${brandNameToCompare} is not allowed. There are sale items with ${brandNameToCompare} brand.`
      showWarningDialog.value = true
    } else {
      brandToDeleteId.value = brand.id
      brandToDeleteName.value = brand.name
      showDeleteModal.value = true
    }
  } catch (e) {
    console.error(`Error checking sale items for brand "${brandNameToCompare}":`, e)
    alertStore.error(
      'An error occurred while checking for associated sale items. Please try again.',
    )
  } finally {
    isLoading.value = false
  }
}

function cancelDeleteBrand() {
  showDeleteModal.value = false
  brandToDeleteId.value = null
  brandToDeleteName.value = ''
}

function closeWarningDialog() {
  showWarningDialog.value = false
  warningDialogMessage.value = ''
}

async function executeConfirmedBrandDelete() {
  if (brandToDeleteId.value === null) {
    alertStore.error('No brand selected for deletion.')
    cancelDeleteBrand()
    return
  }

  isLoading.value = true
  const currentBrandIdToDelete = brandToDeleteId.value
  const currentBrandName = brandToDeleteName.value

  try {
    await removeBrand(currentBrandIdToDelete)
    brands.value = brands.value.filter((brand) => brand.id !== currentBrandIdToDelete)
    alertStore.success(`The brand has been deleted.`, 3000)
  } catch (e) {
    console.error(`Error deleting brand "${currentBrandName}":`, e)
    if (e.response && e.response.status === 404) {
      alertStore.error(`An error has occurred, the brand does not exist.`, 5000)
    } else if (e.response && e.response.status === 409) {
      alertStore.error(
        `Cannot delete "${currentBrandName}". It might still be in use. Please refresh and try again.`,
        5000,
      )
    } else {
      alertStore.error(
        `An error occurred while deleting brand "${currentBrandName}". Please try again.`,
        5000,
      )
    }
  } finally {
    isLoading.value = false
    cancelDeleteBrand()
  }
}
</script>

<template>
  <div class="container mx-auto p-4 md:p-8">
    <ModalDialog
      class="itbms-message"
      :show="showDeleteModal"
      title="Delete Confirmation"
      @confirm="executeConfirmedBrandDelete"
      @cancel="cancelDeleteBrand"
    >
      <p class="text-center text-gray-700 dark:text-gray-300">
        Do you want to delete <br />
        <strong class="text-lg text-error">{{ brandToDeleteName }}</strong> brand?
      </p>
    </ModalDialog>

    <ModalDialog
      :show="showWarningDialog"
      title="Warning"
      :message="warningDialogMessage"
      :showConfirmButton="false"
      @cancel="closeWarningDialog"
    />
    <div class="mb-5 text-sm breadcrumbs">
      <ul>
        <li class="text-blue-600 hover:underline cursor-pointer" @click="$router.back()">
          Sale Item List
        </li>
        <li>Manage Brand</li>
      </ul>
    </div>

    <button class="itbms-add-button btn btn-success btn-md extend mb-5" @click="handleAddBrand">
      Add Brand
    </button>

    <Loading v-if="isLoading"></Loading>

    <div v-else>
      <div v-if="checkBrands" class="overflow-x-auto">
        <table class="table table-zebra w-full mt-5">
          <thead>
            <tr>
              <th>Id</th>
              <th>Name</th>
              <!-- <th>Website URL</th>
              <th>Country Of Origin</th>
              <th>Status</th> -->
              <th class="text-center">Actions</th>
            </tr>
          </thead>
          <tbody>
            <GenericList :items="brands">
              <template v-slot:item="{ detail }">
                <tr class="itbms-row">
                  <td class="itbms-id">{{ detail.id }}</td>
                  <td class="itbms-name">{{ detail.name }}</td>
                  <td class="flex gap-5 justify-center">
                    <button
                      @click="handleEditBrand(detail.id)"
                      class="itbms-edit-button btn btn-x btn-warning"
                    >
                      Edit
                    </button>
                    <button
                      @click="requestDeleteBrand(detail)"
                      class="itbms-delete-button btn btn-x btn-error"
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              </template>
            </GenericList>
          </tbody>
        </table>
      </div>
      <div v-else class="text-center py-20">
        <p class="text-2xl text-gray-500">No Brands Found</p>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
