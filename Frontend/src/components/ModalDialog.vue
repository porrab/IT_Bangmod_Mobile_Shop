<script setup>
defineProps({
  show: { type: Boolean, required: true },
  title: { type: String, default: 'Confirmation' },
  message: { type: String, default: '' },
  showConfirmButton: { type: Boolean, default: true },
  confirmText: { type: String, default: 'Confirm' },
  cancelText: { type: String, default: 'Cancel' },
})

const emit = defineEmits(['confirm', 'cancel'])
</script>

<template>
  <div
    v-if="show"
    class="fixed inset-0 z-[999] flex items-center justify-center bg-opacity-60 backdrop-blur-sm p-4"
  >
    <div class="bg-white p-6 rounded-lg shadow-xl w-full max-w-md" @click.stop>
      <h3 class="text-lg font-bold text-center mb-2">{{ title }}</h3>

      <div class="itbms-message text-center text-gray-700 mb-6">
        <slot>
          <p>{{ message }}</p>
        </slot>
      </div>

      <div class="flex justify-center gap-4">
        <button @click="emit('cancel')" class="itbms-cancel-button btn btn-outline">
          {{ cancelText }}
        </button>
        <button
          v-if="showConfirmButton"
          @click="emit('confirm')"
          class="itbms-confirm-button btn btn-error"
        >
          {{ confirmText }}
        </button>
      </div>
    </div>
  </div>
</template>
