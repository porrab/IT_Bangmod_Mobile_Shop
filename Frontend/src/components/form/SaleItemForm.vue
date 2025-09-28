<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import draggable from 'vuedraggable'
import { useRouter, useRoute } from 'vue-router'

import noPicture from '@/assets/NoPicture.png'

import { useAlertStore } from '@/stores/alertStore'
import { useMutation } from '@/libs/useMutation'
import { useQuery } from '@/libs/useQuery'
import TextSection from '../TextSection.vue'
import InputError from '../InputError.vue'
import { fetchAllBrandsV1 } from '@/api/brandService'
import { useAuthStore } from '@/stores/authStore'

import { createSaleItemv2, fetchSaleItemByIdv2, updateSaleItemv2 } from '@/api/saleItemService'
import { createSellerSaleItem } from '@/api/sellerService'

const alertStore = useAlertStore()
const router = useRouter()
const route = useRoute()
const props = defineProps({
  saleItemId: {
    type: String,
    required: false,
  },
})

const authStore = useAuthStore()
const sellerId = authStore.user.userType == 'SELLER' ? authStore.user?.id : ''
console.log(sellerId)
const apiUrl = import.meta.env.VITE_API_URL

const isEdit = computed(() => !!props.saleItemId)
// Refs
const fileInput = ref(null) // input element
const selectedFiles = ref([])
const images = ref([noPicture, noPicture, noPicture, noPicture])
const mainImage = ref(images.value[0])
const saleItem = ref({})

const form = ref({
  brand: null,
  model: null,
  price: null,
  description: null,
  ramGb: null,
  screenSizeInch: null,
  storageGb: null,
  color: null,
  quantity: null,
  images: null,
})

// Queries using useQuery
const {
  data: brands,
  isLoading: brandsLoading,
  isError: brandsError,
  error: brandsErrorData,
} = useQuery({
  queryKey: ['brands'],
  queryFn: fetchAllBrandsV1,
})

const getDisplayFileName = (fileName) => {
  if (!fileName || typeof fileName !== 'string') {
    return ''
  }

  const underscoreIndex = fileName.indexOf('_')

  if (underscoreIndex > 0) {
    return fileName.substring(underscoreIndex + 1)
  }

  return fileName
}

const { data: saleItemData } = useQuery({
  queryKey: ['saleItem', props.saleItemId],
  queryFn: async () => {
    if (!props.saleItemId) return null
    const result = await fetchSaleItemByIdv2(props.saleItemId)
    if (!result) {
      router.replace({ name: 'NotFound' })
      return null
    }
    saleItem.value = result.saleItemDetailDto

    // set images
    const fetchedImages = (result.saleItemImages || [])
      .map((img) => (img.fileName ? `${apiUrl}/uploads/${img.fileName}` : noPicture))
      .slice(0, 4)

    images.value = [...fetchedImages]

    selectedFiles.value = (result.saleItemImages || []).map((img) => ({
      name: img.fileName,
      previewUrl: `${apiUrl}/uploads/${img.fileName}`,
      isFromServer: true,
    }))

    while (images.value.length < 4) images.value.push(noPicture)
    mainImage.value = images.value[0]

    return result
  },
  enabled: isEdit.value,
})

watch(
  [saleItem, brands],
  () => {
    if (isEdit.value && saleItem.value && brands.value) {
      initializeForm()
    }
  },
  { immediate: true },
)

const createMutation = useMutation({
  mutationFn: ({ sellerId, formData }) => createSellerSaleItem(sellerId, formData),
  onSuccess: () => {
    alertStore.success('Sale item created successfully!')
    router.replace({ name: 'ListItem' })
  },
  onError: (err) => {
    console.error(err)
    alertStore.error('Failed to create sale item.')
  },
})

const updateMutation = useMutation({
  mutationFn: ({ id, formData }) => updateSaleItemv2(id, formData),
  onSuccess: () => {
    alertStore.success('Sale item updated successfully!')
    router.go(-1)
  },
  onError: (err) => {
    console.error(err)
    alertStore.error('Failed to update sale item.')
  },
})

const prepareFormData = () => {
  const formData = new FormData()

  // From field
  const saleItemPrefix = isEdit.value ? 'saleItem.' : ''
  formData.append(`${saleItemPrefix}brand.id`, form.value.brand?.id ?? '')
  formData.append(`${saleItemPrefix}brand.name`, form.value.brand?.name?.trim() ?? '')
  formData.append(`${saleItemPrefix}model`, form.value.model?.trim() ?? '')
  formData.append(`${saleItemPrefix}price`, form.value.price ?? 0)
  formData.append(`${saleItemPrefix}description`, form.value.description?.trim() ?? '')
  formData.append(`${saleItemPrefix}ramGb`, form.value.ramGb ?? '')
  formData.append(`${saleItemPrefix}screenSizeInch`, form.value.screenSizeInch ?? '')
  formData.append(`${saleItemPrefix}storageGb`, form.value.storageGb ?? '')
  formData.append(`${saleItemPrefix}color`, form.value.color?.trim() ?? '')
  formData.append(`${saleItemPrefix}quantity`, form.value.quantity ?? 0)

  // Images
  if (isEdit.value) {
    const originalImagesMap = new Map(
      (originalForm.value.images || []).map((img, index) => [
        img.name,
        { ...img, originalIndex: index },
      ]),
    )
    selectedFiles.value.forEach((file, index) => {
      if (!file?.name) return // 🚨 skip files with null/empty name

      // new files
      if (file instanceof File) {
        formData.append(`imageInfos[${index}].status`, 'NEW')
        formData.append(`imageInfos[${index}].fileName`, file.name)
        formData.append(`imageInfos[${index}].imageFile`, file)
        formData.append(`imageInfos[${index}].order`, index)
        return
      }

      // file from server
      if (file.isFromServer) {
        const originalImage = originalImagesMap.get(file.name)
        if (originalImage) {
          const status = index === originalImage.originalIndex ? 'ONLINE' : 'MOVE'
          formData.append(`imageInfos[${index}].status`, status)
          formData.append(`imageInfos[${index}].fileName`, file.name)
          formData.append(`imageInfos[${index}].order`, index)

          originalImagesMap.delete(file.name)
        }
      }
    })

    // delete file
    let currentIndex = selectedFiles.value.length
    for (const deletedImage of originalImagesMap.values()) {
      if (!deletedImage?.name) continue // 🚨 skip null name deletes
      formData.append(`imageInfos[${currentIndex}].status`, 'DELETE')
      formData.append(`imageInfos[${currentIndex}].fileName`, deletedImage.name)
      currentIndex++
    }
  } else {
    // create file
    selectedFiles.value
      .filter((f) => f instanceof File && f?.name) // 🚨 skip null names
      .forEach((file) => {
        formData.append('images', file)
      })
  }

  return formData
}
// Simplified submit function using mutations
const submitForm = () => {
  const formData = prepareFormData()

  if (isEdit.value) {
    console.log('update')
    updateMutation.mutate({ id: props.saleItemId, formData })
  } else {
    if (!sellerId) {
      alertStore.error('Seller ID not found.')
      return
    }
    console.log('create')
    createMutation.mutate({ sellerId, formData })
  }
}
// Computed for loading states
const isSubmitting = computed(() => {
  return createMutation.isLoading.value || updateMutation.isLoading.value
})

// Image handling functions
const selectImage = (img) => {
  mainImage.value = img
}

const triggerFileInput = () => {
  fileInput.value.click()
}

const getUniqueFileName = (newFile, existingFiles) => {
  const validExistingFiles = Array.isArray(existingFiles) ? existingFiles : []
  // Get display names (without server prefixes) for comparison
  const existingDisplayNames = validExistingFiles
    .map((f) => getDisplayFileName(f.name))
    .filter(Boolean)

  let newName = newFile.name
  let counter = 1

  const nameParts = newFile.name.split('.')
  const extension = nameParts.length > 1 ? `.${nameParts.pop()}` : ''
  const baseName = nameParts.join('.')

  while (existingDisplayNames.includes(newName)) {
    newName = `${baseName}(${counter})${extension}`
    counter++
  }

  if (newName !== newFile.name) {
    return new File([newFile], newName, { type: newFile.type })
  }
  return newFile
}

const onFilesChange = (event) => {
  const files = Array.from(event.target.files)
  const maxFiles = 4
  const remainingSlots = maxFiles - selectedFiles.value.filter((file) => file.name !== null).length

  if (remainingSlots <= 0) {
    event.target.value = ''
    alertStore.warning(`Maximum ${maxFiles} pictures are allowed`)
    return
  }

  const filesToAdd = []
  for (const file of files) {
    if (file.size > 2 * 1024 * 1024) {
      alertStore.error(`${file.name} is larger than 2MB and was skipped.`)
      continue
    }
    const uniqueFile = getUniqueFileName(file, selectedFiles.value)
    filesToAdd.push(uniqueFile)
  }

  if (filesToAdd.length === 0) {
    event.target.value = ''
    return
  }

  if (filesToAdd.length > remainingSlots) {
    alertStore.warning(
      `You can only upload ${remainingSlots} more picture(s). Extra files were skipped.`,
    )
  }

  const limitedFiles = filesToAdd.slice(0, remainingSlots)

  let addIndex = 0
  for (let i = 0; i < selectedFiles.value.length && addIndex < limitedFiles.length; i++) {
    if (selectedFiles.value[i].name === null) {
      selectedFiles.value[i] = limitedFiles[addIndex]
      addIndex++
    }
  }

  if (addIndex < limitedFiles.length) {
    selectedFiles.value.push(...limitedFiles.slice(addIndex))
  }

  event.target.value = ''
}

const removeFile = (index) => {
  selectedFiles.value[index] = { name: null }
}

const animateMove = (index, direction, callback) => {
  const listItems = document.querySelectorAll('.draggable-item')
  const listItem1 = listItems[index]
  let listItem2 = null

  if (direction === 'up') {
    listItem2 = listItems[index - 1]
  } else {
    listItem2 = listItems[index + 1]
  }

  if (!listItem1 || !listItem2) return

  // Animate
  listItem1.style.transition = 'transform 0.3s ease-in-out'
  listItem1.style.transform = direction === 'up' ? 'translateY(-110%)' : 'translateY(110%)'

  listItem2.style.transition = 'transform 0.3s ease-in-out'
  listItem2.style.transform = direction === 'up' ? 'translateY(110%)' : 'translateY(-110%)'

  // After animation, hide both items, then trigger DOM reorder
  setTimeout(() => {
    listItem1.style.transition = 'none'
    listItem2.style.transition = 'none'
    listItem1.style.visibility = 'hidden'
    listItem2.style.visibility = 'hidden'

    if (callback) callback()

    // Wait for DOM update, then show and clear styles
    requestAnimationFrame(() => {
      listItem1.style.transform = ''
      listItem2.style.transform = ''
      listItem1.style.visibility = 'visible'
      listItem2.style.visibility = 'visible'
    })
  }, 300)
}

const moveFileUp = (index) => {
  if (index > 0) {
    animateMove(index, 'up', () => {
      const temp = selectedFiles.value[index]
      selectedFiles.value[index] = selectedFiles.value[index - 1]
      selectedFiles.value[index - 1] = temp
      // updateImgSequence()
    })
  }
}

const moveFileDown = (index) => {
  if (index < selectedFiles.value.length - 1) {
    animateMove(index, 'down', () => {
      const temp = selectedFiles.value[index]
      selectedFiles.value[index] = selectedFiles.value[index + 1]
      selectedFiles.value[index + 1] = temp
      // updateImgSequence()
    })
  }
}

const brandIsSelected = computed(() => {
  if (form.value.brand === null) {
    return true
  }
  return form.value.brand !== undefined && form.value.brand !== ''
})

const modelInLength = computed(() => {
  const modelValue = form.value.model
  if (modelValue === null) {
    return true
  }
  if (!modelValue || String(modelValue).trim() === '') {
    return false
  }
  const trimmedModel = String(modelValue).trim()
  return trimmedModel.length > 0 && trimmedModel.length <= 60
})

const priceValid = computed(() => {
  const priceValue = form.value.price
  if (priceValue === null) {
    return true
  }
  return typeof priceValue === 'number' && priceValue >= 0 && priceValue !== undefined
})

const descriptionInLength = computed(() => {
  const descriptionValue = form.value.description
  if (descriptionValue === null) {
    return true
  }
  if (descriptionValue === undefined || String(descriptionValue).trim() === '') {
    return false
  }
  const trimmedDescription = String(descriptionValue).trim()
  return trimmedDescription.length > 0 && trimmedDescription.length <= 16384
})

const ramSize = computed(() => {
  const ramValue = form.value.ramGb
  if (ramValue === null || ramValue === undefined || String(ramValue).trim() === '') {
    return true
  }
  return typeof ramValue === 'number' && ramValue > 0
})

const screenSize = computed(() => {
  const screenSizeValue = form.value.screenSizeInch
  if (
    screenSizeValue === null ||
    screenSizeValue === undefined ||
    String(screenSizeValue).trim() === ''
  ) {
    return true
  }
  if (typeof screenSizeValue === 'number' && screenSizeValue <= 0) {
    return false
  }
  const numString = String(screenSizeValue)

  const decimalPattern = /^(?!0*(\.0+)?$)(\d{1,2}(\.\d{1,2})?|\.\d{1,2})$/

  if (!decimalPattern.test(numString)) {
    return false
  }
  return true
})

const storageSize = computed(() => {
  const storageValue = form.value.storageGb
  if (storageValue === null || storageValue === undefined || String(storageValue).trim() === '') {
    return true
  }
  return typeof storageValue === 'number' && storageValue > 0 && Number.isInteger(storageValue)
})

const color = computed(() => {
  const colorValue = form.value.color
  if (colorValue === null || colorValue === undefined || String(colorValue).trim() === '') {
    return true
  }
  const trimmedLength = String(colorValue).trim().length
  return trimmedLength > 0 && trimmedLength <= 40
})

const quantityValid = computed(() => {
  const quantityValue = form.value.quantity
  if (quantityValue === null) {
    return true
  }
  return quantityValue !== undefined && typeof quantityValue === 'number' && quantityValue >= 0
})

const isFormValid = computed(() => {
  return !!(
    modelInLength.value &&
    form.value.model &&
    brandIsSelected.value &&
    form.value.brand &&
    priceValid.value &&
    form.value.price &&
    descriptionInLength.value &&
    form.value.description &&
    ramSize.value &&
    storageSize.value &&
    color.value &&
    screenSize.value &&
    quantityValid.value &&
    form.value.quantity
  )
})
const originalForm = ref({})

const isModified = computed(() => {
  // Compare simple fields
  for (const key of Object.keys(form.value)) {
    if (key === 'images') continue
    if (form.value[key] !== originalForm.value[key]) return true
  }

  // Compare images (name and order)
  const formImages = selectedFiles.value.map((f) => f.name || null)
  const originalImages = (originalForm.value.images || []).map((f) => f.name || null)

  if (formImages.length !== originalImages.length) return true
  for (let i = 0; i < formImages.length; i++) {
    if (formImages[i] !== originalImages[i]) return true
  }

  return false
})

// Ensure button enables on image-only changes
const isButtonDisabled = computed(
  () => isSubmitting.value || (isEdit.value && !isModified.value) || !isFormValid.value,
)

const initializeForm = () => {
  if (!saleItem.value || !brands.value) return

  const initial = {
    brand: brands.value.find((b) => b.name === saleItem.value.brandName) || null,
    model: saleItem.value.model,
    price: saleItem.value.price,
    description: saleItem.value.description,
    ramGb: saleItem.value.ramGb,
    screenSizeInch: saleItem.value.screenSizeInch,
    storageGb: saleItem.value.storageGb,
    color: saleItem.value.color,
    quantity: saleItem.value.quantity,
    images: saleItem.value.images,
  }

  form.value = { ...initial }

  // Set originalForm for change detection
  originalForm.value = {
    ...form.value,
    images: selectedFiles.value.filter((f) => f.isFromServer).map((f) => ({ ...f })),
  }
}

watch(
  selectedFiles,
  (files) => {
    images.value = files.map((file) =>
      file instanceof File ? URL.createObjectURL(file) : file.previewUrl || noPicture,
    )
    while (images.value.length < 4) images.value.push(noPicture)
    mainImage.value = images.value[0]
  },
  { deep: true },
)
</script>

<template>
  <div>
    <div class="rounded-2xl container flex flex-col">
      <!-- Breadcrumb -->
      <div class="mb-8 text-sm text-gray-600">
        <button @click="$router.back()" class="itbms-home-button">
          <span class="text-blue-600 hover:underline">Sale Item List</span>
        </button>
        <span class="mx-1">></span>

        <span v-if="!isEdit">New Sale Item</span>
        <span v-else class="text-blue-600 hover:underline cursor-pointer" @click="$router.back()">
          {{ saleItem.brandName }} {{ saleItem.model }} {{ saleItem.storageGb }} Gb
        </span>
      </div>
      <TextSection>{{ isEdit ? 'Edit Item' : 'Add Item' }}</TextSection>
      <!-- Main Content -->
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
          <div class="p-4 h-1/4">
            <input
              type="file"
              ref="fileInput"
              @change="onFilesChange"
              accept="image/*"
              multiple
              style="display: none"
            />

            <button class="btn bg-amber-400 hover:bg-amber-600" @click="triggerFileInput">
              Choose Pictures
            </button>
            <!-- Files -->
            <draggable v-model="selectedFiles" item-key="url" class="p-4" ghost-class="bg-gray-200">
              <template #item="{ element, index }">
                <div
                  v-if="element != { name: null }"
                  class="draggable-item transition-transform duration-300 ease-in-out transform flex justify-between items-center w-96 h-24 border-2 p-4 mb-2 rounded-2xl cursor-grab"
                >
                  <div class="">
                    {{ index + 1 }} .
                    <span>{{ getDisplayFileName(element.name) }}</span>
                  </div>
                  <div class="flex items-center gap-6">
                    <div @click="removeFile(index)" class="cursor-pointer text-red-500">✕</div>

                    <div class="flex-col flex">
                      <div
                        v-if="index > 0"
                        @click="moveFileUp(index)"
                        class="cursor-pointer text-blue-500 text-3xl font-bold hover:text-blue-800"
                      >
                        ↑
                      </div>
                      <div
                        v-if="index < selectedFiles.length - 1"
                        @click="moveFileDown(index)"
                        class="cursor-pointer text-blue-500 text-3xl font-bold hover:text-blue-800"
                      >
                        ↓
                      </div>
                    </div>
                  </div>
                </div>
              </template>
            </draggable>
          </div>
        </div>
        <div class="flex flex-col gap-4 w-1/2">
          <!-- Brand -->
          <div>
            <label for="brand" class="block text-sm font-medium text-gray-800 mb-2 tracking-wide">
              Brand <span class="text-red-500">*</span>
              <InputError :show="!brandIsSelected">Brand must be selected.</InputError>
            </label>
            <select
              required
              id="brand"
              v-model="form.brand"
              class="itbms-brand cursor-pointer w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">Select a brand</option>
              <option v-for="brand in brands" :key="brand.id" :value="brand">
                {{ brand.name }}
              </option>
            </select>
          </div>

          <!-- Model -->
          <div>
            <label for="model" class="block text-sm font-medium text-gray-800 mb-2 tracking-wide">
              Model <span class="text-red-500">*</span>
              <InputError :show="!modelInLength">Model must be 1-60 characters long.</InputError>
            </label>
            <input
              required
              id="model"
              type="text"
              v-model.trim="form.model"
              placeholder="e.g., iPhone 15 Pro"
              class="itbms-model w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <!-- Price -->
          <div>
            <label for="price" class="block text-sm font-medium text-gray-700"
              >Price (Baht) <span class="text-red-500">*</span>
              <InputError :show="!priceValid">Price must be non-negative integer.</InputError>
            </label>
            <input
              required
              id="price"
              type="number"
              v-model.number="form.price"
              class="itbms-price w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <!-- Description -->
          <div>
            <label for="description" class="block text-sm font-medium text-gray-700"
              >Description <span class="text-red-500">*</span>
              <InputError :show="!descriptionInLength"
                >Description must be 1-16,384 characters long.</InputError
              >
            </label>
            <textarea
              required
              id="description"
              v-model.trim="form.description"
              rows="4"
              class="itbms-description w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            ></textarea>
          </div>

          <!-- RAM, Screen Size, Storage, Color -->
          <div class="grid md:grid-cols-2 gap-4">
            <div>
              <label for="ramGb" class="block text-sm font-medium text-gray-700"
                >RAM (GB)
                <InputError :show="!ramSize"
                  >RAM size must be positive integer or not specified.</InputError
                >
              </label>
              <input
                id="ramGb"
                type="number"
                v-model.number="form.ramGb"
                min="0"
                class="itbms-ramGb w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label for="screenSizeInch" class="block text-sm font-medium text-gray-700"
                >Screen Size (inches)
                <InputError :show="!screenSize"
                  >Screen size must be positive number with at most 2 decimal points or not
                  specified.</InputError
                >
              </label>
              <input
                id="screenSizeInch"
                type="number"
                v-model.number="form.screenSizeInch"
                step="0.1"
                min="0"
                class="itbms-screenSizeInch w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label for="storageGb" class="block text-sm font-medium text-gray-700"
                >Storage (GB)
                <InputError :show="!storageSize"
                  >Storage size must be positive integer or not specified.</InputError
                >
              </label>
              <input
                id="storageGb"
                type="number"
                v-model.number="form.storageGb"
                min="0"
                class="itbms-storageGb w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label for="color" class="block text-sm font-medium text-gray-700"
                >Color
                <InputError :show="!color"
                  >Color must be 1-40 characters long or not specified.</InputError
                >
              </label>
              <input
                id="color"
                type="text"
                v-model.trim="form.color"
                class="itbms-color w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>

          <!-- Quantity -->
          <div class="w-2/4">
            <label for="quantity" class="block text-sm font-medium text-gray-700"
              >Quantity <span class="text-red-500">*</span>
              <InputError :show="!quantityValid">Quantity must be non-negative integer.</InputError>
            </label>
            <input
              id="quantity"
              type="number"
              v-model.number="form.quantity"
              min="0"
              class="itbms-quantity w-full p-2 border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <!-- Buttons -->
          <div class="mt-12 flex gap-8">
            <button
              @click="submitForm"
              :disabled="isButtonDisabled"
              class="itbms-save-button px-4 py-2 rounded text-white transition duration-300 ease-in-out"
              :class="{
                'bg-gray-400 cursor-not-allowed': isButtonDisabled,
                'bg-blue-600 hover:bg-blue-700 cursor-pointer': !isButtonDisabled,
              }"
            >
              Save
            </button>
            <button
              @click="router.back()"
              class="itbms-cancel-button cursor-pointer px-4 py-2 bg-gray-500 text-white rounded hover:bg-gray-600 transition duration-300"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
