import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useAlertStore = defineStore('alert', () => {
  const isVisible = ref(false)
  const message = ref('')
  const type = ref('info')
  let alertTimeout = null

  function show(newMessage, newType = 'info', duration = 3000) {
    // if (alertTimeout) {
    //   clearTimeout(alertTimeout)
    //   alertTimeout = null
    // }
    alertTimeout = null

    message.value = newMessage
    type.value = newType
    isVisible.value = true

    if (duration > 0 && duration !== Infinity) {
      alertTimeout = setTimeout(() => {
        hide()
      }, duration)
    }
  }

  function hide() {
    isVisible.value = false
    message.value = ''
    type.value = 'info'

    if (alertTimeout) {
      clearTimeout(alertTimeout)
      alertTimeout = null
    }
  }

  function success(msg, duration = 3000) {
    show(msg, 'success', duration)
  }

  function error(msg, duration = 5000) {
    show(msg, 'error', duration)
  }

  function warning(msg, duration = 4000) {
    show(msg, 'warning', duration)
  }

  function info(msg, duration = 3000) {
    show(msg, 'info', duration)
  }

  return {
    // State
    isVisible,
    message,
    type,
    // Actions
    show,
    hide,
    success,
    error,
    warning,
    info,
  }
})
