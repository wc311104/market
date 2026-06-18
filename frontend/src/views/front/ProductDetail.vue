<template>
  <div class="product-detail" v-loading="loading">
    <!-- 商品不存在提示 -->
    <div class="container" v-if="!loading && !product">
      <el-result icon="warning" title="商品不存在" sub-title="该商品可能已下架或不存在，请返回商品列表浏览其他商品">
        <template #extra>
          <el-button type="primary" @click="$router.push('/products')">返回商品列表</el-button>
          <el-button @click="$router.push('/')">返回首页</el-button>
        </template>
      </el-result>
    </div>

    <div class="container" v-if="product">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/products' }">商品列表</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="product-content">
        <div class="product-gallery">
          <el-carousel :interval="4000" height="400px" class="main-image">
            <el-carousel-item v-for="(img, index) in productImages" :key="index">
              <img :src="img" :alt="product.value?.name || '商品图片'" @error="e => e.target.src = defaultProductImage" />
            </el-carousel-item>
          </el-carousel>
          <div class="thumbnail-list">
            <div 
              v-for="(img, index) in productImages" 
              :key="index"
              class="thumbnail"
              :class="{ active: activeThumb === index }"
              @click="activeThumb = index"
            >
              <img :src="img" :alt="`缩略图${index + 1}`" @error="e => e.target.src = defaultProductImage" />
            </div>
          </div>
        </div>

        <div class="product-info">
          <div class="product-header">
            <h1 class="product-name">{{ product.name }}</h1>
            <div class="product-tags">
              <el-tag type="danger" v-if="product.isHot">热卖</el-tag>
              <el-tag type="success" v-if="product.isNew">新品</el-tag>
              <el-tag type="warning" v-if="product.discount">限时特惠</el-tag>
            </div>
          </div>
          <p class="product-desc">{{ product.subtitle || product.description || '精选好物，品质保障' }}</p>
          
          <div class="product-price-section">
            <div class="price-row">
              <span class="price-label">促销价</span>
              <span class="price">¥{{ currentPrice }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
              <el-tag type="danger" v-if="product.discount">{{ product.discount }}折</el-tag>
            </div>
            <div class="promo-row" v-if="product.promotions">
              <span class="promo-label">促销</span>
              <span class="promo-text">{{ product.promotions }}</span>
            </div>
          </div>

          <div class="product-meta">
            <div class="meta-item">
              <span class="label">销量</span>
              <span class="value">{{ product.sales }}件</span>
            </div>
            <div class="meta-item">
              <span class="label">库存</span>
              <span class="value">{{ currentStock }}件</span>
            </div>
            <div class="meta-item">
              <span class="label">评价</span>
              <span class="value">{{ reviewTotal }}条</span>
            </div>
          </div>

          <el-divider />

          <div class="sku-section">
            <div class="sku-group" v-for="spec in skuSpecs" :key="spec.name">
              <span class="sku-label">{{ spec.name }}</span>
              <div class="sku-options">
                <el-tag
                  v-for="option in spec.options"
                  :key="option"
                  :type="selectedSpecs[spec.name] === option ? 'primary' : 'info'"
                  class="sku-tag"
                  @click="selectSpec(spec.name, option)"
                >
                  {{ option }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="quantity-section">
            <span class="quantity-label">购买数量</span>
            <el-input-number 
              v-model="quantity" 
              :min="1" 
              :max="currentStock"
              size="large"
            />
            <span class="stock-tip" v-if="currentStock < 10">库存紧张</span>
          </div>

          <div class="action-section">
            <el-button type="primary" size="large" @click="handleAddToCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="handleBuyNow">
              立即购买
            </el-button>
            <el-button 
              :type="isFavorited ? 'danger' : 'default'" 
              size="large"
              @click="handleFavorite"
            >
              <el-icon><Star :fill="isFavorited" /></el-icon>
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
          </div>

          <div class="service-section">
            <span class="service-item"><el-icon><CircleCheck /></el-icon> 正品保证</span>
            <span class="service-item"><el-icon><CircleCheck /></el-icon> 7天无理由退换</span>
            <span class="service-item"><el-icon><CircleCheck /></el-icon> 急速发货</span>
          </div>
        </div>
      </div>

      <div class="product-detail-section">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content" v-html="product.detail"></div>
          </el-tab-pane>
          <el-tab-pane label="规格参数" name="spec">
            <div class="spec-content">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="商品名称">{{ product.name }}</el-descriptions-item>
                <el-descriptions-item label="商品价格">¥{{ product.price }}</el-descriptions-item>
                <el-descriptions-item label="商品库存">{{ product.stock }}件</el-descriptions-item>
                <el-descriptions-item label="商品销量">{{ product.sales }}件</el-descriptions-item>
                <el-descriptions-item label="商品毛重">{{ product.weight || '0.5kg' }}</el-descriptions-item>
                <el-descriptions-item label="产地">{{ product.origin || '中国' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="`商品评价 (${reviewTotal})`" name="review">
            <div class="review-section">
              <div class="review-summary">
                <div class="rating-overall">
                  <span class="rating-score">{{ averageRating }}</span>
                  <el-rate v-model="averageRating" disabled show-score />
                  <span class="rating-count">{{ reviewTotal }}条评价</span>
                </div>
                <div class="rating-tags">
                  <span 
                    v-for="tag in ratingTags" 
                    :key="tag.name"
                    class="rating-tag"
                    :class="{ active: reviewFilter.tag === tag.name }"
                    @click="handleReviewFilter('tag', tag.name)"
                  >
                    {{ tag.name }}({{ tag.count }})
                  </span>
                </div>
              </div>
              
              <div class="review-list" v-loading="reviewLoading">
                <div v-for="review in reviews" :key="review.id" class="review-item">
                  <div class="review-header">
                    <el-avatar :src="review.userAvatar" :size="40">
                      {{ review.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                    <div class="review-user">
                      <span class="username">{{ review.username }}</span>
                      <el-rate v-model="review.rating" disabled :size="16" />
                    </div>
                    <span class="review-time">{{ formatDate(review.createTime) }}</span>
                  </div>
                  <div class="review-content">{{ review.content }}</div>
                  <div class="review-images" v-if="review.images?.length">
                    <img 
                      v-for="(img, idx) in review.images" 
                      :key="idx" 
                      :src="img" 
                      class="review-image"
                      @click="previewImage(img)"
                    />
                  </div>
                  <div class="review-reply" v-if="review.reply">
                    <span class="reply-label">商家回复：</span>
                    <span class="reply-content">{{ review.reply }}</span>
                  </div>
                </div>
                <el-empty v-if="reviews.length === 0 && !reviewLoading" description="暂无评价" />
              </div>

              <div class="pagination" v-if="reviewTotal > 0">
                <el-pagination
                  v-model:current-page="reviewPage"
                  v-model:page-size="reviewPageSize"
                  :total="reviewTotal"
                  layout="prev, pager, next"
                  @current-change="loadReviews"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail } from '../../api/product'
import { getReviewList, addReview } from '../../api/review'
import { checkFavorite, addFavorite, deleteFavorite } from '../../api/favorite'
import { useCartStore } from '../../store/modules/cart'
import { useUserStore } from '../../store/modules/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDate } from '../../utils'
import { 
  ShoppingCart, Star, CircleCheck
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)
const activeTab = ref('detail')
const activeThumb = ref(0)
const isFavorited = ref(false)

const selectedSpecs = reactive({})
const skuSpecs = ref([
  { name: '颜色', options: ['黑色', '白色', '蓝色', '红色'] },
  { name: '尺寸', options: ['S', 'M', 'L', 'XL'] }
])

const reviewLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewPageSize = ref(5)
const reviewFilter = reactive({
  tag: ''
})
const ratingTags = ref([
  { name: '全部', count: 0 },
  { name: '好评', count: 0 },
  { name: '中评', count: 0 },
  { name: '差评', count: 0 },
  { name: '有图', count: 0 }
])

const productImages = computed(() => {
  if (!product.value) return []
  const images = []
  if (product.value.mainImage) {
    images.push(product.value.mainImage)
  }
  if (product.value.subImages && typeof product.value.subImages === 'string') {
    const subs = product.value.subImages.split(',').filter(s => s.trim())
    images.push(...subs)
  } else if (Array.isArray(product.value.subImages)) {
    images.push(...product.value.subImages)
  }
  // 如果没有任何图片，使用默认图片
  if (images.length === 0) {
    images.push('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20detail%20placeholder%20image&image_size=landscape_16_9')
  }
  return images
})

const currentPrice = computed(() => {
  const basePrice = product.value?.price || 0
  const colorAdjust = selectedSpecs['颜色'] === '红色' ? 50 : 0
  const sizeAdjust = selectedSpecs['尺寸'] === 'XL' ? 30 : 0
  return (basePrice + colorAdjust + sizeAdjust).toFixed(2)
})

const currentStock = computed(() => {
  return product.value?.stock || 100
})

const averageRating = computed(() => {
  if (reviewTotal.value === 0) return 5
  return 4.8
})

const selectSpec = (name, value) => {
  selectedSpecs[name] = value
}

const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    product.value = res
    checkIsFavorited()
  } catch (error) {
    console.error('加载商品详情失败:', error)
  } finally {
    loading.value = false
  }
}

const checkIsFavorited = async () => {
  if (!userStore.token || !route.params.id) return
  try {
    const res = await checkFavorite(route.params.id)
    isFavorited.value = !!res
  } catch (error) {
    console.error('检查收藏状态失败:', error)
    isFavorited.value = false
  }
}

const loadReviews = async () => {
  reviewLoading.value = true
  try {
    const res = await getReviewList({
      productId: route.params.id,
      pageNum: reviewPage.value,
      pageSize: reviewPageSize.value,
      ...reviewFilter
    })
    reviews.value = res.list || []
    reviewTotal.value = res.total || 0
  } catch (error) {
    // 评价接口暂未实现，静默处理
    reviews.value = []
    reviewTotal.value = 0
  } finally {
    reviewLoading.value = false
  }
}

const handleReviewFilter = (type, value) => {
  if (type === 'tag') {
    reviewFilter.tag = value === '全部' ? '' : value
  }
  reviewPage.value = 1
  loadReviews()
}

const handleAddToCart = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await cartStore.addToCartAction({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('加入购物车成功')
  } catch (error) {
    ElMessage.error('加入购物车失败')
  }
}

const handleBuyNow = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await cartStore.addToCartAction({ productId: product.value.id, quantity: quantity.value })
    router.push('/order?action=confirm')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!product.value || !product.value.id) {
    ElMessage.warning('商品信息加载中，请稍后再试')
    return
  }

  try {
    console.log('执行收藏操作，商品ID:', product.value.id, '当前状态:', isFavorited.value)
    if (isFavorited.value) {
      await deleteFavorite(product.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
      console.log('取消收藏成功')
    } else {
      const result = await addFavorite(product.value.id)
      console.log('收藏API返回结果:', result)
      isFavorited.value = true
      ElMessage.success('收藏成功')
      console.log('收藏成功，已更新状态')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error(error.message || '操作失败，请稍后重试')
  }
}

const previewImage = (src) => {
  ElMessageBox.alert(`<img src="${src}" style="max-width: 100%;" />`, '图片预览', {
    dangerouslyUseHTMLString: true,
    showConfirmButton: false,
    showClose: true
  })
}

onMounted(() => {
  loadProduct()
  loadReviews()
  checkIsFavorited()
})
</script>

<style scoped>
.product-detail {
  padding: 20px 0 40px;
  background: linear-gradient(180deg, #f8f9fa 0%, #ffffff 100%);
  min-height: 100vh;
}

.breadcrumb {
  margin-bottom: 20px;
}

.product-content {
  display: flex;
  gap: 40px;
  background: #fff;
  padding: 30px;
  border-radius: 16px;
  margin-bottom: 20px;
  box-shadow: var(--shadow-light);
}

.product-gallery {
  width: 450px;
  flex-shrink: 0;
}

.main-image {
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  box-shadow: var(--shadow-medium);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.main-image:hover img {
  transform: scale(1.02);
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.thumbnail {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: var(--transition-normal);
}

.thumbnail:hover {
  border-color: var(--primary-light);
}

.thumbnail.active {
  border-color: var(--primary-color);
  box-shadow: var(--shadow-primary);
}

.thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.product-name {
  font-size: 24px;
  color: #333;
  margin: 0;
  flex: 1;
  font-weight: bold;
}

.product-tags {
  display: flex;
  gap: 8px;
}

.product-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
  line-height: 1.8;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
}

.product-price-section {
  background: linear-gradient(135deg, #fff5f5, #fff);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid #ffe0e0;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 15px;
}

.price-label {
  color: #666;
  font-size: 14px;
  font-weight: 500;
}

.price {
  font-size: 36px;
  color: #f56c6c;
  font-weight: bold;
  background: linear-gradient(135deg, #f56c6c, #ff8c69);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.original-price {
  font-size: 16px;
  color: #c0c4cc;
  text-decoration: line-through;
}

.promo-row {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  margin-top: 10px;
}

.promo-label {
  color: #666;
  font-size: 14px;
  flex-shrink: 0;
  font-weight: 500;
}

.promo-text {
  color: #f56c6c;
  font-size: 14px;
}

.product-meta {
  display: flex;
  gap: 50px;
  margin-bottom: 20px;
  padding: 15px 0;
  border-top: 1px dashed #eee;
  border-bottom: 1px dashed #eee;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.meta-item .label {
  color: #909399;
  font-size: 14px;
}

.meta-item .value {
  color: #333;
  font-weight: bold;
  font-size: 14px;
}

.sku-section {
  margin-bottom: 25px;
}

.sku-group {
  display: flex;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 20px;
}

.sku-label {
  width: 60px;
  color: #606266;
  font-size: 14px;
  padding-top: 6px;
  font-weight: 500;
}

.sku-options {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  flex: 1;
}

.sku-tag {
  cursor: pointer;
  min-width: 60px;
  text-align: center;
  transition: var(--transition-normal);
  border-radius: 4px !important;
}

.sku-tag:hover {
  transform: translateY(-2px);
}

.quantity-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
}

.quantity-label {
  color: #606266;
  font-size: 14px;
  width: 60px;
  font-weight: 500;
}

.stock-tip {
  color: #f56c6c;
  font-size: 14px;
  font-weight: 500;
}

.action-section {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
  padding: 20px;
  background: linear-gradient(135deg, #f9f9f9, #fff);
  border-radius: 12px;
}

.action-section .el-button {
  min-width: 150px;
  border-radius: 8px;
  font-weight: 500;
  transition: var(--transition-normal);
}

.action-section .el-button:first-child {
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border-color: transparent !important;
  color: white !important;
}

.action-section .el-button:first-child:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.action-section .el-button:nth-child(2) {
  background: linear-gradient(135deg, #f093fb, #f5576c) !important;
  border-color: transparent !important;
  color: white !important;
}

.action-section .el-button:nth-child(2):hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.4);
}

.service-section {
  display: flex;
  gap: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.service-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.service-item .el-icon {
  color: #67C23A;
  font-size: 18px;
}

.product-detail-section {
  background: #fff;
  padding: 30px;
  border-radius: 16px;
  box-shadow: var(--shadow-light);
}

.detail-content {
  padding: 20px 0;
  line-height: 1.8;
  color: #333;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: 8px;
}

.spec-content {
  padding: 20px 0;
}

.review-section {
  padding: 20px 0;
}

.review-summary {
  display: flex;
  gap: 40px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa, #fff);
  border-radius: 12px;
  margin-bottom: 20px;
}

.rating-overall {
  display: flex;
  align-items: center;
  gap: 15px;
}

.rating-score {
  font-size: 48px;
  font-weight: bold;
  color: #f56c6c;
  background: linear-gradient(135deg, #f56c6c, #ff8c69);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.rating-count {
  color: #999;
  font-size: 14px;
}

.rating-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  flex: 1;
}

.rating-tag {
  padding: 6px 16px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.rating-tag:hover,
.rating-tag.active {
  background: #409EFF;
  color: #fff;
  border-color: #409EFF;
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.review-user {
  flex: 1;
}

.username {
  display: block;
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.review-content {
  font-size: 14px;
  color: #333;
  line-height: 1.8;
  margin-bottom: 15px;
}

.review-images {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.review-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s;
}

.review-image:hover {
  transform: scale(1.05);
}

.review-reply {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.reply-label {
  color: #409EFF;
  font-weight: bold;
  font-size: 14px;
}

.reply-content {
  font-size: 14px;
  color: #666;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .product-content {
    flex-direction: column;
    padding: 20px;
  }
  
  .product-gallery {
    width: 100%;
  }
  
  .product-meta {
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .action-section {
    flex-direction: column;
  }
  
  .action-section .el-button {
    width: 100%;
  }
  
  .review-summary {
    flex-direction: column;
    gap: 20px;
  }
}
</style>
