import { ref } from 'vue'

export function useMutation({ mutationFn, onSuccess, onError }) {
  const isLoading = ref(false)
  const isError = ref(false)
  const error = ref(null)

  const mutate = async (variables) => {
    isLoading.value = true
    isError.value = false
    error.value = null
    try {
      const result = await mutationFn(variables)
      if (onSuccess) onSuccess(result)
      return result
    } catch (err) {
      console.error(err)
      isError.value = true
      error.value = err
      if (onError) onError(err)
    } finally {
      isLoading.value = false
    }
  }

  return {
    mutate,
    isLoading,
    isError,
    error,
  }
}
