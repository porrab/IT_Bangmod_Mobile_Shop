<script setup>
import SaleItemForm from '@/components/form/SaleItemForm.vue'
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
  <SaleItemForm :saleItemId="route.params.id"></SaleItemForm>
</template>

<style scoped></style>
