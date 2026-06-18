<template>
  <div class="admin-page review-manage">
    <div class="page-header glass-panel">
      <div>
        <h2>评价管理</h2>
        <p>查看用户评价并进行官方回复。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <el-card>
      <el-table :data="rows" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="goodsName" label="商品" min-width="150" show-overflow-tooltip />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="score" label="评分" width="130">
          <template #default="{ row }"><el-rate :model-value="row.score || row.rating || 5" disabled /></template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="reply" label="平台回复" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评价时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="openReply(row)">回复</el-button>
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

    <el-dialog v-model="dialogVisible" title="回复评价" width="520px">
      <el-input v-model="replyText" type="textarea" :rows="5" maxlength="300" show-word-limit />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getAdminReviews, replyAdminReview } from '../../api/admin'
import { formatDate } from '../../utils'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const rows = ref([])
const total = ref(0)
const current = ref(null)
const replyText = ref('')
const query = reactive({ pageNum: 1, pageSize: 10 })

const load = async () => {
  loading.value = true
  try {
    const res = await getAdminReviews(query)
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

const openReply = (row) => {
  current.value = row
  replyText.value = row.reply || ''
  dialogVisible.value = true
}

const submit = async () => {
  submitting.value = true
  try {
    await replyAdminReview(current.value.id, replyText.value)
    ElMessage.success('回复已保存')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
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
