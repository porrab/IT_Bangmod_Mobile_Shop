import {
  getItems,
  getItemById,
  deleteItemById,
  addItem,
  editItem,
  postData,
  putData,
} from '@/libs/fetchUtils'
import { SALE_ITEMS_API_V1, SALE_ITEMS_API_V2 } from './endpoints'

// V1 (JSON only)
export const fetchAllSaleItems = () => getItems(SALE_ITEMS_API_V1)
export const fetchSaleItemById = (id) => getItemById(SALE_ITEMS_API_V1, id)
export const createSaleItem = (newItem) => addItem(SALE_ITEMS_API_V1, newItem)
export const updateSaleItem = (id, itemToUpdate) => editItem(SALE_ITEMS_API_V1, id, itemToUpdate)
export const removeSaleItem = (id) => deleteItemById(SALE_ITEMS_API_V1, id)

// V2 (FormData + files)
export const fetchSaleItemByIdv2 = (id) => getItemById(`${SALE_ITEMS_API_V2}/${id}`)

export const createSaleItemv2 = (formData) => {
  return postData(SALE_ITEMS_API_V2, formData)
}

export const updateSaleItemv2 = (id, formData) => {
  return putData(`${SALE_ITEMS_API_V2}/${id}`, formData)
}

export const removeSaleItemImage = (id) => deleteItemById(SALE_ITEMS_API_V2, id)

// Optional: paginated
export const fetchPaginatedSaleItems = (params) => {
  const queryParam = new URLSearchParams(params).toString()
  return getItems(`${SALE_ITEMS_API_V2}?${queryParam}`)
}
