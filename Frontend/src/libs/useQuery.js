import { ref, watch } from 'vue'

export function useQuery({ queryKey, queryFn, enabled = true }) {
  const data = ref(null)
  const isLoading = ref(false)
  const isError = ref(false)
  const error = ref(null)

  async function fetchData() {
    // Check if enabled is reactive or static
    const isEnabled = typeof enabled === 'object' && 'value' in enabled ? enabled.value : enabled
    if (!isEnabled) return

    isLoading.value = true
    isError.value = false
    error.value = null

    try {
      console.log('Fetching data for key:', JSON.stringify(queryKey))
      data.value = await queryFn()
    } catch (err) {
      console.error('Query error:', err)
      isError.value = true
      error.value = err
    } finally {
      isLoading.value = false
    }
  }

  // Support reactive enabled
  if (typeof enabled === 'object' && 'value' in enabled) {
    // It's a ref/computed
    watch(
      enabled,
      (newEnabled) => {
        if (newEnabled) {
          fetchData()
        } else {
          // Reset data when disabled
          data.value = null
          isLoading.value = false
          isError.value = false
          error.value = null
        }
      },
      { immediate: true },
    )
  } else if (enabled) {
    // It's a static boolean
    fetchData()
  }

  const refetch = () => {
    fetchData()
  }

  return { data, isLoading, isError, error, refetch }
}
