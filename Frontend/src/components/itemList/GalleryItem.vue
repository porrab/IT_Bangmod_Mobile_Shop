<script setup>
import GenericList from '@/components/GenericList.vue'
import noPicture from '@/assets/NoPicture.png'

const props = defineProps({
  items: {
    type: Array,
    required: true,
  },
  images: {
    type: Object,
    required: false,
    default: () => ({}),
  },
})

const apiUrl = import.meta.env.VITE_API_URL

function getImage(detail) {
  const img = props.images?.[detail.id]
  if (img && img.fileName) {
    return `${apiUrl}/uploads/${img.fileName}`
  }
  return noPicture
}
</script>

<template>
  <div class="mt-10">
    <div class="grid grid-flow-row grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
      <GenericList :items="items">
        <template #item="{ detail }">
          <RouterLink
            :to="{
              name: 'ItemDetail',
              params: { id: detail.id },
            }"
          >
            <div class="itbms-row p-3 shadow-xl rounded-2xl">
              <p class="itbms-brand font-extralight text-sm text-gray-400">
                {{ detail.brandName }}
              </p>

              <img
                :src="getImage(detail)"
                alt="Item image"
                class="w-full h-40 object-cover rounded-lg"
              />

              <p class="itbms-model font-bold cursor-pointer">{{ detail.model }}</p>
              <p class="itbms-color">{{ detail.color || 'No color detail' }}</p>

              <div class="flex justify-between">
                <div>
                  <span class="itbms-ramGb">{{ detail.ramGb || '-' }}</span
                  >/<span class="itbms-storageGb">{{ detail.storageGb || '-' }}</span>
                  <span class="itbms-storageGb-unit">GB</span>
                </div>
                <div class="flex text-red-600 font-bold">
                  <p class="itbms-price">
                    {{ detail.price.toLocaleString() }}
                  </p>
                  <span class="itbms-price-unit">฿</span>
                </div>
              </div>
            </div>
          </RouterLink>
        </template>
      </GenericList>
    </div>
  </div>
</template>
