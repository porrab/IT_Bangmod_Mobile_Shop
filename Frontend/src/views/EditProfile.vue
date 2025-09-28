<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { getItemById, putData } from '@/libs/fetchUtils'
import { useAlertStore } from '@/stores/alertStore'

const router = useRouter()
const authStore = useAuthStore()
const alert = useAlertStore()
const user = authStore.user
const userType = ref(user?.userType || 'BUYER')

const userData = ref(null)
const isLoading = ref(true)
const isError = ref(false)
const baseUrl = import.meta.env.VITE_API_URL

const formData = ref({
  nickName: '',
  email: '',
  fullName: '',
  phoneNumber: '',
  bankAccount: '',
  bankName: '',
})

// Keep original data to compare for changes
const originalData = ref({ ...formData.value })

// Fetch user data on mount
onMounted(async () => {
  if (user?.id) {
    try {
      isLoading.value = true
      isError.value = false
      const url = `${baseUrl}/v2/users/${user.id}`
      const data = await getItemById(url)
      userData.value = data
    } catch (err) {
      console.error(err)
      isError.value = true
    } finally {
      isLoading.value = false
    }
  }
})

// Pre-fill form and originalData when userData changes
watch(
  userData,
  (newData) => {
    if (newData) {
      formData.value.nickName = newData.nickName || ''
      formData.value.email = newData.email || ''
      formData.value.fullName = newData.fullName || ''
      formData.value.userType = newData.userType
      formData.value.phoneNumber = newData.phoneNumber || ''
      formData.value.bankAccount = newData.bankAccount || ''
      formData.value.bankName = newData.bankName || ''

      // Save original
      originalData.value = { ...formData.value }
    }
  },
  { immediate: true },
)

// Validation helpers
function validateFullName(name) {
  return name.trim().length >= 4 && name.trim().length <= 40
}

function validateForm() {
  return (
    formData.value.nickName.trim() &&
    formData.value.fullName.trim() &&
    validateFullName(formData.value.fullName)
  )
}

// Computed to check if any field is modified
const isModified = computed(() =>
  Object.keys(formData.value).some((key) => formData.value[key] !== originalData.value[key]),
)

// Computed to enable save button
const canSave = computed(() => validateForm() && isModified.value)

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

// Save profile using JSON instead of FormData
async function saveProfile() {
  if (!canSave.value) return

  const url = `${baseUrl}/v2/users/${user.id}`
  const body = {
    nickName: formData.value.nickName.trim(),
    fullName: formData.value.fullName.trim(),
  }

  try {
    await putData(url, body, {
      headers: { 'Content-Type': 'application/json' },
      errorMessage: 'Cannot update profile',
    })
    alert.success('Your profile has been updated successfully!', 3000)
    router.push('/profile') // Redirect after success
  } catch (err) {
    console.error(err)
    alert(err.message)
  }
}

// Cancel using router
function cancelEdit() {
  router.back()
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
    <div class="min-h-screen flex justify-center items-start py-10">
      <div class="w-full max-w-3xl bg-white rounded-xl shadow-lg p-8">
        <h1 class="text-3xl font-bold text-center mb-6">Edit Profile</h1>

        <!-- Basic info -->
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
          <div class="flex flex-col">
            <label class="mb-1 font-medium text-gray-700">Nickname</label>
            <input
              type="text"
              v-model="formData.nickName"
              class="itbms-nickname border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>
          <div class="flex flex-col">
            <label class="mb-1 font-medium text-gray-700">Email</label>
            <input
              type="text"
              v-model="formData.email"
              readonly
              class="itbms-email border border-gray-300 bg-gray-100 rounded-lg px-3 py-2"
            />
          </div>
          <div class="flex flex-col md:col-span-2">
            <label class="mb-1 font-medium text-gray-700">Full Name</label>
            <input
              type="text"
              v-model="formData.fullName"
              class="itbms-fullname border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>
          <div class="flex flex-col">
            <label class="mb-1 font-medium text-gray-700">Type</label>
            <input
              type="text"
              :value="formData.userType"
              readonly
              class="itbms-type border border-gray-300 bg-gray-100 rounded-lg px-3 py-2"
            />
          </div>
        </div>

        <!-- Seller fields -->
        <div v-if="userType === 'SELLER'" class="mb-6">
          <h2 class="text-xl font-semibold mb-4 text-gray-800">Seller Info</h2>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-4">
            <div class="flex flex-col">
              <label class="mb-1 font-medium text-gray-700">Phone Number</label>
              <input
                type="text"
                :value="maskNumber(formData.phoneNumber)"
                readonly
                class="itbms-mobile border border-gray-300 bg-gray-100 rounded-lg px-3 py-2"
              />
            </div>
            <div class="flex flex-col">
              <label class="mb-1 font-medium text-gray-700">Bank Account</label>
              <input
                type="text"
                :value="maskNumber(formData.bankAccount)"
                readonly
                class="itbms-bankAccount border border-gray-300 bg-gray-100 rounded-lg px-3 py-2"
              />
            </div>
            <div class="flex flex-col">
              <label class="mb-1 font-medium text-gray-700">Bank Name</label>
              <input
                type="text"
                v-model="formData.bankName"
                readonly
                class="itbms-bankName border border-gray-300 bg-gray-100 rounded-lg px-3 py-2"
              />
            </div>
          </div>
        </div>

        <!-- Submit buttons -->
        <div class="text-center flex justify-center gap-4">
          <button
            type="button"
            :disabled="!canSave"
            @click="saveProfile"
            class="itbms-save-button bg-blue-500 disabled:bg-gray-400 text-white font-semibold px-6 py-2 rounded-lg hover:bg-blue-600 transition"
          >
            Save Changes
          </button>
          <button
            type="button"
            @click="cancelEdit"
            class="itbms-cancel-button bg-gray-300 text-gray-800 font-semibold px-6 py-2 rounded-lg hover:bg-gray-400 transition hover:cursor-pointer"
          >
            Cancel
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
