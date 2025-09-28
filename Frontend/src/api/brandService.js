import { getItems, getItemById, deleteItemById, addItem, editItem } from '@/libs/fetchUtils'
import { BRANDS_API_V1, BRANDS_API_V2 } from './endpoints'

export const fetchAllBrandsV1 = () => getItems(BRANDS_API_V1)

export const fetchAllBrandsV2 = () => getItems(BRANDS_API_V2)

export const fetchBrandById = (id) => getItemById(BRANDS_API_V1, id)

export const createBrand = (newBrand) => addItem(BRANDS_API_V1, newBrand)

export const updateBrand = (id, brandToUpdate) => editItem(BRANDS_API_V1, id, brandToUpdate)

export const removeBrand = (id) => deleteItemById(BRANDS_API_V1, id)
