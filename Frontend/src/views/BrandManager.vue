<script setup>
import BrandForm from '@/components/form/BrandForm.vue'
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <BrandForm :brand-id="route.params.id"></BrandForm>
</template>

<style scoped></style>
