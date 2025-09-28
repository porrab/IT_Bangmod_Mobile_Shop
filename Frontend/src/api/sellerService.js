import { postData, getItems, getItemById } from '@/libs/fetchUtils'
import { SELLER_API_V2 } from './endpoints'

/**
 * Create a sale item for a seller
 * @param {string|number} sellerId - ID of the seller
 * @param {FormData} formData - FormData containing sale item info
 */
export const createSellerSaleItem = (sellerId, formData) => {
  if (!sellerId) throw new Error('Seller ID is required')
  if (!(formData instanceof FormData)) throw new Error('formData must be a FormData object')

  return postData(`${SELLER_API_V2}/${sellerId}/sale-items`, formData)
}

import { useSaleItemStore } from '@/stores/saleItemStore'

export const getSellerSaleItems = (sellerId) => {
  if (!sellerId) throw new Error('Seller ID is required')

  const store = useSaleItemStore()

  const page = store.page ?? 0
  const size = store.size ?? 10
  const sortField = store.sortField ?? 'createdOn'
  const sortDirection = store.sortDirection ?? 'asc'
  console.log(page, size, sortField, sortDirection)
  const params = new URLSearchParams({
    page: page,
    size,
    sortField,
    sortDirection,
  })

  return getItems(`${SELLER_API_V2}/${sellerId}/sale-items?${params.toString()}`)
}

export const getSaleItemById = (saleItemId) => {
  if (!saleItemId) throw new Error('Sale item ID is required')
  return getItemById(`${SELLER_API_V2}/sale-items/${saleItemId}`)
}
