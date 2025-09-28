<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { verifyEmail } from '@/api/userService'
import { useAlertStore } from '@/stores/alertStore'
import { useAuthStore } from '@/stores/authStore'

const route = useRoute()
const router = useRouter()
const alert = useAlertStore()
const auth = useAuthStore()

const status = ref('loading') // 'loading' | 'success' | 'error'
const message = ref('Validating your verification link...')

onMounted(async () => {
  const token = route.query.token
  if (!token) {
    status.value = 'error'
    message.value = 'Missing verification token.'
    return
  }

  try {
    await auth.verifyEmail(token)
    status.value = 'success'
    message.value = 'Your account has been successfully activated! Redirecting to login...'

    setTimeout(() => {
      router.push({ name: 'Login', query: { verified: 'true' } })
    }, 3000)

  } catch (e) {
    console.error(e)
    status.value = 'error'
    message.value = 'An error occurred, or the verification link has expired.'
    alert.error(message.value)
  }
})
</script>

<template>
  <div class="container mx-auto max-w-2xl px-4 py-12">
    <div class="bg-white rounded-2xl shadow p-8 text-center">
      <h1 class="text-2xl font-semibold mb-4">Email Verification</h1>
      <div v-if="status === 'loading'" class="animate-pulse">
        Validating your verification link...
      </div>
      <div v-else-if="status === 'success'" class="text-green-600 font-medium">{{ message }}</div>
      <div v-else class="text-red-600 font-medium">{{ message }}</div>

      <div class="mt-8 flex justify-center gap-3">
        <button
          class="px-4 py-2 rounded-xl shadow bg-gray-800 text-white"
          @click="router.push({ name: 'Login' })"
        >
          Go to Login
        </button>
        <button
          class="px-4 py-2 rounded-xl shadow bg-amber-500 text-white"
          @click="router.push({ name: 'SaleItems' })"
        >
          Browse Sale Items
        </button>
      </div>
    </div>
  </div>
</template>
