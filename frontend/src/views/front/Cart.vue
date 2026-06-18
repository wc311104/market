<template>
  <div class="cart">
    <div class="container">
      <h1 class="page-title">
        <el-icon><ShoppingCart /></el-icon>
        我的购物车
      </h1>
      
      <div class="cart-content" v-loading="loading">
        <template v-if="cartStore.cartList.length > 0">
          <div class="cart-header">
            <div class="select-all">
              <el-checkbox 
                :model-value="isAllSelected" 
                @change="cartStore.toggleSelectAll"
              >
                全选
              </el-checkbox>
            </div>
            <div class="header-info">
              <span class="col-product">商品信息</span>
              <span class="col-price">单价</span>
              <span class="col-quantity">数量</span>
              <span class="col-subtotal">小计</span>
              <span class="col-action">操作</span>
            </div>
          </div>

          <div class="cart-items">
            <div 
              v-for="item in cartStore.cartList" 
              :key="item.id" 
              class="cart-item"
              :class="{ selected: item.selected }"
            >
              <div class="item-select">
                <el-checkbox v-model="item.selected" @change="cartStore.toggleSelect(item.id)" />
              </div>
              <div class="item-product" @click="$router.push(`/product/${item.productId}`)">
                <img :src="item.productImage || defaultProductImage" :alt="item.productName" class="product-image" />
                <div class="product-info">
                  <p class="product-name">{{ item.productName }}</p>
                  <div class="product-spec" v-if="item.skuSpecs">
                    <el-tag size="small" type="info">{{ item.skuSpecs }}</el-tag>
                  </div>
                </div>
              </div>
              <div class="item-price">
                <span class="price">¥{{ item.price }}</span>
                <span class="original-price" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
              </div>
              <div class="item-quantity">
                <el-input-number 
                  v-model="item.quantity" 
                  :min="1" 
                  :max="item.stock"
                  size="small"
                  @change="handleQuantityChange(item.id, item.quantity)"
                />
              </div>
              <div class="item-subtotal">
                <span class="subtotal">¥{{ (item.subtotal || item.price * item.quantity).toFixed(2) }}</span>
              </div>
              <div class="item-action">
                <el-button type="danger" text @click="handleDelete(item.id)">删除</el-button>
              </div>
            </div>
          </div>

          <div class="cart-footer">
            <div class="footer-left">
              <el-button type="text" @click="handleDeleteSelected" class="delete-btn">
                删除选中
              </el-button>
              <el-button type="text" @click="handleClearCart" class="clear-btn">
                清空购物车
              </el-button>
            </div>
            <div class="footer-right">
              <div class="cart-summary">
                <div class="summary-item">
                  <span>已选商品：</span>
                  <strong>{{ cartStore.selectedCount }}</strong>
                  <span>件</span>
                </div>
                <div class="summary-item">
                  <span>商品总价：</span>
                  <strong class="total-price">¥{{ cartStore.selectedPrice.toFixed(2) }}</strong>
                </div>
                <div class="summary-item discount" v-if="discount > 0">
                  <span>优惠：</span>
                  <strong class="discount-price">-¥{{ discount.toFixed(2) }}</strong>
                </div>
                <div class="summary-item total">
                  <span>应付金额：</span>
                  <strong class="final-price">¥{{ finalPrice.toFixed(2) }}</strong>
                </div>
              </div>
              <el-button 
                type="primary" 
                size="large" 
                class="checkout-btn"
                :disabled="cartStore.selectedCount === 0" 
                @click="handleCheckout"
              >
                去结算 ({{ cartStore.selectedCount }})
              </el-button>
            </div>
          </div>
        </template>
        <el-empty v-else description="购物车空空如也">
          <template #image>
            <el-icon :size="100" color="#dcdfe6"><ShoppingCart /></el-icon>
          </template>
          <el-button type="primary" size="large" @click="$router.push('/products')">
            去逛逛
          </el-button>
        </el-empty>
      </div>

      <div class="cart-recommend" v-if="cartStore.cartList.length > 0">
        <h3 class="recommend-title">
          <el-icon><Star /></el-icon>
          猜你喜欢
        </h3>
        <div class="recommend-grid">
          <div 
            v-for="product in recommendProducts" 
            :key="product.id" 
            class="recommend-item"
            @click="$router.push(`/product/${product.id}`)"
          >
            <img :src="product.mainImage || defaultProductImage" :alt="product.name" />
            <p class="name">{{ product.name }}</p>
            <p class="price">¥{{ product.price }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../../store/modules/cart'
import { getProductList } from '../../api/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart, Star } from '@element-plus/icons-vue'

const router = useRouter()
const cartStore = useCartStore()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'
const loading = ref(false)
const recommendProducts = ref([])

const isAllSelected = computed(() => {
  return cartStore.cartList.length > 0 && cartStore.cartList.every(item => item.selected)
})

const discount = computed(() => {
  const total = cartStore.selectedPrice
  if (total >= 500) return 50
  if (total >= 300) return 20
  if (total >= 100) return 5
  return 0
})

const finalPrice = computed(() => {
  return Math.max(0, cartStore.selectedPrice - discount.value)
})

const loadCart = async () => {
  loading.value = true
  try {
    await cartStore.getCartListAction()
  } catch (error) {
    console.error('加载购物车失败:', error)
  } finally {
    loading.value = false
  }
}

const loadRecommend = async () => {
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 6 })
    recommendProducts.value = res.list || []
  } catch (error) {
    console.error('加载推荐商品失败:', error)
  }
}

const handleQuantityChange = async (id, quantity) => {
  try {
    await cartStore.updateCartItemAction(id, quantity)
  } catch (error) {
    ElMessage.error('更新数量失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.deleteCartItemAction(id)
    ElMessage.success('删除成功')
  } catch {
  }
}

const handleDeleteSelected = async () => {
  if (cartStore.selectedItems.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  try {
    await ElMessageBox.confirm('确定要删除选中的商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    for (const item of cartStore.selectedItems) {
      await cartStore.deleteCartItemAction(item.id)
    }
    ElMessage.success('删除成功')
  } catch {
  }
}

const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    cartStore.clearCart()
    ElMessage.success('清空成功')
  } catch {
  }
}

const handleCheckout = () => {
  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  router.push('/order?action=confirm')
}

onMounted(() => {
  loadCart()
  loadRecommend()
})
</script>

<style scoped>
.cart {
  padding: 20px 0 40px;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.cart-content {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.cart-header {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.select-all {
  width: 60px;
}

.header-info {
  flex: 1;
  display: grid;
  grid-template-columns: 3fr 1fr 1fr 1fr 1fr;
  text-align: center;
  font-size: 14px;
  color: #666;
}

.col-product {
  text-align: left;
  padding-left: 20px;
}

.cart-items {
  margin-bottom: 20px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.cart-item:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.cart-item.selected {
  background: #f0f9ff;
  border-color: #409EFF;
}

.item-select {
  width: 40px;
  flex-shrink: 0;
}

.item-product {
  display: flex;
  gap: 15px;
  flex: 3;
  cursor: pointer;
  min-width: 0;
}

.product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 12px;
  color: #999;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-spec {
  margin-top: 5px;
}

.item-price {
  flex: 1;
  text-align: center;
}

.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.original-price {
  display: block;
  color: #999;
  font-size: 12px;
  text-decoration: line-through;
  margin-top: 3px;
}

.item-quantity {
  flex: 1;
  text-align: center;
}

.item-subtotal {
  flex: 1;
  text-align: center;
}

.subtotal {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.item-action {
  flex: 1;
  text-align: center;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.footer-left {
  display: flex;
  gap: 15px;
}

.delete-btn,
.clear-btn {
  color: #999;
}

.delete-btn:hover,
.clear-btn:hover {
  color: #f56c6c;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.cart-summary {
  text-align: right;
}

.summary-item {
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}

.summary-item strong {
  color: #333;
  font-size: 16px;
  margin: 0 5px;
}

.summary-item.discount strong {
  color: #67C23A;
}

.summary-item.total {
  font-size: 16px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.total-price {
  font-size: 20px !important;
  color: #333;
}

.final-price {
  font-size: 28px !important;
  color: #f56c6c;
}

.checkout-btn {
  min-width: 160px;
  height: 50px;
  font-size: 18px;
}

.cart-recommend {
  margin-top: 40px;
  background: #fff;
  border-radius: 8px;
  padding: 25px;
}

.recommend-title {
  font-size: 18px;
  color: #333;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
}

.recommend-item {
  cursor: pointer;
  transition: transform 0.3s;
}

.recommend-item:hover {
  transform: translateY(-3px);
}

.recommend-item img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 8px;
}

.recommend-item .name {
  font-size: 12px;
  color: #333;
  margin: 0 0 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recommend-item .price {
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
  margin: 0;
}

@media (max-width: 768px) {
  .header-info {
    display: none;
  }
  
  .cart-item {
    flex-wrap: wrap;
    gap: 15px;
  }
  
  .item-product {
    flex: 1;
    min-width: 200px;
  }
  
  .item-price,
  .item-quantity,
  .item-subtotal,
  .item-action {
    flex: 1 1 100px;
  }
  
  .cart-footer {
    flex-direction: column;
    gap: 20px;
  }
  
  .footer-right {
    flex-direction: column;
    gap: 15px;
  }
  
  .recommend-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
