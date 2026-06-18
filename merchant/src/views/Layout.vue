<template>
  <div class="shell">
    <aside class="sidebar glass-panel">
      <div class="logo">
        <div class="logo-icon"><el-icon><Shop /></el-icon></div>
        <div>
          <strong>{{ merchant.storeName || '商家工作台' }}</strong>
          <span>Merchant Center</span>
        </div>
      </div>
      <nav>
        <router-link v-for="item in menus" :key="item.path" :to="item.path" class="nav-item">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>
    <main class="content">
      <header class="topbar glass-panel">
        <div>
          <div class="eyebrow">AI智能商城</div>
          <h2>{{ route.meta.title || '商家工作台' }}</h2>
        </div>
        <div class="top-actions">
          <el-button :icon="Refresh" circle @click="loadInfo" />
          <el-dropdown @command="handleCommand">
            <div class="user-chip">
              <el-avatar :size="34">{{ merchant.username?.slice(0, 1)?.toUpperCase() || 'M' }}</el-avatar>
              <span>{{ merchant.username || 'merchant' }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">店铺信息</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <router-view class="view" />
    </main>
  </div>
</template>

<script setup>
import { markRaw, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { merchantApi } from '../api'
import { DataBoard, Goods, Tickets, Refresh, ChatDotRound, Star, Shop, Van, Setting } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const merchant = reactive({})
const menus = [
  { path: '/dashboard', label: '经营概览', icon: markRaw(DataBoard) },
  { path: '/products', label: '商品管理', icon: markRaw(Goods) },
  { path: '/orders', label: '订单发货', icon: markRaw(Van) },
  { path: '/aftersales', label: '售后处理', icon: markRaw(Tickets) },
  { path: '/reviews', label: '评价管理', icon: markRaw(Star) },
  { path: '/service', label: '在线客服', icon: markRaw(ChatDotRound) },
  { path: '/profile', label: '店铺信息', icon: markRaw(Setting) }
]

const loadInfo = async () => {
  Object.assign(merchant, await merchantApi.info())
  localStorage.setItem('merchant_info', JSON.stringify(merchant))
}

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('merchant_token')
    localStorage.removeItem('merchant_info')
    router.push('/login')
  } else {
    router.push('/profile')
  }
}

onMounted(loadInfo)
</script>

<style scoped>
.shell { min-height: 100vh; display: grid; grid-template-columns: 250px 1fr; gap: 20px; padding: 20px; }
.sidebar { position: sticky; top: 20px; height: calc(100vh - 40px); padding: 18px; }
.logo { display: flex; gap: 12px; align-items: center; padding-bottom: 18px; border-bottom: 1px solid var(--ios-border); }
.logo-icon { width: 44px; height: 44px; border-radius: 14px; display: grid; place-items: center; color: white; background: var(--ios-blue); }
.logo strong { display: block; }
.logo span { display: block; margin-top: 2px; color: var(--ios-muted); font-size: 12px; }
nav { display: grid; gap: 8px; margin-top: 18px; }
.nav-item { display: flex; align-items: center; gap: 10px; padding: 12px 14px; border-radius: 14px; color: #3a3a3c; }
.nav-item.router-link-active { color: var(--ios-blue); background: rgba(10,132,255,.12); font-weight: 700; }
.content { min-width: 0; }
.topbar { height: 82px; padding: 16px 20px; display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.eyebrow { color: var(--ios-muted); font-size: 12px; }
h2 { margin: 4px 0 0; font-size: 24px; }
.top-actions { display: flex; align-items: center; gap: 12px; }
.user-chip { display: flex; align-items: center; gap: 9px; cursor: pointer; }
@media (max-width: 900px) {
  .shell { grid-template-columns: 1fr; }
  .sidebar { position: static; height: auto; }
  nav { grid-template-columns: repeat(2, 1fr); }
}
</style>
