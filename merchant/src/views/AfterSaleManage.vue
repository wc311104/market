<template>
  <section>
    <h1 class="page-title">售后处理</h1>
    <div class="glass-panel table-panel">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="aftersaleNo" label="售后单号" width="190" />
        <el-table-column prop="goodsName" label="商品" min-width="180" />
        <el-table-column prop="aftersaleReason" label="原因" min-width="160" />
        <el-table-column prop="refundAmount" label="退款金额" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><el-tag :type="row.aftersaleStatus === 0 ? 'warning' : row.aftersaleStatus === 1 ? 'success' : 'danger'">{{ statusText(row.aftersaleStatus) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="190">
          <template #default="{ row }">
            <el-button link @click="detail(row)">详情</el-button>
            <el-button v-if="row.aftersaleStatus === 0" link type="success" @click="handle(row, 1)">同意</el-button>
            <el-button v-if="row.aftersaleStatus === 0" link type="danger" @click="openReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="rejectVisible" title="拒绝售后" width="460px">
      <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { merchantApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const rows = ref([])
const loading = ref(false)
const rejectVisible = ref(false)
const current = ref(null)
const rejectReason = ref('')
const load = async () => {
  loading.value = true
  try { rows.value = await merchantApi.aftersales() } finally { loading.value = false }
}
const detail = row => {
  ElMessageBox.alert(`说明：${row.aftersaleDescription || '无'}\n凭证：${row.aftersaleImages || '无'}`, '售后详情')
}
const handle = async (row, status, remark = '') => {
  await ElMessageBox.confirm(status === 1 ? '确认同意并退款？' : '确认拒绝该售后？', '二次确认', { type: 'warning' })
  await merchantApi.handleAftersale(row.id, { status, remark })
  ElMessage.success('处理完成')
  load()
}
const openReject = row => {
  current.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}
const submitReject = async () => {
  if (!rejectReason.value.trim()) return ElMessage.warning('拒绝原因必填')
  await handle(current.value, 2, rejectReason.value)
  rejectVisible.value = false
}
const statusText = s => s === 1 ? '已通过' : s === 2 ? '已拒绝' : s === 4 ? '已取消' : '待审核'
onMounted(load)
</script>

<style scoped>.table-panel { padding: 12px; overflow: hidden; }</style>
