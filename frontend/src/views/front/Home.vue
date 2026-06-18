<template>
  <div class="home">
    <div class="main-content">
      <div class="container">
        <div class="content-wrapper">
          <aside class="sidebar">
            <div class="sidebar-title">
              <el-icon><Menu /></el-icon>
              <span>商品分类</span>
            </div>
            <ul class="category-list">
              <li 
                v-for="cat in categories" 
                :key="cat.id" 
                class="category-item"
                @mouseenter="activeSideCategory = cat"
                @mouseleave="activeSideCategory = null"
                @click="goToCategory(cat)"
              >
                <el-icon><Goods /></el-icon>
                <span>{{ cat.name }}</span>
                <el-icon class="arrow"><ArrowRight /></el-icon>
                <div v-if="activeSideCategory?.id === cat.id && cat.children?.length" class="sidebar-submenu">
                  <div class="submenu-title">{{ cat.name }}</div>
                  <div class="submenu-items">
                    <span 
                      v-for="sub in cat.children" 
                      :key="sub.id" 
                      class="submenu-item"
                      @click.stop="goToCategory(sub)"
                    >
                      {{ sub.name }}
                    </span>
                  </div>
                </div>
              </li>
            </ul>
          </aside>

          <div class="main-area">
            <el-carousel :interval="4000" type="card" height="360px" class="banner-carousel">
              <el-carousel-item v-for="(banner, index) in banners" :key="index">
                <div class="banner-item" :style="{ background: banner.bg }">
                  <div class="banner-content">
                    <h2>{{ banner.title }}</h2>
                    <p>{{ banner.subtitle }}</p>
                    <el-button type="primary" size="large" @click="goToProducts(banner.link)">
                      {{ banner.btnText }}
                    </el-button>
                  </div>
                  <img :src="banner.image" :alt="banner.title" class="banner-image" />
                </div>
              </el-carousel-item>
            </el-carousel>

            <div class="quick-entry">
              <div 
                v-for="(entry, index) in quickEntries" 
                :key="index" 
                class="entry-item"
                @click="goToCategory(entry.category)"
              >
                <div class="entry-icon" :style="{ background: entry.color }">
                  <el-icon :size="28"><component :is="entry.icon" /></el-icon>
                </div>
                <span>{{ entry.name }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container">
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><TrendCharts /></el-icon>
            热门商品
          </h2>
          <router-link to="/products?sort=hot" class="more-link">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="product-grid" v-loading="hotLoading">
          <div 
            v-for="product in hotProducts" 
            :key="product.id" 
            class="product-card"
            @click="goToDetail(product.id)"
          >
            <div class="product-tag" v-if="product.tag">{{ product.tag }}</div>
            <div class="product-image">
              <img :src="product.mainImage || defaultProductImage" :alt="product.name" @error="e => e.target.src = defaultProductImage" />
              <div class="product-hover">
                <el-button type="primary" size="small" @click.stop="handleAddCart(product)">
                  <el-icon><ShoppingCart /></el-icon>
                  加入购物车
                </el-button>
              </div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.subtitle || '精选好物，品质保障' }}</p>
              <div class="product-footer">
                <div class="product-price">
                  <span class="price">¥{{ product.price }}</span>
                  <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
                </div>
                <div class="product-sales">已售{{ product.sales }}件</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><Star /></el-icon>
            新品上市
          </h2>
          <router-link to="/products?sort=new" class="more-link">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="product-grid" v-loading="newLoading">
          <div 
            v-for="product in newProducts" 
            :key="product.id" 
            class="product-card"
            @click="goToDetail(product.id)"
          >
            <div class="product-tag new">新品</div>
            <div class="product-image">
              <img :src="product.mainImage || defaultProductImage" :alt="product.name" @error="e => e.target.src = defaultProductImage" />
              <div class="product-hover">
                <el-button type="primary" size="small" @click.stop="handleAddCart(product)">
                  <el-icon><ShoppingCart /></el-icon>
                  加入购物车
                </el-button>
              </div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.subtitle || '新品首发，抢先体验' }}</p>
              <div class="product-footer">
                <div class="product-price">
                  <span class="price">¥{{ product.price }}</span>
                  <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
                </div>
                <div class="product-sales">已售{{ product.sales }}件</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="section promo-section">
        <el-row :gutter="20">
          <el-col :span="8" v-for="(promo, index) in promos" :key="index">
            <div class="promo-card" :style="{ background: promo.bg }">
              <div class="promo-content">
                <h3>{{ promo.title }}</h3>
                <p>{{ promo.desc }}</p>
                <el-button type="primary" plain @click="goToProducts(promo.link)">
                  立即抢购
                </el-button>
              </div>
              <el-icon :size="60" :color="promo.iconColor"><component :is="promo.icon" /></el-icon>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import { getProductList } from '../../api/product'
import { getCategoryList } from '../../api/category'
import { addFavorite as addFavoriteApi, deleteFavorite as deleteFavoriteApi, checkFavorite as checkFavoriteApi } from '../../api/favorite'
import { useCartStore } from '../../store/modules/cart'
import { useUserStore } from '../../store/modules/user'
import { ElMessage } from 'element-plus'
import { 
  Menu, Goods, ArrowRight, TrendCharts, Star, ShoppingCart,
  Phone, Monitor, ShoppingBag, Brush, Food, HomeFilled, Reading,
  Trophy, Present, Discount
} from '@element-plus/icons-vue'

const router = useRouter()
const cartStore = useCartStore()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20shopping%20ecommerce%20default%20image&image_size=square'

const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])
const hotLoading = ref(false)
const newLoading = ref(false)
const activeSideCategory = ref(null)

const banners = [
  {
    title: '夏日狂欢季',
    subtitle: '全场满199减50，限时抢购！',
    btnText: '立即抢购',
    bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=summer%20sale%20shopping%20promotion%20banner%20with%20colorful%20products&image_size=landscape_16_9',
    link: '/products?sort=hot'
  },
  {
    title: '新品首发',
    subtitle: '科技新品，抢先体验，享专属优惠',
    btnText: '查看新品',
    bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=new%20technology%20products%20launch%20banner%20with%20smartphone%20and%20laptop&image_size=landscape_16_9',
    link: '/products?sort=new'
  },
  {
    title: '品质生活',
    subtitle: '精选好物，品质保障，每满300减30',
    btnText: '去看看',
    bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=quality%20home%20lifestyle%20products%20banner%20with%20modern%20furniture&image_size=landscape_16_9',
    link: '/products'
  },
  {
    title: 'AI智能推荐',
    subtitle: '基于AI算法，为您推荐最合适的商品',
    btnText: '体验AI推荐',
    bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AI%20artificial%20intelligence%20shopping%20recommendation%20banner%20with%20robot%20and%20products&image_size=landscape_16_9',
    link: '/ai-assistant'
  }
]

const quickEntries = [
  { name: '手机数码', icon: markRaw(Phone), color: '#409EFF', category: { id: 1 } },
  { name: '电脑办公', icon: markRaw(Monitor), color: '#67C23A', category: { id: 2 } },
  { name: '服饰鞋包', icon: markRaw(ShoppingBag), color: '#E6A23C', category: { id: 3 } },
  { name: '美妆护肤', icon: markRaw(Brush), color: '#F56C6C', category: { id: 4 } },
  { name: '食品生鲜', icon: markRaw(Food), color: '#909399', category: { id: 5 } },
  { name: '家居生活', icon: markRaw(HomeFilled), color: '#8e44ad', category: { id: 6 } },
  { name: '图书音像', icon: markRaw(Reading), color: '#16a085', category: { id: 7 } },
  { name: '运动户外', icon: markRaw(Trophy), color: '#d35400', category: { id: 8 } }
]

const promos = [
  {
    title: '限时秒杀',
    desc: '每日10点开抢，低至1折',
    bg: 'linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%)',
    iconColor: '#fff',
    icon: markRaw(Discount),
    link: '/products?sort=hot'
  },
  {
    title: '优惠券中心',
    desc: '海量优惠券免费领',
    bg: 'linear-gradient(135deg, #feca57 0%, #ff9ff3 100%)',
    iconColor: '#fff',
    icon: markRaw(Present),
    link: '/user?tab=coupons'
  },
  {
    title: '新人专享',
    desc: '注册即送100元大礼包',
    bg: 'linear-gradient(135deg, #54a0ff 0%, #5f27cd 100%)',
    iconColor: '#fff',
    icon: markRaw(Trophy),
    link: '/register'
  }
]

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadHotProducts = async () => {
  hotLoading.value = true
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 8, isHot: 1 })
    hotProducts.value = res.list || []
  } catch (error) {
    console.error('加载热门商品失败:', error)
  } finally {
    hotLoading.value = false
  }
}

const loadNewProducts = async () => {
  newLoading.value = true
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 8, isNew: 1 })
    newProducts.value = res.list || []
  } catch (error) {
    console.error('加载新品失败:', error)
  } finally {
    newLoading.value = false
  }
}

const goToCategory = (cat) => {
  router.push({ path: '/products', query: { categoryId: cat.id } })
}

const goToProducts = (path) => {
  router.push(path)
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

onMounted(() => {
  loadCategories()
  loadHotProducts()
  loadNewProducts()
})
</script>

<style scoped>
.home {
  padding-bottom: 40px;
}

.main-content {
  background: #f5f7fa;
  padding: 20px 0;
}

.content-wrapper {
  display: flex;
  gap: 20px;
}

.sidebar {
  width: 220px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.sidebar-title {
  background: #409EFF;
  color: #fff;
  padding: 12px 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: bold;
}

.category-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid #f0f0f0;
  position: relative;
}

.category-item:last-child {
  border-bottom: none;
}

.category-item:hover {
  background: #ecf5ff;
  color: #409EFF;
}

.category-item .arrow {
  margin-left: auto;
  color: #c0c4cc;
  font-size: 12px;
}

.sidebar-submenu {
  position: absolute;
  top: 0;
  left: 100%;
  width: 500px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-left: none;
  box-shadow: 4px 4px 12px rgba(0, 0, 0, 0.15);
  padding: 20px;
  z-index: 100;
}

.submenu-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.submenu-items {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.submenu-item {
  padding: 6px 16px;
  background: #f5f7fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  color: #666;
}

.submenu-item:hover {
  background: #409EFF;
  color: #fff;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.banner-carousel {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: var(--shadow-medium);
}

.banner-item {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 40px 60px;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.9) 0%, rgba(118, 75, 162, 0.9) 100%);
  z-index: 0;
}

.banner-content {
  flex: 1;
  position: relative;
  z-index: 1;
  animation: fadeInUp 0.8s ease;
}

.banner-content h2 {
  font-size: 36px;
  margin-bottom: 15px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.banner-content p {
  font-size: 18px;
  margin-bottom: 25px;
  opacity: 0.9;
}

.banner-content .el-button {
  background: rgba(255, 255, 255, 0.2) !important;
  border: 2px solid rgba(255, 255, 255, 0.8) !important;
  backdrop-filter: blur(5px);
  transition: var(--transition-normal);
}

.banner-content .el-button:hover {
  background: rgba(255, 255, 255, 0.3) !important;
  transform: translateY(-2px);
}

.banner-image {
  width: 350px;
  height: 250px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  animation: float 3s ease-in-out infinite;
}

.quick-entry {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 10px;
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: var(--shadow-light);
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 15px 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.entry-item:hover {
  background: #f5f7fa;
  transform: translateY(-3px);
}

.entry-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.entry-item span {
  font-size: 14px;
  color: #333;
}

.section {
  margin-top: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.section-title {
  font-size: 24px;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  padding-left: 15px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: linear-gradient(180deg, #409EFF, #66b1ff);
  border-radius: 2px;
}

.more-link {
  color: #909399;
  text-decoration: none;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: var(--transition-normal);
  font-weight: 500;
}

.more-link:hover {
  color: #409EFF;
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

.product-image {
  width: 100%;
  height: 220px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  position: relative;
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

.product-hover {
  position: absolute;
  bottom: -60px;
  left: 0;
  right: 0;
  background: linear-gradient(0deg, rgba(0, 0, 0, 0.8), rgba(0, 0, 0, 0.4));
  padding: 15px;
  display: flex;
  justify-content: center;
  transition: bottom 0.4s ease;
  backdrop-filter: blur(5px);
}

.product-card:hover .product-hover {
  bottom: 0;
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
  transition: color 0.3s;
}

.product-card:hover .product-name {
  color: #409EFF;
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
}

.product-price {
  display: flex;
  align-items: center;
  gap: 10px;
}

.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
  background: linear-gradient(135deg, #f56c6c, #ff8c69);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.original-price {
  font-size: 13px;
  color: #c0c4cc;
  text-decoration: line-through;
}

.product-sales {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 4px 8px;
  border-radius: 10px;
}

.promo-section {
  margin-top: 40px;
}

.promo-card {
  border-radius: 16px;
  padding: 30px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.promo-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.1'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
  opacity: 0.5;
}

.promo-card:hover {
  transform: translateY(-5px);
}

.promo-content h3 {
  font-size: 22px;
  margin: 0 0 10px;
}

.promo-content p {
  font-size: 14px;
  margin: 0 0 15px;
  opacity: 0.9;
}

@media (max-width: 768px) {
  .content-wrapper {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
  }
  
  .quick-entry {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .banner-item {
    flex-direction: column;
    text-align: center;
    padding: 20px;
  }
  
  .banner-content h2 {
    font-size: 24px;
  }
  
  .banner-image {
    width: 250px;
    height: 180px;
  }
}
</style>
