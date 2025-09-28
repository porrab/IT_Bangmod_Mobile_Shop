import { defineStore } from 'pinia'

export const useSaleItemStore = defineStore('saleItem', {
  state: () => ({
    lastAction: null,
    listOrGallery: localStorage.getItem('itbms-listOrGalleryView') || 'gallery',

    page: parseInt(localStorage.getItem('itbms-saleItemPage')) || 0,
    size: parseInt(localStorage.getItem('itbms-saleItemSize')) || 10,

    filterBrands: JSON.parse(localStorage.getItem('itbms-saleItemFilterBrands')) || [],
    filterStorages: JSON.parse(localStorage.getItem('itbms-saleItemFilterStorages')) || [],
    filterPriceLower: parseInt(localStorage.getItem('itbms-saleItemFilterPriceLower')) || 0,
    filterPriceUpper: parseInt(localStorage.getItem('itbms-saleItemFilterPriceUpper')) || 999999999,

    searchKeyWord: localStorage.getItem('itbms-saleItemSearchKeyWord') || '',

    sortField: localStorage.getItem('itbms-saleItemSortField') || 'createdOn',
    sortDirection: localStorage.getItem('itbms-saleItemSortDirection') || 'asc',
  }),

  actions: {
    /** Last Action */
    setLastAction(action) {
      this.lastAction = action
    },
    clearLastAction() {
      this.lastAction = null
    },

    setDefaultViewForRole(userType) {
      if (userType === 'SELLER') {
        this.listOrGallery = 'list'
        localStorage.setItem('itbms-view', 'list')
      } else {
        this.listOrGallery = 'gallery'
        localStorage.setItem('itbms-view', 'gallery')
      }
    },

    /** View Type */
    setListOrGalleryView(viewType) {
      if (['list', 'gallery'].includes(viewType)) {
        this.listOrGallery = viewType
        localStorage.setItem('itbms-listOrGalleryView', viewType)
      }
    },

    /** Pagination */
    setPage(pageNumber) {
      this.page = pageNumber
      localStorage.setItem('itbms-saleItemPage', pageNumber.toString())
    },
    setSize(pageSize) {
      this.size = pageSize
      localStorage.setItem('itbms-saleItemSize', pageSize.toString())
      this.setPage(0)
    },

    /** Brand Filters */
    setFilterBrands(brandsArray) {
      this.filterBrands = brandsArray
      localStorage.setItem('itbms-saleItemFilterBrands', JSON.stringify(brandsArray))
      this.setPage(0)
    },
    addFilterBrand(brandName) {
      if (!this.filterBrands.includes(brandName)) {
        const newFilterBrands = [...this.filterBrands, brandName]
        this.setFilterBrands(newFilterBrands)
      }
    },
    removeFilterBrand(brandName) {
      const newFilterBrands = this.filterBrands.filter((b) => b !== brandName)
      this.setFilterBrands(newFilterBrands)
    },
    clearAllFilterBrands() {
      this.setFilterBrands([])
    },
    /** Price Filter */
    setFilterPrice(lower, upper) {
      this.filterPriceLower = lower
      this.filterPriceUpper = upper
      localStorage.setItem('itbms-saleItemFilterPriceLower', JSON.stringify(lower))
      localStorage.setItem('itbms-saleItemFilterPriceUpper', JSON.stringify(upper))
      this.setPage(0)
    },
    clearFilterPrice() {
      this.setFilterPrice(0, 999999999)
    },

    /** Storage Filter */
    setFilterStorages(storages) {
      this.filterStorages = storages
      localStorage.setItem('itbms-saleItemFilterStorages', JSON.stringify(storages))
      this.setPage(0)
    },
    addFilterStorage(storageSize) {
      if (!this.filterStorages.includes(storageSize)) {
        const newStorages = [...this.filterStorages, storageSize]
        this.setFilterStorages(newStorages)
      }
    },
    removeFilterStorage(storageSize) {
      const newStorages = this.filterStorages.filter((s) => s !== storageSize)
      this.setFilterStorages(newStorages)
    },
    clearFilterStorages() {
      this.setFilterStorages([])
    },

    /** Sort Options */
    setSortOptions(field, direction) {
      this.sortField = field
      this.sortDirection = direction
      localStorage.setItem('itbms-saleItemSortField', field)
      localStorage.setItem('itbms-saleItemSortDirection', direction)
      this.setPage(0)
    },

    /* Search Text*/
    setSearchKeyWord(text) {
      this.searchKeyWord = text
      localStorage.setItem('itbms-saleItemSearchKeyWord', text)
      this.setPage(0)
    },

    /** Reset All Filters */
    resetAllFilters() {
      this.clearAllFilterBrands()
      this.clearFilterPrice()
      this.clearFilterStorages()
      this.setSortOptions('createdOn', 'asc')
    },
  },
})
