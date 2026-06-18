<template>
  <section>
    <h1 class="page-title">经营概览</h1>
    <div class="stats">
      <div v-for="item in statCards" :key="item.label" class="stat glass-panel">
        <el-icon :style="{ color: item.color }"><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>
    <div class="grid">
      <div class="glass-panel panel">
        <div class="panel-title">待办事项</div>
        <el-timeline>
          <el-timeline-item type="primary">待审核售后 {{ pendingAftersales }} 单</el-timeline-item>
          <el-timeline-item type="success">待发货订单 {{ waitingShip }} 单</el-timeline-item>
          <el-timeline-item type="warning">待审核商品 {{ pendingProducts }} 件</el-timeline-item>
        </el-timeline>
      </div>
      <div class="glass-panel panel">
        <div class="panel-title">经营提醒</div>
        <p>商品上架需要管理员审核；发货时请填写物流单号并二次确认；拒绝售后必须填写原因。</p>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, markRaw, onMounted, ref } from 'vue'
import { Goods, Tickets, Van, Star } from '@element-plus/icons-vue'
import { merchantApi } from '../api'

const products = ref([])
const orders = ref([])
const aftersales = ref([])
const reviews = ref([])

const pendingProducts = computed(() => products.value.filter(i => i.reviewStatus === 0).length)
const waitingShip = computed(() => orders.value.filter(i => i.orderStatus === 1).length)
const pendingAftersales = computed(() => aftersales.value.filter(i => i.aftersaleStatus === 0).length)
const statCards = computed(() => [
  { label: '商品数量', value: products.value.length, icon: markRaw(Goods), color: 'var(--ios-blue)' },
  { label: '待发货', value: waitingShip.value, icon: markRaw(Van), color: 'var(--ios-green)' },
  { label: '售后待审', value: pendingAftersales.value, icon: markRaw(Tickets), color: 'var(--ios-orange)' },
  { label: '评价数量', value: reviews.value.length, icon: markRaw(Star), color: 'var(--ios-purple)' }
])

onMounted(async () => {
  const [p, o, a, r] = await Promise.all([
    merchantApi.products({ pageSize: 100 }),
    merchantApi.orders({ pageSize: 100 }),
    merchantApi.aftersales(),
    merchantApi.reviews()
  ])
  products.value = p.records || []
  orders.value = o.records || []
  aftersales.value = a || []
  reviews.value = r || []
})
</script>

<style scoped>
.stats { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.stat { padding: 20px; display: grid; gap: 8px; }
.stat .el-icon { font-size: 30px; }
.stat span { color: var(--ios-muted); }
.stat strong { font-size: 30px; }
.grid { display: grid; grid-template-columns: 1.2fr .8fr; gap: 16px; margin-top: 16px; }
.panel { padding: 22px; }
.panel-title { font-weight: 760; margin-bottom: 14px; }
p { color: var(--ios-muted); line-height: 1.8; }
@media (max-width: 900px) { .stats, .grid { grid-template-columns: 1fr; } }
</style>
