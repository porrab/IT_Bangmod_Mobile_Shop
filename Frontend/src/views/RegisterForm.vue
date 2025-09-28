<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { createUser } from '@/api/userService'
import { useAlertStore } from '@/stores/alertStore'

const router = useRouter()
const alert = useAlertStore()

const accountType = ref('buyer')
const isSubmitting = ref(false)
const showPassword = ref(false)

const formData = ref({
  nickName: '',
  email: '',
  password: '',
  fullName: '',
  phoneNumber: '',
  bankAccount: '',
  bankName: '',
  idCardNumber: '',
  idCardImageFront: null,
  idCardImageBack: null,
})

// สำหรับ file management
const frontFileInput = ref(null)
const backFileInput = ref(null)
const frontSelectedFile = ref(null)
const backSelectedFile = ref(null)
const frontImagePreview = ref(null)
const backImagePreview = ref(null)

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[A-Za-z\d@$!%*?_/]{8,}$/

// Computed property to check if form is valid
const isFormValid = computed(() => {
  const basicValid =
    formData.value.nickName.trim() &&
    formData.value.email.trim() &&
    formData.value.password.trim() &&
    formData.value.fullName.trim()

  if (accountType.value === 'buyer') {
    return basicValid
  } else {
    return (
      basicValid &&
      formData.value.phoneNumber.trim() &&
      formData.value.bankAccount.trim() &&
      formData.value.bankName.trim() &&
      formData.value.idCardNumber.trim()
    )
  }
})

function setAccountType(type) {
  accountType.value = type
  // Clear seller specific fields when switching to buyer
  if (type === 'buyer') {
    formData.value.phoneNumber = ''
    formData.value.bankAccount = ''
    formData.value.bankName = ''
    formData.value.idCardNumber = ''

    // Clear images and previews
    clearAllImages()
  }
}

function clearAllImages() {
  formData.value.idCardImageFront = null
  formData.value.idCardImageBack = null
  frontSelectedFile.value = null
  backSelectedFile.value = null

  // Clear preview URLs
  if (frontImagePreview.value) {
    URL.revokeObjectURL(frontImagePreview.value)
    frontImagePreview.value = null
  }
  if (backImagePreview.value) {
    URL.revokeObjectURL(backImagePreview.value)
    backImagePreview.value = null
  }

  // Clear input values
  if (frontFileInput.value) frontFileInput.value.value = ''
  if (backFileInput.value) backFileInput.value.value = ''
}

function togglePassword() {
  showPassword.value = !showPassword.value
}

function triggerFileInput(side) {
  if (side === 'front') {
    frontFileInput.value.click()
  } else {
    backFileInput.value.click()
  }
}

function getDisplayFileName(fileName) {
  if (!fileName || typeof fileName !== 'string') {
    return ''
  }

  const underscoreIndex = fileName.indexOf('_')
  if (underscoreIndex > 0) {
    return fileName.substring(underscoreIndex + 1)
  }

  return fileName
}

function onFileChange(event, side) {
  const file = event.target.files[0]
  if (!file) return

  // ตรวจสอบว่าเป็นไฟล์รูปภาพหรือไม่
  if (!file.type.startsWith('image/')) {
    alert.error('please select a valid image file')
    return
  }

  // สร้าง preview URL
  const previewUrl = URL.createObjectURL(file)

  if (side === 'front') {
    // Clear old preview
    if (frontImagePreview.value) {
      URL.revokeObjectURL(frontImagePreview.value)
    }

    formData.value.idCardImageFront = file
    frontSelectedFile.value = file
    frontImagePreview.value = previewUrl
  } else {
    // Clear old preview
    if (backImagePreview.value) {
      URL.revokeObjectURL(backImagePreview.value)
    }

    formData.value.idCardImageBack = file
    backSelectedFile.value = file
    backImagePreview.value = previewUrl
  }
}

function removeFile(side) {
  if (side === 'front') {
    if (frontImagePreview.value) {
      URL.revokeObjectURL(frontImagePreview.value)
    }

    formData.value.idCardImageFront = null
    frontSelectedFile.value = null
    frontImagePreview.value = null
    if (frontFileInput.value) frontFileInput.value.value = ''
  } else {
    if (backImagePreview.value) {
      URL.revokeObjectURL(backImagePreview.value)
    }

    formData.value.idCardImageBack = null
    backSelectedFile.value = null
    backImagePreview.value = null
    if (backFileInput.value) backFileInput.value.value = ''
  }
}

function validateEmail(email) {
  return emailPattern.test(email)
}

function validatePassword(password) {
  return passwordPattern.test(password)
}

function validatefullName(fullName) {
  return fullName.length >= 4 && fullName.length <= 40
}

async function handleSubmit() {
  if (isSubmitting.value) return

  // Validate form
  if (!validateForm()) {
    return
  }

  isSubmitting.value = true

  try {
    // Create FormData for multipart/form-data request
    const submitData = new FormData()

    // Add basic fields
    submitData.append('nickName', formData.value.nickName.trim())
    submitData.append('email', formData.value.email.trim())
    submitData.append('password', formData.value.password)
    submitData.append('fullName', formData.value.fullName.trim())
    submitData.append('userTypeString', accountType.value.trim().toUpperCase())
    // Add seller specific fields if seller
    if (accountType.value === 'seller') {
      submitData.append('phoneNumber', formData.value.phoneNumber.trim())
      submitData.append('bankAccount', formData.value.bankAccount.trim())
      submitData.append('bankName', formData.value.bankName.trim())
      submitData.append('idCardNumber', formData.value.idCardNumber.trim())

      // Add files
      if (formData.value.idCardImageFront) {
        submitData.append('idCardImageFront', formData.value.idCardImageFront)
      }
      if (formData.value.idCardImageBack) {
        submitData.append('idCardImageBack', formData.value.idCardImageBack)
      }
    }

    console.log('Submitting registration data...')
    console.log('Account type:', accountType.value)
    console.log('Form data entries:')
    for (let [key, value] of submitData.entries()) {
      console.log(key, ':', value instanceof File ? `File: ${value.name}` : value)
    }

    const result = await createUser(submitData)

    // Success - redirect to sale items page
    alert.success('The user account has been successfully registered.')
    router.push({ name: 'Login' })
  } catch (error) {
    console.error('Registration failed:', error)
    alert.error(error.message || 'Registration failed. Please try again.')
  } finally {
    isSubmitting.value = false
  }
}

function validateForm() {
  // Validate nickName
  if (!formData.value.nickName.trim()) {
    alert.error('nickName is required')
    return false
  }

  // Validate email
  if (!formData.value.email.trim()) {
    alert.error('Email is required')
    return false
  }
  if (!validateEmail(formData.value.email)) {
    alert.error('Please enter a valid email address')
    return false
  }

  // Validate password
  if (!formData.value.password) {
    alert.error('Password is required')
    return false
  }
  if (!validatePassword(formData.value.password)) {
    alert.error(
      'Password must be at least 8 characters with uppercase, lowercase, number, and special character',
    )
    return false
  }

  // Validate fullName
  if (!formData.value.fullName.trim()) {
    alert.error('Full name is required')
    return false
  }
  if (!validatefullName(formData.value.fullName)) {
    alert.error('Full name must be between 4 and 40 characters')
    return false
  }

  // Seller specific validation
  if (accountType.value === 'seller') {
    if (!formData.value.phoneNumber.trim()) {
      alert.error('Mobile number is required for seller account')
      return false
    }
    if (!formData.value.bankAccount.trim()) {
      alert.error('Bank account number is required for seller account')
      return false
    }
    if (!formData.value.bankName.trim()) {
      alert.error('Bank name is required for seller account')
      return false
    }
    if (!formData.value.idCardNumber.trim()) {
      alert.error('National ID number is required for seller account')
      return false
    }
  }

  return true
}

function handleCancel() {
  router.push({ name: 'SaleItems' })
}
</script>

<template>
  <div class="min-h-screen bg-gray-50 p-3 sm:p-5">
    <!-- Mobile Layout -->
    <div class="lg:hidden">
      <div class="max-w-md mx-auto bg-white rounded-xl shadow-xl p-6">
        <!-- Small image for mobile -->
        <div class="mb-6">
          <img
            src="@/assets/register-pic.jpg"
            alt="phones"
            class="w-full h-32 object-cover rounded-lg"
          />
        </div>

        <h1 class="text-2xl font-semibold text-gray-800 mb-6 text-center">Create an account</h1>

        <!-- Account Type Selector -->
        <div class="flex bg-gray-100 rounded-lg p-1 mb-6">
          <button
            type="button"
            :class="
              accountType === 'buyer'
                ? 'flex-1 px-4 py-3 bg-gray-900 text-white rounded-md font-medium transition-all duration-200'
                : 'flex-1 px-4 py-3 bg-transparent text-gray-600 rounded-md font-medium cursor-pointer transition-all duration-200 hover:text-gray-700'
            "
            @click="setAccountType('buyer')"
          >
            Buyer
          </button>
          <button
            type="button"
            :class="
              accountType === 'seller'
                ? 'flex-1 px-4 py-3 bg-gray-900 text-white rounded-md font-medium transition-all duration-200'
                : 'flex-1 px-4 py-3 bg-transparent text-gray-600 rounded-md font-medium cursor-pointer transition-all duration-200 hover:text-gray-700'
            "
            @click="setAccountType('seller')"
          >
            Seller
          </button>
        </div>

        <!-- Mobile Form -->
        <form @submit.prevent="handleSubmit" class="flex flex-col gap-4">
          <!-- Basic Fields -->
          <input
            type="text"
            v-model.trim="formData.fullName"
            placeholder="Full name*"
            :class="[
              'w-full px-4 py-3 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
              formData.fullName.trim() && !validatefullName(formData.fullName)
                ? 'border-red-500 focus:border-red-500'
                : 'border-gray-200 focus:border-blue-500',
            ]"
            required
          />

          <input
            type="text"
            v-model.trim="formData.nickName"
            placeholder="nickName*"
            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
            required
          />

          <input
            type="email"
            v-model.trim="formData.email"
            placeholder="Email*"
            :class="[
              'w-full px-4 py-3 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
              formData.email.trim() && !validateEmail(formData.email)
                ? 'border-red-500 focus:border-red-500'
                : 'border-gray-200 focus:border-blue-500',
            ]"
            required
          />

          <div class="relative">
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model.trim="formData.password"
              placeholder="Password*"
              :class="[
                'w-full px-4 py-3 pr-12 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
                formData.password && !validatePassword(formData.password)
                  ? 'border-red-500 focus:border-red-500'
                  : 'border-gray-200 focus:border-blue-500',
              ]"
              required
            />
            <button
              type="button"
              @click="togglePassword"
              class="absolute right-3 top-1/2 transform -translate-y-1/2 border-none bg-transparent cursor-pointer text-base"
            >
              {{ showPassword ? '🙈' : '👁️' }}
            </button>
          </div>

          <!-- Seller Specific Fields for Mobile -->
          <div v-if="accountType === 'seller'" class="flex flex-col gap-4 mt-2">
            <input
              type="tel"
              v-model.trim="formData.phoneNumber"
              placeholder="Mobile Number*"
              class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
              required
            />

            <input
              type="text"
              v-model.trim="formData.bankAccount"
              placeholder="Bank Account No*"
              class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
              required
            />

            <input
              type="text"
              v-model.trim="formData.bankName"
              placeholder="Bank Name*"
              class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
              required
            />

            <input
              type="text"
              v-model.trim="formData.idCardNumber"
              placeholder="National ID Number*"
              class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
              required
            />

            <!-- Card Photo Upload for Mobile -->
            <div class="mt-2">
              <label class="block text-sm font-medium text-gray-700 mb-3">
                National ID Photo
              </label>

              <!-- Hidden file inputs -->
              <input
                type="file"
                ref="frontFileInput"
                @change="onFileChange($event, 'front')"
                accept="image/*"
                class="hidden"
              />
              <input
                type="file"
                ref="backFileInput"
                @change="onFileChange($event, 'back')"
                accept="image/*"
                class="hidden"
              />

              <!-- Upload buttons for Mobile -->
              <div class="flex flex-col gap-2 mb-3">
                <button
                  type="button"
                  @click="triggerFileInput('front')"
                  class="w-full py-2 px-4 bg-amber-400 text-white rounded-lg hover:bg-amber-600 transition-colors duration-200"
                >
                  Choose Front Image
                </button>
                <button
                  type="button"
                  @click="triggerFileInput('back')"
                  class="w-full py-2 px-4 bg-amber-400 text-white rounded-lg hover:bg-amber-600 transition-colors duration-200"
                >
                  Choose Back Image
                </button>
              </div>

              <!-- File list display for Mobile -->
              <div class="space-y-2">
                <!-- Front file -->
                <div
                  v-if="frontSelectedFile"
                  class="flex justify-between items-center w-full p-3 border-2 border-gray-300 rounded-lg bg-white"
                >
                  <div class="flex items-center gap-3 flex-1 min-w-0">
                    <!-- Image preview -->
                    <img
                      v-if="frontImagePreview"
                      :src="frontImagePreview"
                      alt="Front ID preview"
                      class="w-10 h-10 object-cover rounded border flex-shrink-0"
                    />
                    <div class="min-w-0 flex-1">
                      <div class="text-sm font-medium">Front Side</div>
                      <div class="text-xs text-gray-600 truncate">
                        {{ getDisplayFileName(frontSelectedFile.name) }}
                      </div>
                    </div>
                  </div>
                  <div
                    @click="removeFile('front')"
                    class="cursor-pointer text-red-500 hover:text-red-700 text-lg font-bold ml-2 flex-shrink-0"
                  >
                    ✕
                  </div>
                </div>

                <!-- Back file -->
                <div
                  v-if="backSelectedFile"
                  class="flex justify-between items-center w-full p-3 border-2 border-gray-300 rounded-lg bg-white"
                >
                  <div class="flex items-center gap-3 flex-1 min-w-0">
                    <!-- Image preview -->
                    <img
                      v-if="backImagePreview"
                      :src="backImagePreview"
                      alt="Back ID preview"
                      class="w-10 h-10 object-cover rounded border flex-shrink-0"
                    />
                    <div class="min-w-0 flex-1">
                      <div class="text-sm font-medium">Back Side</div>
                      <div class="text-xs text-gray-600 truncate">
                        {{ getDisplayFileName(backSelectedFile.name) }}
                      </div>
                    </div>
                  </div>
                  <div
                    @click="removeFile('back')"
                    class="cursor-pointer text-red-500 hover:text-red-700 text-lg font-bold ml-2 flex-shrink-0"
                  >
                    ✕
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Submit Buttons for Mobile -->
          <div class="flex flex-col gap-3 mt-6">
            <button
              type="submit"
              :disabled="!isFormValid || isSubmitting"
              :class="[
                'w-full py-3.5 border-none rounded-lg text-base font-medium cursor-pointer transition-colors duration-200',
                !isFormValid || isSubmitting
                  ? 'bg-gray-300 text-gray-500 cursor-not-allowed'
                  : 'bg-green-400 text-white hover:bg-green-500',
              ]"
            >
              {{ isSubmitting ? 'Submitting...' : 'Submit' }}
            </button>
            <button
              type="button"
              @click="handleCancel"
              :disabled="isSubmitting"
              class="w-full py-3.5 bg-red-400 text-white border-none rounded-lg text-base font-medium cursor-pointer transition-colors duration-200 hover:bg-red-500 disabled:bg-gray-300 disabled:text-gray-500 disabled:cursor-not-allowed"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Desktop Layout -->
    <div class="hidden lg:flex justify-center">
      <div
        class="flex max-w-6xl w-full bg-white rounded-xl shadow-xl overflow-hidden"
        :class="accountType === 'seller' ? 'h-auto' : 'h-[600px]'"
      >
        <!-- Left side with image - Responsive sizing -->
        <div :class="accountType === 'seller' ? 'w-1/3' : 'w-2/5'" class="relative flex-shrink-0">
          <img src="@/assets/register-pic.jpg" alt="phones" class="w-full h-full object-cover" />
        </div>

        <!-- Right side with form - Adaptive width -->
        <div
          :class="accountType === 'seller' ? 'w-2/3 p-6' : 'w-3/5 p-10'"
          class="flex items-center justify-center"
        >
          <div class="w-full max-w-lg">
            <h1 class="text-3xl font-semibold text-gray-800 mb-8 text-center">Create an account</h1>

            <!-- Account Type Selector -->
            <div class="flex bg-gray-100 rounded-lg p-1 mb-6">
              <button
                type="button"
                :class="
                  accountType === 'buyer'
                    ? 'flex-1 px-4 py-3 bg-gray-900 text-white rounded-md font-medium transition-all duration-200'
                    : 'flex-1 px-4 py-3 bg-transparent text-gray-600 rounded-md font-medium cursor-pointer transition-all duration-200 hover:text-gray-700'
                "
                @click="setAccountType('buyer')"
              >
                Buyer
              </button>
              <button
                type="button"
                :class="
                  accountType === 'seller'
                    ? 'flex-1 px-4 py-3 bg-gray-900 text-white rounded-md font-medium transition-all duration-200'
                    : 'flex-1 px-4 py-3 bg-transparent text-gray-600 rounded-md font-medium cursor-pointer transition-all duration-200 hover:text-gray-700'
                "
                @click="setAccountType('seller')"
              >
                Seller
              </button>
            </div>

            <!-- Registration Form -->
            <form
              @submit.prevent="handleSubmit"
              :class="accountType === 'seller' ? 'flex flex-col gap-3' : 'flex flex-col gap-4'"
            >
              <!-- Basic Fields for Both Types -->
              <div class="flex gap-3">
                <div class="flex-1">
                  <input
                    type="text"
                    v-model.trim="formData.fullName"
                    placeholder="Full name*"
                    :class="[
                      'w-full px-4 py-3 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
                      formData.fullName.trim() && !validatefullName(formData.fullName)
                        ? 'border-red-500 focus:border-red-500'
                        : 'border-gray-200 focus:border-blue-500',
                    ]"
                    required
                  />
                </div>
                <div class="flex-1">
                  <input
                    type="text"
                    v-model.trim="formData.nickName"
                    placeholder="nickName*"
                    class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
                    required
                  />
                </div>
              </div>

              <div class="flex gap-3">
                <div class="flex-1">
                  <input
                    type="email"
                    v-model.trim="formData.email"
                    placeholder="Email*"
                    :class="[
                      'w-full px-4 py-3 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
                      formData.email.trim() && !validateEmail(formData.email)
                        ? 'border-red-500 focus:border-red-500'
                        : 'border-gray-200 focus:border-blue-500',
                    ]"
                    required
                  />
                </div>
                <div class="flex-1">
                  <div class="relative">
                    <input
                      :type="showPassword ? 'text' : 'password'"
                      v-model.trim="formData.password"
                      placeholder="Password*"
                      :class="[
                        'w-full px-4 py-3 pr-12 border-2 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none',
                        formData.password && !validatePassword(formData.password)
                          ? 'border-red-500 focus:border-red-500'
                          : 'border-gray-200 focus:border-blue-500',
                      ]"
                      required
                    />
                    <button
                      type="button"
                      @click="togglePassword"
                      class="absolute right-3 top-1/2 transform -translate-y-1/2 border-none bg-transparent cursor-pointer text-base"
                    >
                      {{ showPassword ? '𓎱' : '👁' }}
                    </button>
                  </div>
                </div>
              </div>

              <!-- Seller Specific Fields -->
              <div v-if="accountType === 'seller'" class="flex flex-col gap-3 mt-2">
                <div class="flex-1">
                  <input
                    type="tel"
                    v-model.trim="formData.phoneNumber"
                    placeholder="Mobile Number*"
                    class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
                    required
                  />
                </div>
                <div class="flex gap-3">
                  <div class="flex-1">
                    <input
                      type="text"
                      v-model.trim="formData.bankAccount"
                      placeholder="Bank Account No*"
                      class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
                      required
                    />
                  </div>
                  <div class="flex-1">
                    <input
                      type="text"
                      v-model.trim="formData.bankName"
                      placeholder="Bank Name*"
                      class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
                      required
                    />
                  </div>
                </div>

                <div class="flex-1">
                  <input
                    type="text"
                    v-model.trim="formData.idCardNumber"
                    placeholder="National ID Number*"
                    class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm transition-colors duration-200 box-border focus:outline-none focus:border-blue-500"
                    required
                  />
                </div>

                <!-- Card Photo Upload -->
                <div class="mt-2">
                  <label class="block text-sm font-medium text-gray-700 mb-3">
                    National ID Photo
                  </label>

                  <!-- Hidden file inputs -->
                  <input
                    type="file"
                    ref="frontFileInput"
                    @change="onFileChange($event, 'front')"
                    accept="image/*"
                    class="hidden"
                  />
                  <input
                    type="file"
                    ref="backFileInput"
                    @change="onFileChange($event, 'back')"
                    accept="image/*"
                    class="hidden"
                  />

                  <!-- Upload buttons -->
                  <div class="flex gap-3 mb-3">
                    <button
                      type="button"
                      @click="triggerFileInput('front')"
                      class="flex-1 py-2 px-4 bg-amber-400 text-white rounded-lg hover:bg-amber-600 transition-colors duration-200 text-sm"
                    >
                      Choose Front Image
                    </button>
                    <button
                      type="button"
                      @click="triggerFileInput('back')"
                      class="flex-1 py-2 px-4 bg-amber-400 text-white rounded-lg hover:bg-amber-600 transition-colors duration-200 text-sm"
                    >
                      Choose Back Image
                    </button>
                  </div>

                  <!-- File list display -->
                  <div class="space-y-2">
                    <!-- Front file -->
                    <div
                      v-if="frontSelectedFile"
                      class="flex justify-between items-center w-full h-16 border-2 border-gray-300 p-2 rounded-lg bg-white"
                    >
                      <div class="flex items-center gap-2">
                        <!-- Image preview -->
                        <img
                          v-if="frontImagePreview"
                          :src="frontImagePreview"
                          alt="Front ID preview"
                          class="w-10 h-10 object-cover rounded border"
                        />
                        <div>
                          <div class="text-sm font-medium">1. Front Side</div>
                          <div class="text-xs text-gray-600">
                            {{ getDisplayFileName(frontSelectedFile.name) }}
                          </div>
                        </div>
                      </div>
                      <div
                        @click="removeFile('front')"
                        class="cursor-pointer text-red-500 hover:text-red-700 text-lg font-bold"
                      >
                        ✕
                      </div>
                    </div>

                    <!-- Back file -->
                    <div
                      v-if="backSelectedFile"
                      class="flex justify-between items-center w-full h-16 border-2 border-gray-300 p-2 rounded-lg bg-white"
                    >
                      <div class="flex items-center gap-2">
                        <!-- Image preview -->
                        <img
                          v-if="backImagePreview"
                          :src="backImagePreview"
                          alt="Back ID preview"
                          class="w-10 h-10 object-cover rounded border"
                        />
                        <div>
                          <div class="text-sm font-medium">2. Back Side</div>
                          <div class="text-xs text-gray-600">
                            {{ getDisplayFileName(backSelectedFile.name) }}
                          </div>
                        </div>
                      </div>
                      <div
                        @click="removeFile('back')"
                        class="cursor-pointer text-red-500 hover:text-red-700 text-lg font-bold"
                      >
                        ✕
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Submit Button -->
              <div class="flex gap-3 mt-4 mb-5">
                <button
                  type="submit"
                  :disabled="!isFormValid || isSubmitting"
                  :class="[
                    'flex-1 py-3.5 border-none rounded-lg text-base font-medium cursor-pointer transition-colors duration-200',
                    !isFormValid || isSubmitting
                      ? 'bg-gray-300 text-gray-500 cursor-not-allowed'
                      : 'bg-green-400 text-white hover:bg-green-500',
                  ]"
                >
                  {{ isSubmitting ? 'Submitting...' : 'Submit' }}
                </button>
                <button
                  type="button"
                  @click="handleCancel"
                  :disabled="isSubmitting"
                  class="flex-1 py-3.5 bg-red-400 text-white border-none rounded-lg text-base font-medium cursor-pointer transition-colors duration-200 hover:bg-red-500 disabled:bg-gray-300 disabled:text-gray-500 disabled:cursor-not-allowed"
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Custom styles if needed */
</style>
