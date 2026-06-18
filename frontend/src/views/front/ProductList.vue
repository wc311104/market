<template>
  <div class="product-list">
    <div class="container">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>商品列表</el-breadcrumb-item>
        <el-breadcrumb-item v-if="activeCategoryName">{{ activeCategoryName }}</el-breadcrumb-item>
        <el-breadcrumb-item v-if="route.query.keyword">搜索: {{ route.query.keyword }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="list-wrapper">
        <aside class="filter-sidebar">
          <div class="filter-section">
            <h4 class="filter-title">
              <el-icon><Goods /></el-icon>
              商品分类
            </h4>
            <ul class="category-filter">
              <li 
                :class="{ active: !categoryId }"
                @click="handleCategoryChange('')"
              >
                全部商品
              </li>
              <li 
                v-for="cat in categories" 
                :key="cat.id"
                :class="{ active: categoryId == cat.id }"
                @click="handleCategoryChange(cat.id)"
              >
                <el-icon><ArrowRight /></el-icon>
                {{ cat.name }}
              </li>
            </ul>
          </div>

          <div class="filter-section">
            <h4 class="filter-title">
              <el-icon><PriceTag /></el-icon>
              价格区间
            </h4>
            <div class="price-filter">
              <el-input 
                v-model.number="priceMin" 
                placeholder="最低价" 
                type="number"
                size="small"
              />
              <span class="price-sep">-</span>
              <el-input 
                v-model.number="priceMax" 
                placeholder="最高价" 
                type="number"
                size="small"
              />
              <el-button type="primary" size="small" @click="handlePriceFilter">
                确定
              </el-button>
            </div>
            <div class="price-quick">
              <span 
                v-for="range in priceRanges" 
                :key="range.label"
                class="price-tag"
                @click="handleQuickPrice(range)"
              >
                {{ range.label }}
              </span>
            </div>
          </div>
        </aside>

        <div class="main-content">
          <div class="filter-bar">
            <div class="filter-sort">
              <span class="sort-label">排序：</span>
              <el-radio-group v-model="sort" @change="handleSortChange">
                <el-radio-button value="">综合</el-radio-button>
                <el-radio-button value="sales">销量</el-radio-button>
                <el-radio-button value="price-asc">价格↑</el-radio-button>
                <el-radio-button value="price-desc">价格↓</el-radio-button>
                <el-radio-button value="new">新品</el-radio-button>
              </el-radio-group>
            </div>
            <div class="filter-info">
              <span>共找到 <strong>{{ total }}</strong> 件商品</span>
            </div>
          </div>

          <div class="product-grid" v-loading="loading">
            <div 
              v-for="product in products" 
              :key="product.id" 
              class="product-card"
              @click="goToDetail(product.id)"
            >
              <div class="product-tag new" v-if="product.isNew">新品</div>
              <div class="product-tag hot" v-if="product.isHot">热卖</div>
              <div class="product-image">
                <img :src="product.mainImage || defaultProductImage" :alt="product.name" @error="e => e.target.src = defaultProductImage" />
              </div>
              <div class="product-info">
                <h3 class="product-name" v-html="highlightKeyword(product.name)"></h3>
                <p class="product-desc" v-html="highlightKeyword(product.subtitle)"></p>
                <div class="product-footer">
                  <div class="product-price">
                    <span class="price">¥{{ product.price }}</span>
                    <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
                  </div>
                  <div class="product-sales">已售{{ product.sales }}件</div>
                </div>
                <div class="product-actions">
                  <el-button type="primary" size="small" @click.stop="handleAddCart(product)">
                    <el-icon><ShoppingCart /></el-icon>
                    加入购物车
                  </el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="products.length === 0 && !loading" description="暂无符合条件的商品" />
          </div>

          <div class="pagination">
            <el-pagination
              v-model:current-page="page"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[12, 24, 36, 48]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProductList } from '../../api/product'
import { getCategoryList } from '../../api/category'
import { useCartStore } from '../../store/modules/cart'
import { ElMessage } from 'element-plus'
import { Goods, ArrowRight, PriceTag, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'
const route = useRoute()
const cartStore = useCartStore()

const loading = ref(false)
const products = ref([])
const categories = ref([])
const categoryId = ref('')
const keyword = ref('')
const sort = ref('')
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const priceMin = ref(null)
const priceMax = ref(null)

const priceRanges = [
  { label: '0-100', min: 0, max: 100 },
  { label: '100-500', min: 100, max: 500 },
  { label: '500-1000', min: 500, max: 1000 },
  { label: '1000-5000', min: 1000, max: 5000 },
  { label: '5000以上', min: 5000, max: null }
]

const activeCategoryName = computed(() => {
  if (!categoryId.value) return ''
  const cat = categories.value.find(c => c.id == categoryId.value)
  return cat?.name || ''
})

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: page.value,
      pageSize: pageSize.value,
      categoryId: categoryId.value || undefined,
      keyword: keyword.value || undefined,
      sort: sort.value || undefined,
      priceMin: priceMin.value,
      priceMax: priceMax.value
    }
    const res = await getProductList(params)
    products.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载商品失败:', error)
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = (id) => {
  categoryId.value = id
  page.value = 1
  loadProducts()
}

const handleSortChange = () => {
  page.value = 1
  loadProducts()
}

const handlePageChange = () => {
  loadProducts()
}

const handleSizeChange = () => {
  page.value = 1
  loadProducts()
}

const handlePriceFilter = () => {
  page.value = 1
  loadProducts()
}

const handleQuickPrice = (range) => {
  priceMin.value = range.min
  priceMax.value = range.max
  page.value = 1
  loadProducts()
}

const highlightKeyword = (text) => {
  if (!keyword.value || !text) return text
  const reg = new RegExp(keyword.value, 'gi')
  return text.replace(reg, `<span style="color: #f56c6c; font-weight: bold;">${keyword.value}</span>`)
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleAddCart = async (product) => {
  try {
    await cartStore.addToCartAction({ productId: product.id, quantity: 1 })
    ElMessage.success('加入购物车成功')
  } catch (error) {
    ElMessage.error('加入购物车失败')
  }
}

watch(() => route.query, (query) => {
  if (query.categoryId) categoryId.value = query.categoryId
  if (query.keyword) keyword.value = query.keyword
  if (query.sort) sort.value = query.sort
  page.value = 1
  loadProducts()
}, { immediate: true })

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.product-list {
  padding: 20px 0 40px;
  background: linear-gradient(180deg, #f8f9fa 0%, #ffffff 100%);
  min-height: 100vh;
}

.breadcrumb {
  margin-bottom: 20px;
}

.list-wrapper {
  display: flex;
  gap: 20px;
}

.filter-sidebar {
  width: 220px;
  flex-shrink: 0;
}

.filter-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: var(--shadow-light);
  transition: var(--transition-normal);
}

.filter-section:hover {
  box-shadow: var(--shadow-medium);
}

.filter-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 15px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
  font-weight: bold;
}

.category-filter {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-filter li {
  padding: 10px 12px;
  cursor: pointer;
  border-radius: 8px;
  transition: var(--transition-normal);
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.category-filter li:hover {
  background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
  color: #409EFF;
  padding-left: 16px;
}

.category-filter li.active {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  color: #fff;
  font-weight: 500;
}

.price-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
}

.price-filter .el-input {
  width: 70px;
}

.price-sep {
  color: #999;
}

.price-quick {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.price-tag {
  padding: 4px 12px;
  background: #f5f7fa;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  transition: var(--transition-normal);
  color: #666;
}

.price-tag:hover {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  color: #fff;
  transform: translateY(-2px);
}

.main-content {
  flex: 1;
  min-width: 0;
}

.filter-bar {
  background: #fff;
  padding: 15px 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: var(--shadow-light);
}

.filter-sort {
  display: flex;
  align-items: center;
  gap: 15px;
}

.sort-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.filter-info {
  font-size: 14px;
  color: #666;
}

.filter-info strong {
  color: #f56c6c;
  font-size: 18px;
  margin: 0 4px;
  font-weight: bold;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: var(--transition-normal);
  position: relative;
  box-shadow: var(--shadow-light);
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-heavy);
}

.product-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  color: #fff;
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 12px;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(255, 107, 107, 0.4);
}

.product-tag.new {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  box-shadow: 0 2px 8px rgba(79, 172, 254, 0.4);
}

.product-tag.hot {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  box-shadow: 0 2px 8px rgba(255, 107, 107, 0.4);
}

.product-image {
  width: 100%;
  height: 200px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.08);
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 15px;
  color: #333;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.product-price {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-sales {
  font-size: 12px;
  color: #999;
}

.product-actions {
  display: flex;
  justify-content: center;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .list-wrapper {
    flex-direction: column;
  }
  
  .filter-sidebar {
    width: 100%;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-bar {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}
</style>
