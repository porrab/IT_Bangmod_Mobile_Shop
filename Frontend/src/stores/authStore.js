import { defineStore } from 'pinia'
import {
  createUser as registerApi,
  login as loginApi,
  verifyEmail as verifyEmailApi,
} from '@/api/userService'
import { useRouter } from 'vue-router'
import { ref, watch } from 'vue'
import { useSaleItemStore } from './saleItemStore'

export const useAuthStore = defineStore('auth', () => {
  const router = useRouter()
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const loading = ref(false)
  const error = ref(null)
  const saleItemStore = useSaleItemStore()

  // Watch user changes to persist in localStorage
  watch(user, (val) => {
    if (val) {
      localStorage.setItem('user', JSON.stringify(val))
    } else {
      localStorage.removeItem('user')
    }
  })

  async function register(formData) {
    loading.value = true
    error.value = null
    try {
      return await registerApi(formData)
    } catch (err) {
      error.value = err.message
      throw err
    } finally {
      loading.value = false
    }
  }

  async function login(email, password) {
    loading.value = true
    error.value = null
    try {
      const data = await loginApi(email, password)
      const loggedInUser = data.userResponseDto || data.user
      user.value = data.userResponseDto || data.user
      if (loggedInUser) {
        saleItemStore.setDefaultViewForRole(loggedInUser.userType)
      }
      const token = data.access_token
      if (token) {
        localStorage.setItem('token', token)
        console.log('Token saved:', token)
      } else {
        console.warn('No token received from login!')
      }
      console.log('Login response:', data)
      return loggedInUser
    } catch (err) {
      error.value = err.message || err
      throw err
    } finally {
      loading.value = false
    }
  }

  async function verifyEmail(token) {
    loading.value = true
    error.value = null
    try {
      return await verifyEmailApi(token)
    } catch (err) {
      error.value = err.message || err
      throw err
    } finally {
      loading.value = false
    }
  }

  async function logout() {
    try {
      await fetch(`${AUTH_API}/logout`, {
        method: 'POST',
        headers: getAuthHeader(),
        credentials: 'include',
      })
    } catch (error) {
      console.error('Logout API call failed, but logging out client-side anyway.', error)
    } finally {
      user.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      saleItemStore.setDefaultViewForRole('BUYER')
    }
  }

  return {
    user,
    loading,
    error,
    register,
    login,
    verifyEmail,
    logout,
  }
})
