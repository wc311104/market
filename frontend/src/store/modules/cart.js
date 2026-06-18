import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  addToCart,
  getCartList,
  updateCartItem,
  deleteCartItem,
  selectAllCart,
  selectCart
} from '../../api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartList = ref([])

  const totalCount = computed(() => {
    return cartList.value.reduce((total, item) => total + (item.quantity || 0), 0)
  })

  const totalPrice = computed(() => {
    return cartList.value.reduce(
      (total, item) => total + (item.subtotal || (item.price || 0) * (item.quantity || 0)),
      0
    )
  })

  const selectedItems = computed(() => {
    return cartList.value.filter(item => item.selected === 1 || item.selected === true)
  })

  const selectedCount = computed(() => {
    return selectedItems.value.reduce((total, item) => total + (item.quantity || 0), 0)
  })

  const selectedPrice = computed(() => {
    return selectedItems.value.reduce(
      (total, item) => total + (item.subtotal || (item.price || 0) * (item.quantity || 0)),
      0
    )
  })

  const isAllSelected = computed(() => {
    if (cartList.value.length === 0) return false
    return cartList.value.every(item => item.selected === 1 || item.selected === true)
  })

  const getCartListAction = async () => {
    try {
      const res = await getCartList()
      // 确保数据包含前端需要的字段
      cartList.value = (res || []).map(item => ({
        ...item,
        name: item.name || item.productName,
        image: item.image || item.productImage,
        spec: item.spec || item.skuSpecs,
        price: item.price,
        quantity: item.quantity
      }))
      return res
    } catch (error) {
      throw error
    }
  }

  const addToCartAction = async (data) => {
    try {
      const res = await addToCart(data)
      await getCartListAction()
      return res
    } catch (error) {
      throw error
    }
  }

  const updateCartItemAction = async (id, quantity) => {
    try {
      const res = await updateCartItem({ id, quantity })
      const item = cartList.value.find(item => item.id === id)
      if (item) {
        item.quantity = quantity
        item.subtotal = (item.price || 0) * quantity
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const toggleSelectAction = async (id) => {
    const item = cartList.value.find(item => item.id === id)
    if (item) {
      const newSelected = item.selected === 1 || item.selected === true ? 0 : 1
      try {
        await selectCart([id], newSelected)
        item.selected = newSelected
      } catch (error) {
        throw error
      }
    }
  }

  const toggleSelectAllAction = async (selected) => {
    const newSelected = selected ? 1 : 0
    try {
      await selectAllCart(newSelected)
      cartList.value.forEach(item => {
        item.selected = newSelected
      })
    } catch (error) {
      throw error
    }
  }

  const deleteCartItemAction = async (ids) => {
    try {
      const res = await deleteCartItem(Array.isArray(ids) ? ids : [ids])
      if (Array.isArray(ids)) {
        cartList.value = cartList.value.filter(item => !ids.includes(item.id))
      } else {
        cartList.value = cartList.value.filter(item => item.id !== ids)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const deleteSelectedAction = async () => {
    const selectedIds = selectedItems.value.map(item => item.id)
    if (selectedIds.length > 0) {
      await deleteCartItemAction(selectedIds)
    }
  }

  const clearCart = () => {
    cartList.value = []
  }

  return {
    cartList,
    totalCount,
    totalPrice,
    selectedItems,
    selectedCount,
    selectedPrice,
    isAllSelected,
    getCartListAction,
    addToCartAction,
    updateCartItemAction,
    toggleSelectAction,
    toggleSelectAllAction,
    deleteCartItemAction,
    deleteSelectedAction,
    clearCart
  }
}, {
  persist: {
    key: 'mall-cart',
    storage: localStorage,
    paths: ['cartList']
  }
})
