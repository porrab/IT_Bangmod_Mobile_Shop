<script setup>
import { computed, watch, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAlertStore } from '@/stores/alertStore'
import { useQuery } from '@/libs/useQuery'
import { fetchPaginatedSaleItems, removeSaleItem } from '@/api/saleItemService'
import { fetchAllBrandsV2 } from '@/api/brandService'

import PaginationControl from '@/components/PaginationControl.vue'
import DropdownFilter from '@/components/DropdownFilter.vue'
import ModalDialog from '@/components/ModalDialog.vue'
import Loading from '@/components/Loading.vue'
import { useAuthStore } from '@/stores/authStore'
import { getSellerSaleItems } from '@/api/sellerService'

const router = useRouter()
const route = useRoute()
const saleItemStore = useSaleItemStore()
const alertStore = useAlertStore()
const authStore = useAuthStore()

const sortOption = ref('default')
const showDeleteModal = ref(false)
const itemToDelete = ref(null)

const userStr = localStorage.getItem('user')
const user = ref(userStr ? JSON.parse(userStr) : null)
const userType = ref(authStore.user?.userType || null)
const isListView = computed(() => route.name === 'ListItem')

console.log(userType.value)
const {
  data: itemsData,
  isLoading: isItemsLoading,
  isError: isItemsError,
  error: itemsError,
  refetch: refetchItems,
} = useQuery({
  queryKey: [
    'saleItems',
    route.name,
    saleItemStore.page,
    saleItemStore.size,
    saleItemStore.filterBrands,
    saleItemStore.filterStorages,
    saleItemStore.filterPriceLower,
    saleItemStore.filterPriceUpper,
    saleItemStore.searchKeyWord,
    saleItemStore.sortField,
    saleItemStore.sortDirection,
  ],
  queryFn: () => {
    const isSellerListView = route.name === 'ListItem' && userType.value === 'SELLER'

    if (isSellerListView) {
      return getSellerSaleItems(
        authStore.user.id,
        saleItemStore.page,
        saleItemStore.size,
        saleItemStore.sortField || 'createdOn',
        saleItemStore.sortDirection || 'asc',
      )
    } else {
      return fetchPaginatedSaleItems({
        page: saleItemStore.page,
        size: saleItemStore.size,
        filterBrands: saleItemStore.filterBrands,
        filterStorages: saleItemStore.filterStorages,
        filterPriceLower: saleItemStore.filterPriceLower,
        filterPriceUpper: saleItemStore.filterPriceUpper,
        searchKeyWord: saleItemStore.searchKeyWord,
        sortField: saleItemStore.sortField || 'createdOn',
        sortDirection: saleItemStore.sortDirection || 'asc',
      })
    }
  },
  enabled: true,
})

const {
  data: brandsData,
  isError: isBrandsError,
  error: brandsError,
  refetch: refetchBrands,
} = useQuery({
  queryFn: () => fetchAllBrandsV2(),
  enabled: true,
})

watch(
  () => route.name,
  (newName) => {
    if (newName === 'SaleItems' || newName === 'GalleryItem' || newName === 'ListItem') {
      console.log('Navigated to SaleItems page, refetching data...')
      refetchItems()
    }
  },
  { immediate: true },
)

// const items = computed(() => itemsData.value?.content.saleItemDetailDto)
// const images = computed(() => itemsData.value?.content.saleItemImages)
const hasNestedStructure = computed(
  () => itemsData.value?.content?.[0]?.saleItemDetailDto !== undefined,
)

const items = computed(() => {
  if (!itemsData.value?.content) return []
  if (hasNestedStructure.value) {
    // Structure 1: From general endpoint (List<SaleItemWithImageInfo>)
    return itemsData.value.content.map((entry) => entry.saleItemDetailDto)
  } else {
    // Structure 2: From seller endpoint (List<SaleItemViewDto>)
    return itemsData.value.content
  }
})

const images = computed(() => {
  if (!itemsData.value?.content) return {}
  if (hasNestedStructure.value) {
    // Structure 1: Extract images from SaleItemWithImageInfo
    return itemsData.value.content.reduce((acc, entry) => {
      const firstImage = entry.saleItemImages?.[0] || null
      if (entry.saleItemDetailDto?.id) {
        acc[entry.saleItemDetailDto.id] = firstImage
      }
      return acc
    }, {})
  } else {
    // Structure 2: Extract image from SaleItemViewDto and create a consistent object
    return itemsData.value.content.reduce((acc, item) => {
      if (item.id) {
        acc[item.id] = item.imageUrl ? { url: item.imageUrl, isPrimary: true } : null
      }
      return acc
    }, {})
  }
})

const totalPages = computed(() => itemsData.value?.totalPages || 0)
const totalItems = computed(() => itemsData.value?.totalElements || 0)
const brands = computed(() => brandsData.value || [])
const checkItems = computed(() => Array.isArray(items.value) && items.value.length > 0)

const availableBrandsToFilter = computed(() =>
  brands.value.filter((b) => !saleItemStore.filterBrands.includes(b.name)),
)
const availablePriceRanges = [
  { min: 0, max: 5000, name: '0 - 5,000' },
  { min: 5001, max: 10000, name: '5,001 - 10,000' },
  { min: 10001, max: 20000, name: '10,001 - 20,000' },
  { min: 20001, max: 30000, name: '20,001 - 30,000' },
  { min: 30001, max: 40000, name: '30,001 - 40,000' },
  { min: 40001, max: 50000, name: '40,001 - 50,000' },
  { min: 50001, max: 99999998, name: '50,001 ++' },
]
const selectedPriceName = computed(() => {
  const price = availablePriceRanges.find(
    (p) => p.min === saleItemStore.filterPriceLower && p.max === saleItemStore.filterPriceUpper,
  )
  return price ? price.name : ''
})

const availableStorageSizes = [
  { size: -1, name: 'Not Specified' },
  { size: 32, name: '32 GB' },
  { size: 64, name: '64 GB' },
  { size: 128, name: '128 GB' },
  { size: 256, name: '256 GB' },
  { size: 512, name: '512 GB' },
  { size: 1024, name: '1 TB+' },
]

watch(isItemsError, (val) => {
  if (val && itemsError.value) {
    alertStore.error(`Failed to fetch items. Error: ${itemsError.value.message}`, 5000)
  }
})

watch(isBrandsError, (val) => {
  if (val && brandsError.value) {
    alertStore.error(`Failed to fetch brands. Error: ${brandsError.value.message}`, 5000)
  }
})

function initializeUIFromStore() {
  if (saleItemStore.sortField === 'brand.name') {
    sortOption.value =
      saleItemStore.sortDirection === 'asc'
        ? 'asc'
        : saleItemStore.sortDirection === 'desc'
          ? 'desc'
          : 'default'
  } else {
    sortOption.value = 'default'
  }
}

initializeUIFromStore()

if (!saleItemStore.sortField || saleItemStore.sortField === 'createdOn') {
  saleItemStore.setSortOptions('createdOn', 'asc')
}

function setSort(option) {
  sortOption.value = option
  handleSortChange()
}

function handleSortChange() {
  let newSortField = 'createdOn'
  let newSortDirection = 'asc'

  switch (sortOption.value) {
    case 'asc':
      newSortField = 'brand.name'
      newSortDirection = 'asc'
      break
    case 'desc':
      newSortField = 'brand.name'
      newSortDirection = 'desc'
      break
  }

  saleItemStore.setSortOptions(newSortField, newSortDirection)
  refetchItems()
}

async function executeConfirmedDelete() {
  if (!itemToDelete.value || itemToDelete.value.id === undefined) return cancelDelete()
  const { id: idToDelete, model: nameOfItem } = itemToDelete.value
  try {
    await removeSaleItem(idToDelete)
    alertStore.success(`The sale item "${nameOfItem}" has been deleted.`, 3000)
    refetchItems()
  } catch (e) {
    alertStore.error(`Failed to delete item "${nameOfItem}". Error: ${e.message}`, 5000)
  } finally {
    cancelDelete()
  }
}

function cancelDelete() {
  showDeleteModal.value = false
  itemToDelete.value = null
}
watch(
  () => saleItemStore.listOrGallery,
  (newViewValue) => {
    const targetRouteName = newViewValue === 'list' ? 'ListItem' : 'GalleryItem'
    if (router.currentRoute.value.name !== targetRouteName) {
      router.push({ name: targetRouteName })
    }
  },
  { immediate: true },
)

function handlePageChange(pageNumber) {
  saleItemStore.setPage(pageNumber)
  refetchItems()
}

function handleSizeChange(event) {
  saleItemStore.setSize(parseInt(event.target.value))
  refetchItems()
}

const handleAddSaleItem = () => router.push({ name: 'AddSaleItem' })
const handleManageBrand = () => router.push({ name: 'Brands' })

function handleBrandSelected(brand) {
  saleItemStore.addFilterBrand(brand.name)
  refetchItems()
}
function handlePriceSelected(lowerPrice, upperPrice) {
  saleItemStore.setFilterPrice(lowerPrice, upperPrice)
  ownPrice.value = false
  refetchItems()
}
function handleStoragesSelected(storage) {
  saleItemStore.addFilterStorage(storage.size)
  refetchItems()

  console.log(saleItemStore.filterStorages)
}

function removeFilterBrand(brand) {
  saleItemStore.removeFilterBrand(brand)
  refetchItems()
}

function clearFilterPrice() {
  saleItemStore.clearFilterPrice()
  ownPrice.value = false
  ownPriceLower.value = null
  ownPriceUpper.value = null
  refetchItems()
}

function removeFilterStorage(storageSize) {
  saleItemStore.removeFilterStorage(storageSize)
  refetchItems()
}

function clearAllFilters() {
  saleItemStore.resetAllFilters()
  refetchItems()
}
function handleEditItemFromChild(item) {
  if (item && item.id !== undefined) {
    router.push({ name: 'EditSaleItem', params: { id: item.id } })
  } else {
    alertStore.error('Cannot edit item: Invalid item data.')
  }
}

function requestDeleteItemFromChild(item) {
  if (item && item.id !== undefined) {
    itemToDelete.value = item
    showDeleteModal.value = true
  } else {
    alertStore.error('Invalid item data for deletion.')
  }
}
const ownPrice = ref(false)
const ownPriceLower = ref(null)
const ownPriceUpper = ref(null)

const handleSelectOwnPrice = () => {
  ownPrice.value = true
  ownPriceLower.value = null
  ownPriceUpper.value = null
}
watch([ownPriceLower, ownPriceUpper], ([newLower, newUpper]) => {
  applyOwnPriceFilter(newLower, newUpper)
})

watch(
  () => saleItemStore.searchKeyWord,
  () => {
    refetchItems()
  },
)

function applyOwnPriceFilter(lower, upper) {
  if (lower != null && upper != null) {
    if (Number(lower) < Number(upper)) {
      saleItemStore.setFilterPrice(Number(lower), Number(upper))
      refetchItems()
    } else {
      alertStore.warning('Lower price must be less than upper price.')
    }
  } else if (lower != null || upper != null) {
    alertStore.warning('Please enter both lower and upper prices.')
  }
}
</script>

<template>
  <div class="container mx-auto p-4 md:p-8">
    <ModalDialog
      class="itbms-message"
      :show="showDeleteModal"
      title="Delete Confirmation"
      @confirm="executeConfirmedDelete"
      @cancel="cancelDelete"
    >
      <p class="itbms-message p-4 text-center">
        Do you want to delete sale item "{{ itemToDelete.model }}"?
      </p>
    </ModalDialog>

    <div class="flex flex-col sm:flex-row justify-between items-center mb-6 gap-4">
      <!-- Filters -->
      <div class="flex p-4 rounded-2xl border-2 border-gray-400 items-center gap-4 flex-wrap">
        <!-- Brand Filters -->
        <div class="itbms-brand-filter flex items-center gap-2">
          <div class="flex gap-2 flex-wrap" v-if="availableBrandsToFilter.length > 0">
            <span
              v-for="b in saleItemStore.filterBrands"
              :key="b"
              class="badge badge-lg badge-primary gap-1"
            >
              <span>{{ b }}</span>
              <button
                @click="removeFilterBrand(b)"
                class="btn btn-xs btn-circle btn-ghost"
                :aria-label="`Remove filter ${b}`"
              >
                ✕
              </button>
            </span>
          </div>
          <!-- Brand Dropdown -->
          <DropdownFilter
            label="Brands"
            filter_type="brands"
            :items="availableBrandsToFilter"
            @item-selected="handleBrandSelected"
          />
        </div>

        <!-- Divider -->
        <div class="h-6 w-0.5 bg-gray-400"></div>

        <!-- Price Filter -->
        <div class="itbms-price-filter flex items-center gap-2">
          <div v-if="selectedPriceName || ownPrice" class="badge badge-lg badge-primary gap-1">
            <template v-if="ownPrice">
              <input
                type="number"
                class="text-center w-20"
                v-model.number="ownPriceLower"
                placeholder="Min"
              />
              &nbsp;-&nbsp;
              <input
                type="number"
                class="text-center w-20"
                v-model.number="ownPriceUpper"
                placeholder="Max"
              />
            </template>
            <template v-else>
              <span>{{ selectedPriceName }}</span>
            </template>
            <button @click="clearFilterPrice" class="btn btn-xs btn-circle btn-ghost">✕</button>
          </div>

          <DropdownFilter
            label="Prices"
            filter_type="prices"
            :items="availablePriceRanges"
            @item-selected="
              (price) => {
                if (price === 'selectPrice') {
                  handleSelectOwnPrice()
                } else {
                  handlePriceSelected(price.min, price.max)
                }
              }
            "
          />
        </div>

        <!-- Divider -->
        <div class="h-6 w-0.5 bg-gray-400"></div>

        <!-- Storage Size Filter -->
        <div class="itbms-storage-size-filter flex items-center gap-2">
          <div v-if="saleItemStore.filterStorages.length" class="flex gap-2 flex-wrap">
            <span
              v-for="s in saleItemStore.filterStorages"
              :key="s"
              class="badge badge-lg badge-primary gap-1"
            >
              <span v-if="s >= 1024">1 TB++</span>
              <span v-else-if="s > 0">{{ s }} GB</span>
              <span v-else>Not Specified</span>
              <button @click="removeFilterStorage(s)" class="btn btn-xs btn-circle btn-ghost">
                ✕
              </button>
            </span>
          </div>
          <DropdownFilter
            label="Storages"
            filter_type="storages"
            :items="availableStorageSizes"
            @item-selected="(s) => handleStoragesSelected(s)"
          />
        </div>
        <div class="flex items-center">
          <button
            class="p-5 btn btn-sm btn-outline itbms-brand-filter-clear"
            @click="clearAllFilters"
          >
            Clear
          </button>
        </div>
      </div>
      <div class="flex flex-col sm:flex-row gap-2 sm:gap-4 items-center mt-4 sm:mt-0">
        <!-- View Toggle -->
        <label class="relative inline-flex items-center cursor-pointer" v-if="userType == 'SELLER'">
          <input
            type="checkbox"
            class="sr-only peer"
            :checked="saleItemStore.listOrGallery === 'list'"
            @change="saleItemStore.setListOrGalleryView($event.target.checked ? 'list' : 'gallery')"
          />
          <div
            class="flex justify-around items-center group peer ring-0 bg-gray-300 rounded-full outline-none duration-300 after:duration-300 w-20 h-10 shadow-md peer-checked:bg-primary after:content-[''] after:rounded-full after:absolute after:bg-base-100 after:outline-none after:h-8 after:w-8 after:top-1 after:left-1 after:flex after:justify-center after:items-center peer-checked:after:translate-x-10 peer-hover:after:scale-95"
          >
            <svg
              id="Todo_List_24"
              width="24"
              height="24"
              viewBox="0 0 24 24"
              xmlns="http://www.w3.org/2000/svg"
              xmlns:xlink="http://www.w3.org/1999/xlink"
            >
              <rect width="24" height="24" stroke="none" fill="#ffffff" opacity="0" />

              <g transform="matrix(0.47 0 0 0.47 12 12)">
                <path
                  style="
                    stroke: none;
                    stroke-width: 1;
                    stroke-dasharray: none;
                    stroke-linecap: butt;
                    stroke-dashoffset: 0;
                    stroke-linejoin: miter;
                    stroke-miterlimit: 4;
                    fill: rgb(255, 255, 255);
                    fill-rule: nonzero;
                    opacity: 1;
                  "
                  transform=" translate(-24.67, -24.56)"
                  d="M 13.21875 5.375 L 7.375 12.84375 L 4.65625 10.4375 L 3.34375 11.9375 L 6.84375 15.0625 L 7.625 15.75 L 8.28125 14.90625 L 14.78125 6.625 Z M 19 10 L 19 12 L 46 12 L 46 10 Z M 13.21875 19.375 L 7.375 26.84375 L 4.65625 24.4375 L 3.34375 25.9375 L 6.84375 29.0625 L 7.625 29.75 L 8.28125 28.90625 L 14.78125 20.625 Z M 19 24 L 19 26 L 46 26 L 46 24 Z M 13.21875 33.375 L 7.375 40.84375 L 4.65625 38.4375 L 3.34375 39.9375 L 6.84375 43.0625 L 7.625 43.75 L 8.28125 42.90625 L 14.78125 34.625 Z M 19 38 L 19 40 L 46 40 L 46 38 Z"
                  stroke-linecap="round"
                />
              </g>
            </svg>

            <svg id="Grid_View_24" width="18" height="18" viewBox="0 0 24 24">
              <g transform="matrix(1.82 0 0 1.82 12 12)">
                <path
                  style="stroke: none; fill: rgb(0, 0, 0); opacity: 1"
                  transform="translate(-7.5,-7.5)"
                  d="M2.5 2C2.223 2 2 2.223 2 2.5v2C2 4.777 2.223 5 2.5 5h2C4.777 5 5 4.777 5 4.5v-2C5 2.223 4.777 2 4.5 2zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zM3 3h1v1H3zm4 0h1v1H7zm4 0h1v1h-1zM2.5 6C2.223 6 2 6.223 2 6.5v2C2 8.777 2.223 9 2.5 9h2C4.777 9 5 8.777 5 8.5v-2C5 6.223 4.777 6 4.5 6zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zM3 7h1v1H3zm4 0h1v1H7zm4 0h1v1h-1zM2.5 10c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zm4 0c-.277 0-.5.223-.5.5v2c0 .277.223.5.5.5h2c.277 0 .5-.223.5-.5v-2c0-.277-.223-.5-.5-.5zM3 11h1v1H3zm4 0h1v1H7zm4 0h1v1h-1z"
                  stroke-linecap="round"
                />
              </g>
            </svg>
          </div>
        </label>

        <!-- Pagination -->
        <div class="flex gap-2 items-center">
          <label for="pageSize" class="text-sm">show</label>
          <select
            :value="saleItemStore.size"
            @change="handleSizeChange"
            id="pageSize"
            class="itbms-page-size select select-bordered"
          >
            <option :value="5">5</option>
            <option :value="10">10</option>
            <option :value="20">20</option>
          </select>
        </div>
        <!-- Sort buttons -->
        <div class="flex gap-1 bg-gray-100 rounded-lg p-1">
          <button
            class="itbms-brand-none btn btn-sm px-3 py-1 rounded-md transition-colors"
            :class="
              sortOption === 'default' ? 'bg-white shadow-sm' : 'bg-transparent hover:bg-gray-50'
            "
            @click="setSort('default')"
            aria-label="Default sort"
          >
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path d="M3 7H21L19 9H5L3 7Z" fill="currentColor" />
              <path d="M3 12H21V14H3V12Z" fill="currentColor" />
              <path d="M3 17H21L19 19H5L3 17Z" fill="currentColor" />
            </svg>
          </button>
          <button
            class="itbms-brand-asc btn btn-sm px-3 py-1 rounded-md transition-colors"
            :class="sortOption === 'asc' ? 'bg-white shadow-sm' : 'bg-transparent hover:bg-gray-50'"
            @click="setSort('asc')"
            aria-label="Sort ascending by brand"
          >
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path d="M3 4H7V6H3V4Z" fill="currentColor" />
              <path d="M3 8H11V10H3V8Z" fill="currentColor" />
              <path d="M3 12H15V14H3V12Z" fill="currentColor" />
              <path d="M3 16H19V18H3V16Z" fill="currentColor" />
              <path d="M3 20H21V22H3V20Z" fill="currentColor" />
            </svg>
          </button>
          <button
            class="itbms-brand-desc btn btn-sm px-3 py-1 rounded-md transition-colors"
            :class="
              sortOption === 'desc' ? 'bg-white shadow-sm' : 'bg-transparent hover:bg-gray-50'
            "
            @click="setSort('desc')"
            aria-label="Sort descending by brand"
          >
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path d="M3 4H21V6H3V4Z" fill="currentColor" />
              <path d="M3 8H19V10H3V8Z" fill="currentColor" />
              <path d="M3 12H15V14H3V12Z" fill="currentColor" />
              <path d="M3 16H11V18H3V16Z" fill="currentColor" />
              <path d="M3 20H7V22H3V20Z" fill="currentColor" />
            </svg>
          </button>
        </div>
      </div>
    </div>
    <div
      class="flex gap-2 sm:gap-4 flex-wrap justify-center sm:justify-start"
      v-if="route.path === '/sale-items/list'"
    >
      <button class="itbms-sale-item-add btn btn-success btn-md extend" @click="handleAddSaleItem">
        Add Sale Item
      </button>
      <button class="itbms-manage-brand btn btn-accent btn-md extend" @click="handleManageBrand">
        Manage Brand
      </button>
    </div>

    <!-- Loading & Content -->
    <Loading v-if="isItemsLoading" />
    <div v-else>
      <div v-if="checkItems">
        <router-view
          :items="items"
          :images="images"
          @request-delete="requestDeleteItemFromChild"
          @request-edit="handleEditItemFromChild"
        />
      </div>
      <div v-else class="text-center py-20">
        <p class="text-2xl text-gray-500">No sale item</p>
      </div>
    </div>

    <!-- Pagination -->
    <PaginationControl
      v-if="totalPages > 1"
      :currentPage="saleItemStore.page"
      :totalPages="totalPages"
      @page-changed="handlePageChange"
    />
  </div>
</template>
