<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { RouterLink } from 'vue-router'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAuthStore } from '@/stores/authStore'
import { useAlertStore } from '@/stores/alertStore'

const router = useRouter()
const saleItemStore = useSaleItemStore()
const isMenuOpen = ref(false)
const auth = useAuthStore()
const alert = useAlertStore()

const hasUser = computed(() => {
  return auth.user
})

const searchKeyWord = ref(saleItemStore.searchKeyWord || '')
function toggleMenu() {
  isMenuOpen.value = !isMenuOpen.value
}

function doSearch() {
  saleItemStore.setSearchKeyWord(searchKeyWord.value)
}

function clearAllFilters() {
  searchKeyWord.value = ''
  saleItemStore.setSearchKeyWord('')
}

function handleLogout() {
  auth.logout()
  router.push({ name: 'Login' })
  alert.success('Logout successfully')
}
</script>

<template>
  <div>
    <nav class="bg-gray-700 text-[#F5F5DC] px-6 py-3 flex items-center justify-between shadow-md">
      <!-- Logo -->
      <div class="text-2xl font-bold tracking-wide">
        <RouterLink :to="{ name: 'home' }">ITB MShop</RouterLink>
      </div>

      <!-- Desktop Menu -->
      <ul class="hidden md:flex md:ml-5 items-center gap-6 text-sm font-medium">
        <!-- <li class="hover:text-amber-500 cursor-pointer">Home</li> -->
        <li class="dropdown dropdown-hover group relative">
          <div tabindex="0" role="button" class="cursor-pointer flex items-center">
            <span class="group-hover:text-amber-500">Shop</span>
            <svg
              class="inline w-4 h-4 ml-1 group-hover:fill-amber-500"
              fill="currentColor"
              viewBox="0 0 20 20"
            >
              <path d="M5.25 7.5L10 12.25L14.75 7.5H5.25Z" />
            </svg>
          </div>
          <ul
            class="dropdown-content menu bg-neutral text-neutral-content rounded-box z-10 w-52 p-2 shadow-sm"
          >
            <li>
              <p @click="router.push({ name: 'ListItem' })" class="hover:text-amber-500">Item 1</p>
            </li>
            <li><a class="hover:text-amber-500">Item 2</a></li>
          </ul>
        </li>
      </ul>

      <!-- Search Bar (Desktop Only) -->
      <div class="flex-1 max-w-lg mx-6 hidden md:flex">
        <div class="relative w-full">
          <input
            v-model="searchKeyWord"
            type="text"
            placeholder="Search..."
            class="itbms-search-text w-full pl-5 pr-10 py-2 rounded-full bg-white text-gray-700 placeholder-gray-400 shadow-sm focus:outline-none"
            @keyup.enter="doSearch"
          />
          <svg
            v-if="searchKeyWord"
            xmlns="http://www.w3.org/2000/svg"
            height="24px"
            viewBox="0 -960 960 960"
            width="24px"
            fill="#EA3323"
            class="itbms-search-clear-button absolute right-9 top-2.5 w-5 h-5"
            @click="clearAllFilters"
          >
            <path
              d="m256-200-56-56 224-224-224-224 56-56 224 224 224-224 56 56-224 224 224 224-56 56-224-224-224 224Z"
            />
          </svg>
          <svg
            class="absolute right-3 top-2.5 w-5 h-5 text-gray-500"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
            @click="doSearch"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 1116.65 6.65a7.5 7.5 0 010 10.6z"
            />
          </svg>
        </div>
      </div>

      <!-- Icons -->
      <div class="flex items-center gap-4 text-sm">
        <div v-show="hasUser" class="relative cursor-pointer hover:text-amber-400">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-1.5 7h11L17 13"
            />
          </svg>
          <span
            class="absolute -top-1 -right-2 bg-amber-600 text-white text-xs w-4 h-4 rounded-full flex items-center justify-center"
            >1</span
          >
        </div>

        <div v-show="!hasUser" class="cursor-pointer md:flex items-center gap-1 hidden">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M5.121 17.804A13.937 13.937 0 0112 15c2.486 0 4.847.642 6.879 1.804M15 10a3 3 0 11-6 0 3 3 0 016 0z"
            />
          </svg>
          <RouterLink :to="{ name: 'Login' }">
            <span class="itbms-register-button text-amber-400 font-semibold hover:text-blue-300"
              >Login</span
            >
          </RouterLink>
          <span class="text-amber-400 font-semibold"> | </span>
          <RouterLink :to="{ name: 'RegisterForm' }">
            <span class="text-amber-400 font-semibold hover:text-blue-300">Register</span>
          </RouterLink>
        </div>
        <div v-show="hasUser" class="flex gap-3">
          <span @click="handleLogout()" class="text-blue-300 font-bold hover:cursor-pointer"
            >Logout</span
          >
          <RouterLink :to="{ name: 'Profile' }">
            <span>{{ auth.user?.nickName || 'user' }}</span>
          </RouterLink>
        </div>

        <!-- Burger Button (Mobile) -->
        <div class="md:hidden">
          <button @click="toggleMenu">
            <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M4 6h16M4 12h16M4 18h16"
              />
            </svg>
          </button>
        </div>
      </div>
    </nav>

    <!-- Mobile Menu (slide down) -->
    <div v-if="isMenuOpen" class="md:hidden bg-gray-700 text-[#F5F5DC] px-6 py-3">
      <ul class="flex flex-col gap-4 text-sm font-medium">
        <li class="hover:text-amber-500 cursor-pointer">Home</li>
        <li class="hover:text-amber-500 cursor-pointer">Shop</li>
        <li class="hover:text-amber-500 cursor-pointer">Cart</li>
        <li class="hover:text-amber-500 cursor-pointer">Login</li>
        <li class="hover:text-amber-500 cursor-pointer">Register</li>
      </ul>
    </div>
  </div>
</template>

<style scoped></style>
