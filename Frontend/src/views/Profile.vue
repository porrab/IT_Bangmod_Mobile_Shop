<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { getItemById } from '@/libs/fetchUtils'

const authStore = useAuthStore()
const user = authStore.user

const userData = ref(null)
const isLoading = ref(true)
const isError = ref(false)
const baseUrl = import.meta.env.VITE_API_URL

onMounted(async () => {
  if (user?.id) {
    try {
      isLoading.value = true
      isError.value = false
      const url = `${baseUrl}/v2/users/${user.id}`
      console.log('Fetching:', url)
      userData.value = await getItemById(url)
      console.log('User data:', userData.value)
    } catch (err) {
      console.error(err)
      isError.value = true
    } finally {
      isLoading.value = false
    }
  }
})

function maskNumber(value) {
  if (!value) return ''
  const len = value.length
  return value
    .split('')
    .map((char, i) => {
      // show 3rd, 2nd, 1st from end, mask all others including last
      if (i >= len - 4 && i < len - 1) return char
      return '*'
    })
    .join('')
}
</script>

<template>
  <div class="container">
    <div class="mb-5 text-sm text-gray-600">
      <RouterLink :to="{ name: 'SaleItems' }"
        ><span class="itbms-home-button text-blue-600 hover:underline">Home</span></RouterLink
      >
      <span class="mx-1">></span>
      Profile
    </div>
    <div class="max-w-md mx-auto bg-white shadow-lg rounded-xl p-6 mt-10">
      <h2 class="text-2xl font-semibold mb-4 text-center">Profile</h2>

      <div v-if="isLoading" class="text-center text-gray-500">Loading...</div>
      <div v-else-if="isError" class="text-center text-red-500">Error loading data</div>

      <div v-else-if="userData" class="space-y-3">
        <div class="flex justify-between">
          <span class="font-medium text-gray-700">Nickname:</span>
          <span class="itbms-nickname text-gray-900">{{ userData.nickName || '-' }}</span>
        </div>
        <div class="flex justify-between">
          <span class="font-medium text-gray-700">Email:</span>
          <span class="itbms-email text-gray-900">{{ userData.email || '-' }}</span>
        </div>
        <div class="flex justify-between">
          <span class="font-medium text-gray-700">Full Name:</span>
          <span class="itbms-fullname text-gray-900">{{ userData.fullName || '-' }}</span>
        </div>
        <div class="flex justify-between">
          <span class="font-medium text-gray-700">User Type:</span>
          <span class="itbms-type text-gray-900">{{ userData.userType || '-' }}</span>
        </div>
        <div v-if="userData.userType === 'SELLER'" class="space-y-3">
          <div class="flex justify-between">
            <span class="font-medium text-gray-700">Phone:</span>
            <span class="itbms-mobile text-gray-900">{{ maskNumber(userData.phoneNumber)|| '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="font-medium text-gray-700">Bank Account:</span>
            <span class="itbms-bankAccount text-gray-900">{{ maskNumber(userData.bankAccount) || '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="font-medium text-gray-700">Bank Name:</span>
            <span class="itbms-bankName text-gray-900">
              {{ userData.bankName || '-' }}
            </span>
          </div>
        </div>
      </div>

      <div class="mt-6 text-center">
        <RouterLink
          :to="{ name: 'editProfile' }"
          class="itbms-profile-button inline-block px-6 py-2 bg-blue-600 text-white font-medium rounded-lg shadow hover:bg-blue-700 transition-colors"
        >
          Edit Profile
        </RouterLink>
      </div>
    </div>
  </div>
</template>
