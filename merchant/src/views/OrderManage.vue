<template>
  <section>
    <h1 class="page-title">订单发货</h1>
    <div class="glass-panel table-panel">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="190" />
        <el-table-column prop="receiverName" label="收货人" width="110" />
        <el-table-column prop="receiverPhone" label="电话" width="140" />
        <el-table-column prop="payAmount" label="金额" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><el-tag>{{ statusText(row.orderStatus) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="trackingNo" label="物流单号" min-width="150" />
        <el-table-column label="操作" width="190">
          <template #default="{ row }">
            <el-button v-if="row.orderStatus === 1" link type="primary" @click="openShip(row)">发货</el-button>
            <el-button v-if="row.orderStatus === 2" link type="success" @click="complete(row)">完成</el-button>
            <el-button link @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="shipVisible" title="填写物流信息" width="420px">
      <el-form :model="shipForm" label-width="90px">
        <el-form-item label="物流公司"><el-input v-model="shipForm.logisticsCompany" /></el-form-item>
        <el-form-item label="物流单号"><el-input v-model="shipForm.trackingNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="ship">确认发货</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { merchantApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const rows = ref([])
const loading = ref(false)
const current = ref(null)
const shipVisible = ref(false)
const shipForm = reactive({ logisticsCompany: '', trackingNo: '' })
const load = async () => {
  loading.value = true
  try {
    const res = await merchantApi.orders({ pageSize: 100 })
    rows.value = res.records || []
  } finally {
    loading.value = false
  }
}
const openShip = row => {
  current.value = row
  Object.assign(shipForm, { logisticsCompany: '', trackingNo: '' })
  shipVisible.value = true
}
const ship = async () => {
  if (!shipForm.trackingNo) return ElMessage.warning('请填写物流单号')
  await ElMessageBox.confirm('确认已核对订单并发货？', '二次确认', { type: 'warning' })
  await merchantApi.ship(current.value.id, shipForm)
  ElMessage.success('发货成功')
  shipVisible.value = false
  load()
}
const complete = async row => {
  await merchantApi.complete(row.id)
  ElMessage.success('订单已完成')
  load()
}
const showDetail = async row => {
  const res = await merchantApi.orderDetail(row.id)
  ElMessageBox.alert(`订单商品数：${res.items?.length || 0}`, `订单 ${row.orderNo}`)
}
const statusText = s => ['待支付', '待发货', '待收货', '已完成', '已取消', '售后中'][s] || '未知'
onMounted(load)
</script>

<style scoped>.table-panel { padding: 12px; overflow: hidden; }</style>
