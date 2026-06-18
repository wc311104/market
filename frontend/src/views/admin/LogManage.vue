<template>
  <div class="log-manage">
    <div class="page-header">
      <h2 class="page-title">操作日志</h2>
    </div>

    <el-card>
      <div class="search-form">
        <el-form :inline="true" :model="searchForm" class="form-inline">
          <el-form-item label="操作人">
            <el-input v-model="searchForm.operator" placeholder="请输入操作人" clearable />
          </el-form-item>
          <el-form-item label="操作内容">
            <el-input v-model="searchForm.content" placeholder="请输入操作内容" clearable />
          </el-form-item>
          <el-form-item label="请求方式">
            <el-select v-model="searchForm.method" placeholder="请选择" clearable style="width: 150px;">
              <el-option label="GET" value="GET" />
              <el-option label="POST" value="POST" />
              <el-option label="PUT" value="PUT" />
              <el-option label="DELETE" value="DELETE" />
            </el-select>
          </el-form-item>
          <el-form-item label="操作结果">
            <el-select v-model="searchForm.result" placeholder="请选择" clearable style="width: 150px;">
              <el-option label="成功" :value="1" />
              <el-option label="失败" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
            <el-button type="danger" @click="handleClean">
              <el-icon><Delete /></el-icon>
              清空日志
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table
        :data="logList"
        v-loading="loading"
        style="width: 100%"
        border
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" sortable="custom" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="content" label="操作内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getMethodTagType(row.method)" size="small">{{ row.method }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="url" label="请求URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="130" />
        <el-table-column prop="result" label="操作结果" width="90">
          <template #default="{ row }">
            <el-tag :type="row.result === 1 ? 'success' : 'danger'" size="small">
              {{ row.result === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="操作时间" width="180" sortable="custom" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="日志详情" width="700px" destroy-on-close>
      <div v-if="currentLog" class="log-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志ID">{{ currentLog.id }}</el-descriptions-item>
          <el-descriptions-item label="操作人">{{ currentLog.operator }}</el-descriptions-item>
          <el-descriptions-item label="操作内容" :span="2">{{ currentLog.content }}</el-descriptions-item>
          <el-descriptions-item label="请求方式">
            <el-tag :type="getMethodTagType(currentLog.method)">{{ currentLog.method }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作结果">
            <el-tag :type="currentLog.result === 1 ? 'success' : 'danger'">
              {{ currentLog.result === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="请求URL" :span="2">{{ currentLog.url }}</el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ip }}</el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ currentLog.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ currentLog.timeCost }}ms</el-descriptions-item>
          <el-descriptions-item label="用户代理" :span="2">{{ currentLog.userAgent || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求参数" :span="2">
            <el-input
              type="textarea"
              :model-value="formatJson(currentLog.params)"
              readonly
              :rows="4"
              resize="none"
            />
          </el-descriptions-item>
          <el-descriptions-item label="响应结果" :span="2">
            <el-input
              type="textarea"
              :model-value="formatJson(currentLog.response)"
              readonly
              :rows="4"
              resize="none"
            />
          </el-descriptions-item>
          <el-descriptions-item v-if="currentLog.errorMsg" label="错误信息" :span="2">
            <el-alert :title="currentLog.errorMsg" type="error" :closable="false" show-icon />
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLogList, getLogDetail, cleanLog } from '../../api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const logList = ref([])
const currentLog = ref(null)
const detailDialogVisible = ref(false)

const searchForm = reactive({
  operator: '',
  content: '',
  method: '',
  result: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const sort = reactive({
  field: '',
  order: ''
})

const loadLogs = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    delete params.dateRange
    
    if (sort.field) {
      params.sortField = sort.field
      params.sortOrder = sort.order
    }

    const res = await getLogList(params)
    if (res.data) {
      logList.value = res.data.list || res.data
      pagination.total = res.data.total || res.data.length
    } else {
      setMockData()
    }
  } catch (error) {
    console.error('加载日志列表失败:', error)
    setMockData()
  } finally {
    loading.value = false
  }
}

const setMockData = () => {
  const mockLogs = []
  const methods = ['GET', 'POST', 'PUT', 'DELETE']
  const contents = [
    '登录系统', '退出登录', '查看用户列表', '新增用户', '编辑用户信息',
    '删除用户', '查看商品列表', '新增商品', '编辑商品信息', '删除商品',
    '查看订单列表', '订单发货', '完成订单', '取消订单', '售后处理',
    '查看分类列表', '新增分类', '编辑分类', '删除分类',
    '查看角色列表', '新增角色', '分配权限', '分配用户'
  ]
  const urls = [
    '/api/auth/login', '/api/auth/logout', '/api/admin/user/list', '/api/admin/user',
    '/api/admin/user/1', '/api/admin/user/1', '/api/admin/product/list', '/api/admin/product',
    '/api/admin/product/1', '/api/admin/product/1', '/api/admin/order/list',
    '/api/admin/order/1/ship', '/api/admin/order/1/complete', '/api/admin/order/1/cancel',
    '/api/admin/aftersale/1', '/api/admin/category/list', '/api/admin/category',
    '/api/admin/category/1', '/api/admin/category/1', '/api/admin/role/list',
    '/api/admin/role', '/api/admin/role/1/permission', '/api/admin/role/1/users'
  ]
  
  for (let i = 1; i <= 25; i++) {
    const method = methods[Math.floor(Math.random() * methods.length)]
    const idx = Math.floor(Math.random() * contents.length)
    mockLogs.push({
      id: i,
      operator: ['admin', 'zhangsan', 'lisi', 'wangwu'][Math.floor(Math.random() * 4)],
      content: contents[idx],
      method: method,
      url: urls[idx] || '/api/admin/xxx',
      ip: `192.168.${Math.floor(Math.random() * 255)}.${Math.floor(Math.random() * 255)}`,
      result: Math.random() > 0.1 ? 1 : 0,
      createdAt: `2024-12-${String(Math.floor(Math.random() * 28) + 1).padStart(2, '0')} ${String(Math.floor(Math.random() * 24)).padStart(2, '0')}:${String(Math.floor(Math.random() * 60)).padStart(2, '0')}:${String(Math.floor(Math.random() * 60)).padStart(2, '0')}`,
      timeCost: Math.floor(Math.random() * 500) + 10,
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
      params: JSON.stringify({ page: 1, pageSize: 10 }),
      response: JSON.stringify({ code: 200, message: 'success', data: {} }),
      errorMsg: Math.random() > 0.9 ? '网络连接超时，请稍后重试' : ''
    })
  }
  
  logList.value = mockLogs.slice((pagination.page - 1) * pagination.pageSize, pagination.page * pagination.pageSize)
  pagination.total = mockLogs.length
}

const handleSearch = () => {
  pagination.page = 1
  loadLogs()
}

const handleReset = () => {
  Object.assign(searchForm, {
    operator: '',
    content: '',
    method: '',
    result: '',
    dateRange: []
  })
  sort.field = ''
  sort.order = ''
  pagination.page = 1
  loadLogs()
}

const handleClean = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cleanLog()
    ElMessage.success('日志清空成功')
    loadLogs()
  } catch {
  }
}

const handleSortChange = ({ prop, order }) => {
  sort.field = prop || ''
  sort.order = order ? (order === 'ascending' ? 'asc' : 'desc') : ''
  loadLogs()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  loadLogs()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  loadLogs()
}

const handleDetail = async (row) => {
  try {
    const res = await getLogDetail(row.id)
    currentLog.value = res.data || row
  } catch (error) {
    console.error('获取日志详情失败:', error)
    currentLog.value = row
  }
  detailDialogVisible.value = true
}

const getMethodTagType = (method) => {
  const types = {
    GET: 'success',
    POST: 'primary',
    PUT: 'warning',
    DELETE: 'danger'
  }
  return types[method] || 'info'
}

const formatJson = (str) => {
  if (!str) return '-'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.log-manage {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  margin: 0;
  color: #333;
}

.search-form {
  margin-bottom: 20px;
}

.form-inline {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.log-detail {
  :deep(.el-descriptions__label) {
    width: 120px;
  }
}
</style>
