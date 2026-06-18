<template>
  <div class="front-layout">
    <header class="header">
      <div class="container">
        <div class="header-top">
          <div class="header-left">
            <span class="welcome">欢迎来到AI智能商城！</span>
          </div>
          <div class="header-right">
            <template v-if="userStore.token">
              <span class="user-info">
                <el-icon><User /></el-icon>
                {{ userStore.userInfo?.username }}
              </span>
              <router-link to="/user" class="link">个人中心</router-link>
              <router-link to="/order" class="link">我的订单</router-link>
              <el-button type="text" @click="handleLogout" class="link">退出登录</el-button>
            </template>
            <template v-else>
              <router-link to="/login" class="link">请登录</router-link>
              <router-link to="/login" class="link register-link">免费注册</router-link>
            </template>
          </div>
        </div>
      </div>
      <div class="header-main">
        <div class="container">
          <div class="logo" @click="$router.push('/')">
            <el-icon :size="40" color="#409EFF"><Shop /></el-icon>
            <div class="logo-text">
              <h1>AI智能商城</h1>
              <p>智能推荐 · 品质保障</p>
            </div>
          </div>
          <div class="search-box">
            <el-input 
              v-model="searchKeyword" 
              placeholder="搜索商品..." 
              size="large"
              @keyup.enter="handleSearch"
            >
              <template #prepend>
                <el-select v-model="searchCategory" placeholder="全部分类" style="width: 130px;">
                  <el-option label="全部分类" :value="''" />
                  <el-option 
                    v-for="cat in categories" 
                    :key="cat.id" 
                    :label="cat.name" 
                    :value="cat.id" 
                  />
                </el-select>
              </template>
              <template #append>
                <el-button :icon="Search" @click="handleSearch">搜索</el-button>
              </template>
            </el-input>
            <div class="hot-search">
              <span class="hot-label">热门搜索：</span>
              <span 
                v-for="(word, index) in hotWords" 
                :key="index" 
                class="hot-word"
                @click="handleHotSearch(word)"
              >
                {{ word }}
              </span>
            </div>
          </div>
          <div class="header-actions">
            <router-link to="/cart" class="cart-btn">
              <el-badge :value="cartStore.totalCount" :max="99" class="cart-badge">
                <el-button type="primary" size="large">
                  <el-icon><ShoppingCart /></el-icon>
                  <span>购物车</span>
                </el-button>
              </el-badge>
            </router-link>
          </div>
        </div>
      </div>
      <div class="header-nav">
        <div class="container">
          <div class="category-dropdown" @mouseenter="showCategory = true" @mouseleave="showCategory = false">
            <div class="category-trigger">
              <el-icon><Menu /></el-icon>
              <span>全部商品分类</span>
              <el-icon :class="{ 'rotate': showCategory }"><ArrowDown /></el-icon>
            </div>
            <div v-show="showCategory" class="category-menu">
              <div 
                v-for="cat in categories" 
                :key="cat.id" 
                class="category-item"
                @mouseenter="activeCategory = cat"
                @mouseleave="activeCategory = null"
                @click="handleCategoryClick(cat)"
              >
                <el-icon><Goods /></el-icon>
                <span>{{ cat.name }}</span>
                <el-icon class="arrow"><ArrowRight /></el-icon>
                <div v-if="activeCategory?.id === cat.id && cat.children?.length" class="subcategory-panel">
                  <div class="subcategory-title">{{ cat.name }}</div>
                  <div class="subcategory-list">
                    <span 
                      v-for="sub in cat.children" 
                      :key="sub.id" 
                      class="subcategory-item"
                      @click.stop="handleCategoryClick(sub)"
                    >
                      {{ sub.name }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <nav class="main-nav">
            <router-link to="/" class="nav-item">首页</router-link>
            <router-link to="/products" class="nav-item">全部商品</router-link>
            <router-link to="/products?sort=new" class="nav-item">新品上市</router-link>
            <router-link to="/products?sort=hot" class="nav-item">热销榜单</router-link>
            <router-link to="/ai" class="nav-item ai-link">
              <el-icon><MagicStick /></el-icon>
              AI助手
            </router-link>
          </nav>
        </div>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
    <FloatingCustomerService />
    <footer class="footer">
      <div class="container">
        <div class="footer-links">
          <div class="footer-section">
            <h4>购物指南</h4>
            <ul>
              <li><a href="#">购物流程</a></li>
              <li><a href="#">会员介绍</a></li>
              <li><a href="#">常见问题</a></li>
            </ul>
          </div>
          <div class="footer-section">
            <h4>配送方式</h4>
            <ul>
              <li><a href="#">配送说明</a></li>
              <li><a href="#">配送范围</a></li>
              <li><a href="#">验货与签收</a></li>
            </ul>
          </div>
          <div class="footer-section">
            <h4>支付方式</h4>
            <ul>
              <li><a href="#">在线支付</a></li>
              <li><a href="#">发票说明</a></li>
            </ul>
          </div>
          <div class="footer-section">
            <h4>售后服务</h4>
            <ul>
              <li><a href="#">退换货政策</a></li>
              <li><a href="#">价格保护</a></li>
              <li><a href="#">退款说明</a></li>
            </ul>
          </div>
          <div class="footer-section contact">
            <h4>联系我们</h4>
            <p class="phone">400-888-8888</p>
            <p>24小时在线客服</p>
            <el-button type="primary" size="small">
              <el-icon><ChatDotRound /></el-icon>
              在线客服
            </el-button>
          </div>
        </div>
        <div class="footer-bottom">
          <p>© 2024 AI智能商城 版权所有 | 京ICP备12345678号</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store/modules/user'
import { useCartStore } from '../../store/modules/cart'
import { getCategoryList } from '../../api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Menu, ArrowDown, ArrowRight, Goods, User, ShoppingCart, Shop, MagicStick, ChatDotRound } from '@element-plus/icons-vue'
import FloatingCustomerService from './FloatingCustomerService.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()

const searchKeyword = ref('')
const searchCategory = ref('')
const categories = ref([])
const showCategory = ref(false)
const activeCategory = ref(null)

const hotWords = ['手机', '电脑', '服装', '美妆', '食品', '家电', '图书', '运动']

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const handleSearch = () => {
  const params = {}
  if (searchKeyword.value) params.keyword = searchKeyword.value
  if (searchCategory.value) params.categoryId = searchCategory.value
  router.push({ path: '/products', query: params })
}

const handleHotSearch = (word) => {
  searchKeyword.value = word
  handleSearch()
}

const handleCategoryClick = (cat) => {
  showCategory.value = false
  router.push({ path: '/products', query: { categoryId: cat.id } })
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logoutAction()
    cartStore.clearCart()
    ElMessage.success('退出登录成功')
    router.push('/')
  } catch {
  }
}

onMounted(() => {
  loadCategories()
  if (route.query.keyword) {
    searchKeyword.value = route.query.keyword
  }
  if (route.query.categoryId) {
    searchCategory.value = route.query.categoryId
  }
})
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: rgba(255, 255, 255, 0.74);
  backdrop-filter: blur(22px);
  -webkit-backdrop-filter: blur(22px);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  box-shadow: var(--shadow-soft);
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.header-top {
  height: 32px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.92), rgba(20, 184, 166, 0.86));
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}

.header-left .welcome {
  color: rgba(255, 255, 255, 0.9);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-right .link {
  color: rgba(255, 255, 255, 0.9);
  cursor: pointer;
  transition: var(--transition-normal);
  font-size: 12px;
  text-decoration: none;
}

.header-right .link:hover {
  color: #fff;
}

.register-link {
  color: #ffd04b !important;
  font-weight: 500;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 5px;
  color: rgba(255, 255, 255, 0.9);
}

.header-main {
  padding: 20px 0;
}

.header-main .container {
  display: flex;
  align-items: center;
  gap: 40px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  flex-shrink: 0;
  transition: transform 0.3s;
}

.logo:hover {
  transform: scale(1.05);
}

.logo-text h1 {
  font-size: 24px;
  font-weight: bold;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
  line-height: 1.2;
}

.logo-text p {
  font-size: 12px;
  color: #909399;
  margin: 4px 0 0;
}

.search-box {
  flex: 1;
  max-width: 600px;
}

.hot-search {
  margin-top: 8px;
  font-size: 12px;
}

.hot-label {
  color: #909399;
}

.hot-word {
  color: #666;
  margin-right: 15px;
  cursor: pointer;
  transition: var(--transition-normal);
}

.hot-word:hover {
  color: #409EFF;
  text-decoration: underline;
}

.header-actions {
  flex-shrink: 0;
}

.cart-btn {
  text-decoration: none;
  transition: var(--transition-normal);
}

.cart-btn:hover {
  transform: translateY(-2px);
}

.cart-badge :deep(.el-badge__content) {
  top: 8px;
  right: 8px;
}

.header-nav {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.92), rgba(14, 165, 233, 0.86));
  height: 44px;
}

.header-nav .container {
  display: flex;
  align-items: center;
  height: 100%;
}

.category-dropdown {
  position: relative;
  width: 220px;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: background 0.3s;
}

.category-dropdown:hover {
  background: rgba(0, 0, 0, 0.3);
}

.category-trigger {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 15px;
}

.category-trigger .rotate {
  transform: rotate(180deg);
  transition: transform 0.3s;
}

.category-menu {
  position: absolute;
  top: 100%;
  left: 0;
  width: 220px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(226, 232, 240, 0.78);
  border-top: none;
  box-shadow: var(--shadow-glass);
  z-index: 1000;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  color: #333;
  transition: var(--transition-normal);
  position: relative;
}

.category-item:hover {
  background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
  color: #409EFF;
  padding-left: 24px;
}

.category-item .arrow {
  margin-left: auto;
  color: #c0c4cc;
  font-size: 12px;
}

.subcategory-panel {
  position: absolute;
  top: 0;
  left: 100%;
  width: 700px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-left: none;
  box-shadow: 4px 4px 12px rgba(0, 0, 0, 0.15);
  padding: 20px;
  z-index: 1001;
}

.subcategory-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.subcategory-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.subcategory-item {
  padding: 6px 16px;
  background: #f5f7fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  color: #666;
}

.subcategory-item:hover {
  background: #409EFF;
  color: #fff;
}

.main-nav {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 40px;
  padding-left: 40px;
  height: 100%;
}

.nav-item {
  color: #fff;
  font-size: 15px;
  text-decoration: none;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: all 0.3s;
  padding: 0 10px;
}

.nav-item:hover,
.nav-item.router-link-active {
  background: #337ecc;
}

.ai-link {
  background: #f56c6c;
  padding: 0 15px;
  border-radius: 4px;
  margin-left: auto;
  height: 32px;
}

.ai-link:hover {
  background: #f78989 !important;
}

.main {
  flex: 1;
  background: radial-gradient(circle at 8% 6%, rgba(20, 184, 166, 0.12), transparent 32%),
    radial-gradient(circle at 90% 12%, rgba(99, 102, 241, 0.12), transparent 28%),
    var(--page-bg);
}

.footer {
  background: #fff;
  border-top: 1px solid #ebeef5;
  margin-top: 40px;
}

.footer-links {
  display: flex;
  padding: 40px 0;
  gap: 60px;
}

.footer-section {
  flex: 1;
}

.footer-section h4 {
  font-size: 16px;
  color: #333;
  margin-bottom: 20px;
}

.footer-section ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-section ul li {
  margin-bottom: 12px;
}

.footer-section ul li a {
  color: #666;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-section ul li a:hover {
  color: #409EFF;
}

.footer-section.contact .phone {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.footer-section.contact p {
  color: #666;
  margin-bottom: 15px;
}

.footer-bottom {
  text-align: center;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
  color: #999;
  font-size: 14px;
}

@media (max-width: 768px) {
  .header-top,
  .header-main .container {
    flex-direction: column;
    gap: 15px;
  }
  
  .search-box {
    max-width: 100%;
  }
  
  .header-nav {
    height: auto;
    padding: 10px 0;
  }
  
  .header-nav .container {
    flex-direction: column;
    gap: 10px;
  }
  
  .category-dropdown {
    width: 100%;
  }
  
  .main-nav {
    padding-left: 0;
    flex-wrap: wrap;
    justify-content: center;
    gap: 20px;
  }
  
  .footer-links {
    flex-direction: column;
    gap: 30px;
  }
}
</style>
