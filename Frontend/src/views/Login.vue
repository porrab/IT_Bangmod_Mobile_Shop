<script setup>
import router from '@/router'
import { useAlertStore } from '@/stores/alertStore'
import { useAuthStore } from '@/stores/authStore'
import { ref, reactive, computed, watch, nextTick } from 'vue'

const alert = useAlertStore()
const auth = useAuthStore()
const showPassword = ref(false)
const loginData = reactive({
  email: '',
  password: '',
})

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const emailValid = computed(() => emailPattern.test(loginData.email.trim()))
const passwordValid = computed(() => loginData.password.length > 0)

const emailLengthValid = computed(() => loginData.email.length <= 50)
const passwordLengthValid = computed(() => loginData.password.length <= 14)

// watch สำหรับแจ้ง alert เฉพาะตอนยาวเกิน
watch(
  () => loginData.email.length,
  (val) => {
    if (val > 50) alert.error('Email must not exceed 50 characters')
  },
)
watch(
  () => loginData.password.length,
  (val) => {
    if (val > 14) alert.error('Password must not exceed 14 characters')
  },
)

function togglePassword() {
  showPassword.value = !showPassword.value
}

async function handleLogin() {
  if (!loginData.email || !loginData.password) {
    alert.warning('Please fill in all fields')
    return
  }
  if (!emailValid.value) {
    alert.error('Invalid email format')
    return
  }

  try {
    const loggedInUser = await auth.login(loginData.email, loginData.password)
    alert.success(
      `Login successful! Welcome, ${auth.user?.nickName || auth.user?.fullName || 'User'} ${loggedInUser?.userType}`,
      5000,
    )
    await nextTick()
    setTimeout(() => {
      if (loggedInUser?.userType === 'SELLER') {
        router.push({ name: 'ListItem' })
      } else {
        router.push({ name: 'GalleryItem' })
      }
    }, 0)
  } catch (error) {
    const msg = error?.message || 'Login failed. Please check your credentials.'
    alert.error(msg)
  }
}

function goToRegister() {
  router.push({ name: 'RegisterForm' })
}
</script>

<template>
  <div class="min-h-screen flex bg-white">
    <!-- Left side -->
    <div
      class="flex-1 relative bg-gradient-to-br from-orange-400 to-orange-600 flex items-center justify-center"
    >
      <div class="absolute inset-0 bg-black bg-opacity-20"></div>
      <img
        src="https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        alt="Business people"
        class="absolute inset-0 w-full h-full object-cover mix-blend-overlay"
      />
      <div class="relative z-10 text-center text-white px-8 max-w-lg">
        <h1 class="text-5xl font-bold mb-4 leading-tight">
          GLOBAL B2B<br />
          PHONE TRADING
        </h1>
        <p class="text-xl font-medium opacity-90">SECURE TRANSACTIONS AND GREAT DEALS</p>
      </div>
    </div>

    <!-- Right side login form -->
    <div class="w-96 flex items-center justify-center bg-white p-8">
      <div class="w-full max-w-sm">
        <div class="mb-8">
          <h2 class="text-2xl font-semibold text-gray-900 mb-2">Sign in</h2>
        </div>

        <form @submit.prevent="handleLogin" class="space-y-4">
          <input
            type="text"
            v-model="loginData.email"
            placeholder="Email address"
            class="w-full px-4 py-3 border border-gray-300 rounded-lg text-sm focus:outline-none focus:border-orange-500 focus:ring-1 focus:ring-orange-500"
            required
          />

          <div class="relative">
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="loginData.password"
              placeholder="Password"
              class="w-full px-4 py-3 pr-12 border border-gray-300 rounded-lg text-sm focus:outline-none focus:border-orange-500 focus:ring-1 focus:ring-orange-500"
              required
            />
            <button
              type="button"
              @click="togglePassword"
              class="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              <svg
                v-if="showPassword"
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.878 9.878L8.464 8.464M19.142 19.142L4.878 4.878"
                />
              </svg>
              <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                />
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.543 7-1.275 4.057-5.065 7-9.543 7-4.477 0-8.268-2.943-9.542-7z"
                />
              </svg>
            </button>
          </div>

          <div class="text-right">
            <a href="#" class="text-sm text-gray-600 hover:text-orange-500 underline"
              >Forgot password?</a
            >
          </div>

          <button
            type="submit"
            :disabled="
              auth.loading ||
              !emailValid ||
              !passwordValid ||
              !emailLengthValid ||
              !passwordLengthValid
            "
            class="hover:cursor-pointer w-full py-3 bg-orange-500 hover:bg-orange-600 text-white font-medium rounded-lg transition-colors duration-200 disabled:bg-gray-400 disabled:cursor-not-allowed"
          >
            Sign In
          </button>

          <div class="text-center mt-6">
            <span class="text-sm text-gray-600">New to PhoneStore.com? </span>
            <a
              @click="goToRegister"
              class="text-sm text-gray-900 underline hover:text-orange-500 hover:cursor-pointer"
              >Create an account</a
            >
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
