<template>
  <div class="order-manage">
    <div class="page-header">
      <h2 class="page-title">订单管理</h2>
    </div>
    
    <el-card>
      <div class="filter-bar">
        <div class="filter-left">
          <el-input v-model="searchForm.orderNo" placeholder="订单号" clearable @keyup.enter="loadOrders" style="width: 180px;">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-input v-model="searchForm.username" placeholder="用户名" clearable @keyup.enter="loadOrders" style="width: 150px;" />
          <el-select v-model="searchForm.status" placeholder="订单状态" clearable @change="loadOrders" style="width: 140px;">
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
            <el-option label="售后中" :value="5" />
          </el-select>
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 280px;"
          />
          <el-button type="primary" icon="Search" @click="loadOrders">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </div>
        <div class="filter-right">
          <el-button type="success" icon="Download" @click="handleExport">导出订单</el-button>
        </div>
      </div>

      <el-table 
        :data="orders" 
        v-loading="loading" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="用户" width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="28" :src="row.userAvatar">
                {{ row.username?.charAt(0)?.toUpperCase() }}
              </el-avatar>
              <span class="username">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="250">
          <template #default="{ row }">
            <div class="product-info" v-for="item in row.items?.slice(0, 2)" :key="item.id">
              <el-image :src="item.image" :preview-src-list="[item.image]" fit="cover" class="product-image" />
              <div class="product-detail">
                <p class="product-name">{{ item.name }}</p>
                <p class="product-spec">¥{{ item.price }} x {{ item.quantity }}</p>
              </div>
            </div>
            <div v-if="row.items?.length > 2" class="more-products">
              等 {{ row.items.length }} 件商品
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" sortable>
          <template #default="{ row }">
            <span class="total-price">¥{{ row.amount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.payMethod === 1" type="success" size="small">微信支付</el-tag>
            <el-tag v-else-if="row.payMethod === 2" type="primary" size="small">支付宝</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" sortable>
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="success" text @click="handleShip(row)">发货</el-button>
            <el-button v-if="row.status === 2" type="warning" text @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status === 0" type="danger" text @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 5" type="warning" text @click="handleRefund(row)">售后处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadOrders"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="700px" destroy-on-close>
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="下单用户">{{ currentOrder.username }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="total-price">¥{{ currentOrder.amount?.toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            <el-tag v-if="currentOrder.payMethod === 1" type="success" size="small">微信支付</el-tag>
            <el-tag v-else-if="currentOrder.payMethod === 2" type="primary" size="small">支付宝</el-tag>
            <span v-else>未支付</span>
          </el-descriptions-item>
          <el-descriptions-item label="支付时间">
            {{ currentOrder.payTime ? formatDate(currentOrder.payTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="下单时间" :span="2">
            {{ formatDate(currentOrder.createTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <h3 class="section-title">商品列表</h3>
        <el-table :data="currentOrder.items" style="width: 100%" size="small" border>
          <el-table-column label="商品图片" width="80">
            <template #default="{ row }">
              <el-image :src="row.image" :preview-src-list="[row.image]" fit="cover" class="product-image-small" />
            </template>
          </el-table-column>
          <el-table-column prop="name" label="商品名称" />
          <el-table-column prop="spec" label="规格" width="100" />
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="小计" width="100">
            <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
        </el-table>

        <h3 class="section-title">收货信息</h3>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ currentOrder.receiverAddress }}</el-descriptions-item>
        </el-descriptions>

        <h3 class="section-title">物流信息</h3>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="物流公司">
            <el-input v-if="currentOrder.status >= 2 && editMode" v-model="logisticsForm.company" placeholder="请输入物流公司" size="small" />
            <span v-else>{{ currentOrder.logisticsCompany || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="物流单号">
            <el-input v-if="currentOrder.status >= 2 && editMode" v-model="logisticsForm.trackingNo" placeholder="请输入物流单号" size="small" />
            <span v-else>{{ currentOrder.trackingNo || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="发货时间" :span="2">
            {{ currentOrder.shipTime ? formatDate(currentOrder.shipTime) : '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentOrder.status === 1" class="ship-form">
          <el-form :model="shipForm" :rules="shipRules" ref="shipFormRef" label-width="80px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="物流公司" prop="company">
                  <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width: 100%;">
                    <el-option label="顺丰速运" value="顺丰速运" />
                    <el-option label="京东物流" value="京东物流" />
                    <el-option label="中通快递" value="中通快递" />
                    <el-option label="圆通速递" value="圆通速递" />
                    <el-option label="申通快递" value="申通快递" />
                    <el-option label="韵达快递" value="韵达快递" />
                    <el-option label="极兔速递" value="极兔速递" />
                    <el-option label="邮政EMS" value="邮政EMS" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="物流单号" prop="trackingNo">
                  <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button v-if="currentOrder?.status === 1" type="success" :loading="shipLoading" @click="submitShip">确认发货</el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="refundVisible" title="售后处理" width="500px">
      <div v-if="currentOrder" class="refund-detail">
        <el-alert :title="`退款金额：¥${currentOrder.amount?.toFixed(2)}`" type="warning" :closable="false" style="margin-bottom: 20px;" />
        <el-form :model="refundForm" :rules="refundRules" ref="refundFormRef" label-width="80px">
          <el-form-item label="处理结果" prop="result">
            <el-radio-group v-model="refundForm.result">
              <el-radio :value="1">同意退款</el-radio>
              <el-radio :value="2">拒绝退款</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="refundForm.remark" type="textarea" :rows="3" placeholder="请输入处理备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" :loading="refundLoading" @click="submitRefund">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getOrderList, getOrderDetail, updateOrderStatus, exportOrders } from '../../api/order'
import { formatDate } from '../../utils'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const shipLoading = ref(false)
const refundLoading = ref(false)
const orders = ref([])
const selectedOrders = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const editMode = ref(false)

const searchForm = reactive({
  orderNo: '',
  username: '',
  status: '',
  dateRange: []
})

const detailVisible = ref(false)
const refundVisible = ref(false)
const currentOrder = ref(null)
const shipFormRef = ref(null)
const refundFormRef = ref(null)

const shipForm = reactive({
  company: '',
  trackingNo: ''
})

const logisticsForm = reactive({
  company: '',
  trackingNo: ''
})

const refundForm = reactive({
  result: 1,
  remark: ''
})

const shipRules = {
  company: [{ required: true, message: '请选择物流公司', trigger: 'change' }],
  trackingNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

const refundRules = {
  result: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  remark: [{ required: true, message: '请输入处理备注', trigger: 'blur' }]
}

const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '已支付', type: 'primary' },
  2: { text: '已发货', type: 'info' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'danger' },
  5: { text: '售后中', type: 'warning' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const handleSelectionChange = (val) => {
  selectedOrders.value = val
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      orderNo: searchForm.orderNo,
      username: searchForm.username,
      status: searchForm.status
    }
    if (searchForm.dateRange?.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await getOrderList(params)
    orders.value = res.data?.list || mockOrders
    total.value = res.data?.total || mockOrders.length
  } catch (error) {
    console.error('加载订单列表失败:', error)
    orders.value = mockOrders
    total.value = mockOrders.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  page.value = 1
  loadOrders()
}

const resetSearch = () => {
  searchForm.orderNo = ''
  searchForm.username = ''
  searchForm.status = ''
  searchForm.dateRange = []
  loadOrders()
}

const handleDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data || row
  } catch (error) {
    currentOrder.value = row
  }
  editMode.value = false
  detailVisible.value = true
}

const handleShip = (row) => {
  currentOrder.value = row
  Object.assign(shipForm, {
    company: '',
    trackingNo: ''
  })
  detailVisible.value = true
}

const submitShip = async () => {
  if (!shipFormRef.value) return
  
  try {
    await shipFormRef.value.validate()
    shipLoading.value = true
    await updateOrderStatus(currentOrder.value.id, 2, shipForm)
    ElMessage.success('发货成功')
    detailVisible.value = false
    loadOrders()
  } catch (error) {
    console.error('发货失败:', error)
  } finally {
    shipLoading.value = false
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要将订单 "${row.orderNo}" 标记为已完成吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await updateOrderStatus(row.id, 3)
    ElMessage.success('订单已完成')
    loadOrders()
  } catch {
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要取消订单 "${row.orderNo}" 吗？`, '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await updateOrderStatus(row.id, 4)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch {
  }
}

const handleRefund = (row) => {
  currentOrder.value = row
  Object.assign(refundForm, {
    result: 1,
    remark: ''
  })
  refundVisible.value = true
}

const submitRefund = async () => {
  if (!refundFormRef.value) return
  
  try {
    await refundFormRef.value.validate()
    refundLoading.value = true
    const status = refundForm.result === 1 ? 6 : 1
    await updateOrderStatus(currentOrder.value.id, status, { remark: refundForm.remark })
    ElMessage.success(refundForm.result === 1 ? '退款成功' : '已拒绝退款')
    refundVisible.value = false
    loadOrders()
  } catch (error) {
    console.error('售后处理失败:', error)
  } finally {
    refundLoading.value = false
  }
}

const handleExport = async () => {
  try {
    await ElMessageBox.confirm('确定要导出订单列表吗？', '提示', {
      confirmButtonText: '确定导出',
      cancelButtonText: '取消',
      type: 'info'
    })
    const params = {
      orderNo: searchForm.orderNo,
      username: searchForm.username,
      status: searchForm.status
    }
    if (searchForm.dateRange?.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await exportOrders(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `订单列表_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

const mockOrders = [
  { 
    id: 1, 
    orderNo: 'ORD2024011500001', 
    username: 'zhangsan', 
    userAvatar: '', 
    amount: 12999, 
    status: 2, 
    payMethod: 1,
    createTime: Date.now() - 3600000,
    payTime: Date.now() - 3500000,
    shipTime: Date.now() - 1800000,
    receiverName: '张三',
    receiverPhone: '13800138001',
    receiverAddress: '北京市朝阳区xxx街道xxx小区1号楼101室',
    logisticsCompany: '顺丰速运',
    trackingNo: 'SF1234567890',
    items: [
      { id: 1, name: 'iPhone 15 Pro Max 256GB', price: 9999, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo&image_size=square', spec: '黑色' },
      { id: 2, name: 'AirPods Pro 2代', price: 1899, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20wireless%20earbuds%20product%20photo&image_size=square', spec: '白色' }
    ]
  },
  { 
    id: 2, 
    orderNo: 'ORD2024011500002', 
    username: 'lisi', 
    userAvatar: '', 
    amount: 17999, 
    status: 1, 
    payMethod: 2,
    createTime: Date.now() - 7200000,
    payTime: Date.now() - 7100000,
    receiverName: '李四',
    receiverPhone: '13800138002',
    receiverAddress: '上海市浦东新区xxx路xxx号',
    items: [
      { id: 3, name: 'MacBook Pro 14寸 M3 Pro', price: 17999, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo&image_size=square', spec: '深空灰/18GB/512GB' }
    ]
  },
  { 
    id: 3, 
    orderNo: 'ORD2024011500003', 
    username: 'wangwu', 
    userAvatar: '', 
    amount: 4599, 
    status: 3, 
    payMethod: 1,
    createTime: Date.now() - 86400000,
    payTime: Date.now() - 86300000,
    shipTime: Date.now() - 82800000,
    receiverName: '王五',
    receiverPhone: '13800138003',
    receiverAddress: '广州市天河区xxx街xxx号',
    logisticsCompany: '京东物流',
    trackingNo: 'JD9876543210',
    items: [
      { id: 4, name: 'iPad Air 5代 256GB', price: 5499, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Air%20tablet%20product%20photo&image_size=square', spec: '星光色' }
    ]
  },
  { 
    id: 4, 
    orderNo: 'ORD2024011500004', 
    username: 'zhaoliu', 
    userAvatar: '', 
    amount: 259, 
    status: 0, 
    payMethod: null,
    createTime: Date.now() - 14400000,
    receiverName: '赵六',
    receiverPhone: '13800138004',
    receiverAddress: '深圳市南山区xxx科技园xxx栋',
    items: [
      { id: 5, name: '三只松鼠 坚果大礼包', price: 199, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=mixed%20nuts%20gift%20box%20product%20photo&image_size=square', spec: '1.5kg' }
    ]
  },
  { 
    id: 5, 
    orderNo: 'ORD2024011500005', 
    username: 'qianqi', 
    userAvatar: '', 
    amount: 1899, 
    status: 5, 
    payMethod: 1,
    createTime: Date.now() - 172800000,
    payTime: Date.now() - 172700000,
    shipTime: Date.now() - 169200000,
    receiverName: '钱七',
    receiverPhone: '13800138005',
    receiverAddress: '杭州市西湖区xxx路xxx号',
    logisticsCompany: '中通快递',
    trackingNo: 'ZT1122334455',
    items: [
      { id: 6, name: 'Nike Air Max 270 运动鞋', price: 1199, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Nike%20Air%20Max%20270%20sneakers%20product%20photo&image_size=square', spec: '黑色/42码' }
    ]
  },
  { 
    id: 6, 
    orderNo: 'ORD2024011500006', 
    username: 'sunba', 
    userAvatar: '', 
    amount: 3299, 
    status: 2, 
    payMethod: 2,
    createTime: Date.now() - 21600000,
    payTime: Date.now() - 21500000,
    shipTime: Date.now() - 18000000,
    receiverName: '孙八',
    receiverPhone: '13800138006',
    receiverAddress: '成都市武侯区xxx街道xxx号',
    logisticsCompany: '圆通速递',
    trackingNo: 'YT5566778899',
    items: [
      { id: 7, name: 'Sony WH-1000XM5 降噪耳机', price: 2699, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20product%20photo&image_size=square', spec: '黑色' }
    ]
  },
  { 
    id: 7, 
    orderNo: 'ORD2024011500007', 
    username: 'zhoujiu', 
    userAvatar: '', 
    amount: 799, 
    status: 4, 
    payMethod: 1,
    createTime: Date.now() - 25200000,
    payTime: Date.now() - 25100000,
    receiverName: '周九',
    receiverPhone: '13800138007',
    receiverAddress: '武汉市洪山区xxx大学xxx宿舍',
    items: [
      { id: 8, name: 'Levi\'s 501 经典牛仔裤', price: 799, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Levi%27s%20501%20jeans%20product%20photo&image_size=square', spec: '深蓝色/32码' }
    ]
  },
  { 
    id: 8, 
    orderNo: 'ORD2024011500008', 
    username: 'wushi', 
    userAvatar: '', 
    amount: 5999, 
    status: 3, 
    payMethod: 1,
    createTime: Date.now() - 28800000,
    payTime: Date.now() - 28700000,
    shipTime: Date.now() - 25200000,
    receiverName: '吴十',
    receiverPhone: '13800138008',
    receiverAddress: '南京市鼓楼区xxx路xxx号',
    logisticsCompany: '顺丰速运',
    trackingNo: 'SF9988776655',
    items: [
      { id: 9, name: 'Dyson V15 无线吸尘器', price: 4999, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Dyson%20V15%20vacuum%20cleaner%20product%20photo&image_size=square', spec: '紫色' }
    ]
  },
  { 
    id: 9, 
    orderNo: 'ORD2024011500009', 
    username: 'zhengshi', 
    userAvatar: '', 
    amount: 159, 
    status: 0, 
    payMethod: null,
    createTime: Date.now() - 32400000,
    receiverName: '郑十一',
    receiverPhone: '13800138009',
    receiverAddress: '西安市雁塔区xxx街xxx号',
    items: [
      { id: 10, name: '三只松鼠 每日坚果', price: 159, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=daily%20nuts%20package%20product%20photo&image_size=square', spec: '30包/750g' }
    ]
  },
  { 
    id: 10, 
    orderNo: 'ORD2024011500010', 
    username: 'wangshier', 
    userAvatar: '', 
    amount: 2199, 
    status: 1, 
    payMethod: 2,
    createTime: Date.now() - 36000000,
    payTime: Date.now() - 35900000,
    receiverName: '王十二',
    receiverPhone: '13800138010',
    receiverAddress: '天津市和平区xxx路xxx号',
    items: [
      { id: 11, name: 'SK-II 神仙水 230ml', price: 1590, quantity: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=SK-II%20facial%20treatment%20essence%20product%20photo&image_size=square', spec: '230ml' }
    ]
  }
]

loadOrders()
</script>

<style scoped>
.order-manage {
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

.filter-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-left {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-right {
  display: flex;
  gap: 10px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 14px;
  color: #303133;
}

.product-info {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 5px 0;
}

.product-image {
  width: 50px;
  height: 50px;
  border-radius: 4px;
}

.product-image-small {
  width: 40px;
  height: 40px;
  border-radius: 4px;
}

.product-detail {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-spec {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.more-products {
  font-size: 12px;
  color: #909399;
  padding: 5px 0;
}

.total-price {
  color: #f56c6c;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.order-detail {
  .section-title {
    font-size: 16px;
    margin: 20px 0 10px;
    color: #333;
    font-weight: 500;
  }
}

.ship-form {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
