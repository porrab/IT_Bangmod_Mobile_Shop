<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { addItem, editItem, getItemById, getItems } from '@/libs/fetchUtils'
import Action from '@/components/Action.vue'
import Loading from '@/components/Loading.vue'
import TextSection from '@/components/TextSection.vue'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAlertStore } from '@/stores/alertStore'
import InputError from '../InputError.vue'
import { createBrand, fetchAllBrandsV1, fetchBrandById, updateBrand } from '@/api/brandService'
import { fetchSaleItemById } from '@/api/saleItemService'
const props = defineProps({
  brandId: {
    type: String,
  },
})
const url = import.meta.env.VITE_API_URL
const router = useRouter()

const newBrand = ref({
  name: null,
  websiteUrl: null,
  countryOfOrigin: null,
  isActive: true,
})
const beforeBrand = ref([])
const isEdit = computed(() => {
  return !!props.brandId
})
const brands = ref([])
const isLoading = ref(false)
onMounted(async () => {
  isLoading.value = true
  try {
    brands.value = await fetchAllBrandsV1()

    if (isEdit.value) {
      const fetchData = await fetchBrandById(props.brandId)
      if (fetchData) {
        beforeBrand.value = fetchData

        newBrand.value.name = beforeBrand.value.name
        newBrand.value.websiteUrl = beforeBrand.value.websiteUrl
        newBrand.value.countryOfOrigin = beforeBrand.value.countryOfOrigin
        newBrand.value.isActive =
          typeof fetchData.isActive === 'boolean' ? fetchData.isActive : true
      } else {
        alertStore.error(`Brand with ID ${props.brandId} not found. Redirecting...`, 4000)
        setTimeout(() => router.replace({ name: 'NotFound' }))
      }
    }
  } catch (e) {
    console.log(e)
    alertStore.error('Failed to load brand')
  } finally {
    isLoading.value = false
  }
})
const isNameTaken = computed(() => {
  if (!newBrand.value.name || !brands.value || brands.value.length === 0) {
    return false
  }
  const currentNameLower = newBrand.value.name.trim().toLowerCase()

  if (isEdit.value) {
    return brands.value.some(
      (brand) =>
        String(brand.id) !== props.brandId && brand.name.toLowerCase() === currentNameLower,
    )
  } else {
    return brands.value.some((brand) => brand.name.toLowerCase() === currentNameLower)
  }
})

const isFill = computed(() => {
  const nameFilled = newBrand.value.name && newBrand.value.name.trim() !== ''
  return nameFilled
})
const isModified = computed(() => {
  if (
    !isEdit.value ||
    !beforeBrand.value ||
    typeof beforeBrand.value !== 'object' ||
    Object.keys(beforeBrand.value).length === 0
  ) {
    return false
  }

  const b = beforeBrand.value
  const n = newBrand.value

  if ((n.name || '').trim() !== (b.name || '').trim()) return true
  if ((n.websiteUrl || '').trim() !== (b.websiteUrl || '').trim()) return true
  if ((n.countryOfOrigin || '').trim() !== (b.countryOfOrigin || '').trim()) return true
  if (n.isActive !== b.isActive) return true
  return false
})
const alertStore = useAlertStore()

const handleSubmitBrand = async () => {
  if (!isFill.value) {
    alertStore.warning('Please fill in all required fields')
    return
  }
  if (isNameTaken.value) {
    alertStore.warning(`Brand Name ${newBrand.value.name} already exist.`)
    return
  }
  if (isEdit.value && !isModified.value) {
    alertStore.info('No changes were made.')
    return
  }
  isLoading.value = true
  try {
    if (isEdit.value && isModified.value) {
      newBrand.value
      await updateBrand(props.brandId, newBrand.value)
      alertStore.success('The brand has been updated.')
      router.replace({ name: 'Brands' })
    } else {
      await createBrand(newBrand.value)
      alertStore.success('The brand has been added.')
      router.replace({ name: 'Brands' })
    }
  } catch (e) {
    console.error('Error adding brand:', e)
    alertStore.error(`An error occurred: ${e} `, 5000)
  } finally {
    isLoading.value = false
  }
}
const brandName = computed(() => {
  const brandNameValue = newBrand.value.name
  if (brandNameValue === null || brandNameValue === undefined) {
    return true
  }
  if (brandNameValue.trim() === '' || brandNameValue.trim().length > 30) {
    return false
  }
  return true
})

const urlPattern = computed(() => {
  const urlValue = newBrand.value.websiteUrl
  if (urlValue === null || urlValue === undefined || urlValue.trim() === '') {
    return true
  }
  try {
    new URL(urlValue)
    return true
  } catch {
    return false
  }
})

const countryOfOrigin = computed(() => {
  const countryOfOriginValue = newBrand.value.countryOfOrigin
  if (
    countryOfOriginValue === null ||
    countryOfOriginValue === undefined ||
    countryOfOriginValue.trim() === ''
  ) {
    return true
  }
  if (countryOfOriginValue.trim().length > 80) {
    return false
  }
  return true
})
</script>
<template>
  <div class="container mx-auto p-4 md:p-8">
    <div class="mb-5 text-sm breadcrumbs">
      <button @click="$router.back()" class="itbms-home-button">
        <span class="itbms-item-list text-blue-600 hover:underline">Sale Item List</span>
      </button>

      <span class="mx-1">></span>
      <RouterLink :to="{ name: 'Brands' }">
        <span class="itbms-manage-brand hover:underline text-blue-600">Brand List</span>
      </RouterLink>
      <span class="mx-1">></span>

      <span class="text-gray-600">{{ newBrand.name || 'New Brand' }}</span>
    </div>
    <TextSection class="mb-5">
      {{ isEdit ? 'Edit Brand' : 'Add New Brand' }}
    </TextSection>

    <Loading v-if="isLoading"></Loading>
    <div v-else>
      <div class="bg-base-100 p-6 md:p-8 shadow-xl rounded-lg max-w-2xl mx-auto">
        <form @submit.prevent="handleSubmitBrand">
          <div class="grid grid-cols-1 gap-y-6 gap-x-4">
            <div class="form-control w-full">
              <label class="label" for="brandName">
                <span class="label-text text-base">Brand Name</span>
                <span class="text-error font-bold">*</span>
                <span v-show="isNameTaken" class="text-error">This name is already in use</span>
                <InputError :show="!brandName">Brand name must be 1-30 characters long.</InputError>
              </label>
              <input
                type="text"
                id="brandName"
                v-model.trim="newBrand.name"
                class="itbms-name input input-bordered w-full"
                required
              />
            </div>

            <div class="form-control w-full">
              <label class="label" for="websiteUrl">
                <span class="label-text text-base">Website URL</span>
                <InputError :show="!urlPattern"
                  >Brand URL must be a valid URL or not specified.</InputError
                >
              </label>
              <input
                type="url"
                id="websiteUrl"
                v-model.trim="newBrand.websiteUrl"
                class="itbms-websiteUrl input input-bordered w-full"
              />
            </div>

            <div class="grid md:grid-cols-2 gap-y-6 gap-x-4">
              <div class="form-control w-full">
                <label class="label" for="countryOfOrigin">
                  <span class="label-text text-base">Country of Origin</span>
                  <InputError :show="!countryOfOrigin"
                    >Brand country of origin must be 1-80 characters long or not
                    specified.</InputError
                  >
                </label>
                <input
                  type="text"
                  id="countryOfOrigin"
                  v-model.trim="newBrand.countryOfOrigin"
                  class="itbms-countryOfOrigin input input-bordered w-full"
                />
              </div>

              <div class="form-control w-full md:pt-9">
                <label class="label cursor-pointer flex justify-start items-center gap-3 p-0">
                  <span class="label-text text-base">Status</span>
                  <input
                    type="checkbox"
                    v-model="newBrand.isActive"
                    class="itbms-isActive toggle toggle-success toggle-md"
                  />
                  <span class="label-text">{{ newBrand.isActive ? 'Active' : 'Inactive' }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="mt-10 flex flex-col sm:flex-row justify-end gap-3">
            <button
              type="button"
              @click="router.back()"
              class="itbms-cancel-button btn btn-ghost w-full sm:w-auto"
            >
              Cancel
            </button>
            <button
              class="itbms-save-button btn btn-primary w-full sm:w-auto"
              :class="{
                'cursor-not-allowed':
                  !isFill ||
                  isNameTaken ||
                  (isEdit && !isModified) ||
                  !brandName ||
                  !urlPattern ||
                  !countryOfOrigin,
              }"
              :disabled="
                !isFill ||
                isNameTaken ||
                (isEdit && !isModified) ||
                !brandName ||
                !urlPattern ||
                !countryOfOrigin
              "
              type="submit"
            >
              Save
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.form-control .label-text {
  font-weight: 500;
}
</style>
