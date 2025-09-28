<script setup>
import Nav from '@/components/Nav.vue'
import { useSaleItemStore } from '@/stores/saleItemStore'
import { useAlertStore } from '@/stores/alertStore'
import Action from './components/Action.vue'
const alertStore = useAlertStore()
</script>

<template>
  <div>
    <Nav></Nav>
    <Action
      v-if="alertStore.isVisible"
      :message="alertStore.message"
      :type="alertStore.type"
    ></Action>
    <RouterView></RouterView>
  </div>
</template>

<style scoped></style>
