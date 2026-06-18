<template>
  <div class="admin-page coupon-manage">
    <div class="page-header glass-panel">
      <div>
        <h2>优惠券管理</h2>
        <p>统一发布满减券和折扣券，删除会走后端逻辑删除。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">发布优惠券</el-button>
    </div>

    <el-card>
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="全部状态" clearable @change="reload">
          <el-option label="未开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结束" :value="2" />
        </el-select>
        <el-button :icon="Refresh" @click="reload">刷新</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" border>
        <el-table-column prop="name" label="优惠券名称" min-width="160" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag>{{ row.type === 2 ? '折扣券' : '满减券' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠" width="140">
          <template #default="{ row }">
            {{ row.type === 2 ? `${Number(row.discountRate || 0) * 10}折` : `减 ¥${row.discountAmount || 0}` }}
          </template>
        </el-table-column>
        <el-table-column label="门槛" width="120">
          <template #default="{ row }">满 ¥{{ row.minAmount || 0 }}</template>
        </el-table-column>
        <el-table-column prop="totalCount" label="发行量" width="100" />
        <el-table-column label="已领/已用" width="120">
          <template #default="{ row }">{{ row.receivedCount || 0 }} / {{ row.usedCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="有效期" min-width="220">
          <template #default="{ row }">{{ formatDate(row.startTime) }} 至 {{ formatDate(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑优惠券' : '发布优惠券'" width="620px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：夏日满减券" />
        </el-form-item>
        <el-form-item label="券类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">满减券</el-radio>
            <el-radio :value="2">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 1" label="优惠金额" prop="discountAmount">
          <el-input-number v-model="form.discountAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item v-else label="折扣率" prop="discountRate">
          <el-input-number v-model="form.discountRate" :min="0.1" :max="1" :step="0.05" :precision="2" />
          <span class="form-tip">0.85 表示 8.5 折</span>
        </el-form-item>
        <el-form-item label="最低消费" prop="minAmount">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="发行数量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number v-model="form.limitPerUser" :min="1" />
        </el-form-item>
        <el-form-item label="有效期" prop="timeRange">
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="填写使用说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addCoupon, deleteCoupon, getCouponList, updateCoupon } from '../../api/coupon'
import { formatDate } from '../../utils'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const rows = ref([])
const total = ref(0)
const formRef = ref(null)
const timeRange = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, status: '' })
const form = reactive({})
const rules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择券类型', trigger: 'change' }],
  minAmount: [{ required: true, message: '请填写最低消费', trigger: 'change' }],
  totalCount: [{ required: true, message: '请填写发行数量', trigger: 'change' }]
}

const statusText = (status) => ({ 0: '未开始', 1: '进行中', 2: '已结束' }[status] || '未知')
const statusType = (status) => ({ 0: 'info', 1: 'success', 2: 'warning' }[status] || 'info')

const resetForm = (row = {}) => {
  Object.assign(form, {
    id: row.id,
    name: row.name || '',
    type: row.type || 1,
    discountAmount: row.discountAmount ?? 10,
    discountRate: row.discountRate ?? 0.9,
    minAmount: row.minAmount ?? 99,
    totalCount: row.totalCount ?? 100,
    receivedCount: row.receivedCount ?? 0,
    usedCount: row.usedCount ?? 0,
    limitPerUser: row.limitPerUser ?? 1,
    useScope: row.useScope ?? 1,
    status: row.status ?? 1,
    description: row.description || ''
  })
  timeRange.value = row.startTime && row.endTime ? [row.startTime, row.endTime] : []
}

const load = async () => {
  loading.value = true
  try {
    const res = await getCouponList({ ...query, status: query.status === '' ? undefined : query.status })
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

const openDialog = (row) => {
  resetForm(row)
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate()
  if (!timeRange.value?.length) {
    ElMessage.warning('请选择有效期')
    return
  }
  submitting.value = true
  try {
    const payload = { ...form, startTime: timeRange.value[0], endTime: timeRange.value[1] }
    if (payload.id) {
      await updateCoupon(payload)
    } else {
      await addCoupon(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除优惠券「${row.name}」吗？`, '删除优惠券', { type: 'warning' })
  await deleteCoupon(row.id)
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
  justify-content: space-between;
  align-items: center;
  padding: 20px 22px;
}

.page-header h2 {
  margin: 0;
}

.page-header p,
.form-tip {
  color: var(--text-secondary);
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
