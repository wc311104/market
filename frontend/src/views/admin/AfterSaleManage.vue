<template>
  <div class="admin-page aftersale-manage">
    <div class="page-header glass-panel">
      <div>
        <h2>售后管理</h2>
        <p>查看售后申请、凭证和处理结果。</p>
      </div>
      <el-select v-model="query.status" placeholder="全部状态" clearable @change="reload" style="width: 180px;">
        <el-option label="待处理" :value="0" />
        <el-option label="已同意" :value="1" />
        <el-option label="已拒绝" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
    </div>

    <el-card>
      <el-table :data="rows" v-loading="loading" border>
        <el-table-column prop="aftersaleNo" label="售后单号" min-width="190" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="goodsName" label="商品" min-width="160" />
        <el-table-column prop="aftersaleType" label="类型" width="100">
          <template #default="{ row }">{{ typeText(row.aftersaleType) }}</template>
        </el-table-column>
        <el-table-column prop="refundAmount" label="退款金额" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag :type="statusType(row.aftersaleStatus)">{{ statusText(row.aftersaleStatus) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="openDetail(row)">详情</el-button>
            <el-button text type="success" :disabled="row.aftersaleStatus !== 0" @click="handle(row, 1)">同意</el-button>
            <el-button text type="danger" :disabled="row.aftersaleStatus !== 0" @click="handle(row, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next, sizes"
          @current-change="load"
          @size-change="reload"
        />
      </div>
    </el-card>

    <el-drawer v-model="drawerVisible" title="售后详情" size="40%">
      <el-descriptions :column="1" border v-if="current">
        <el-descriptions-item label="售后单号">{{ current.aftersaleNo }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ current.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="原因">{{ current.aftersaleReason }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ current.aftersaleDescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注">{{ current.handleRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminAftersales, getAdminAftersaleDetail, handleAdminAftersale } from '../../api/admin'
import { formatDate } from '../../utils'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const drawerVisible = ref(false)
const current = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10, status: '' })

const statusText = (status) => ({ 0: '待处理', 1: '已同意', 2: '已拒绝', 3: '已完成', 4: '已取消' }[status] || '未知')
const statusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'info' }[status] || 'info')
const typeText = (type) => ({ 1: '退款', 2: '退货退款', 3: '换货' }[type] || '未知')

const load = async () => {
  loading.value = true
  try {
    const res = await getAdminAftersales({ ...query, status: query.status === '' ? undefined : query.status })
    rows.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const reload = () => {
  query.pageNum = 1
  load()
}

const openDetail = async (row) => {
  current.value = await getAdminAftersaleDetail(row.id)
  drawerVisible.value = true
}

const handle = async (row, status) => {
  const action = status === 1 ? '同意' : '拒绝'
  const result = await ElMessageBox.prompt(`请输入${action}原因`, '售后处理', {
    confirmButtonText: action,
    cancelButtonText: '取消',
    inputPlaceholder: '请填写处理说明'
  })
  await handleAdminAftersale(row.id, { status, remark: result.value })
  ElMessage.success('处理成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 22px;
}

.page-header h2 {
  margin: 0;
}

.page-header p {
  margin: 6px 0 0;
  color: var(--text-secondary);
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
