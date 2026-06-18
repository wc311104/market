<template>
  <div class="admin-page merchant-manage">
    <div class="page-header glass-panel">
      <div>
        <h2>商家管理</h2>
        <p>审核入驻申请，维护平台商家状态。</p>
      </div>
      <el-segmented v-model="query.status" :options="statusOptions" @change="reload" />
    </div>

    <el-card class="data-card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索商家名/账号" clearable @keyup.enter="reload" />
        <el-button type="primary" :icon="Search" @click="reload">搜索</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="登录账号" min-width="120" />
        <el-table-column prop="storeName" label="店铺名称" min-width="160" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="手机号" width="140" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rejectReason" label="审核备注" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="success" text :disabled="row.status === 1" @click="audit(row, 1)">通过</el-button>
            <el-button type="warning" text :disabled="row.status === 2" @click="audit(row, 2)">拒绝</el-button>
            <el-button type="danger" text @click="remove(row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminMerchants, updateAdminMerchantStatus, deleteAdminMerchant } from '../../api/admin'
import { formatDate } from '../../utils'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, status: '', keyword: '' })
const statusOptions = [
  { label: '全部', value: '' },
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 }
]

const statusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已拒绝' }[status] || '未知')
const statusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info')

const load = async () => {
  loading.value = true
  try {
    const res = await getAdminMerchants({ ...query, status: query.status === '' ? undefined : query.status })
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

const audit = async (row, status) => {
  let reason = ''
  if (status === 2) {
    const result = await ElMessageBox.prompt('请输入拒绝原因', '商家审核', {
      confirmButtonText: '确认拒绝',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '拒绝原因不能为空'
    })
    reason = result.value
  } else {
    await ElMessageBox.confirm(`确定通过「${row.storeName || row.username}」的入驻申请吗？`, '商家审核')
  }
  await updateAdminMerchantStatus(row.id, { status, reason })
  ElMessage.success('审核状态已更新')
  load()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除商家「${row.storeName || row.username}」吗？`, '删除商家', { type: 'warning' })
  await deleteAdminMerchant(row.id)
  ElMessage.success('删除成功')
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
  align-items: center;
  justify-content: space-between;
  padding: 20px 22px;
}

.page-header h2 {
  margin: 0;
}

.page-header p {
  margin: 6px 0 0;
  color: var(--text-secondary);
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  max-width: 420px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
