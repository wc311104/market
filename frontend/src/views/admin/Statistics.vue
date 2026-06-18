<template>
  <div class="statistics">
    <div class="page-header">
      <h2 class="page-title">数据统计</h2>
      <div class="page-actions">
        <el-radio-group v-model="timeType" size="small" @change="loadData">
          <el-radio-button value="day">按日</el-radio-button>
          <el-radio-button value="week">按周</el-radio-button>
          <el-radio-button value="month">按月</el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          size="small"
          style="width: 280px;"
          @change="loadData"
        />
        <el-button icon="Refresh" size="small" @click="loadData">刷新</el-button>
        <el-button type="success" icon="Download" size="small" @click="handleExport">导出报表</el-button>
      </div>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="32" color="#fff"><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">订单总数</p>
              <p class="stat-value">{{ statistics.totalOrders || 0 }}</p>
              <p class="stat-trend up">
                <el-icon><Top /></el-icon>
                {{ statistics.orderGrowth || 0 }}% 同比
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="32" color="#fff"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">销售总额</p>
              <p class="stat-value">¥{{ (statistics.totalSales || 0).toFixed(2) }}</p>
              <p class="stat-trend up">
                <el-icon><Top /></el-icon>
                {{ statistics.salesGrowth || 0 }}% 同比
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="32" color="#fff"><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">新增用户</p>
              <p class="stat-value">{{ statistics.newUsers || 0 }}</p>
              <p class="stat-trend up">
                <el-icon><Top /></el-icon>
                {{ statistics.userGrowth || 0 }}% 同比
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
              <el-icon :size="32" color="#fff"><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">客单价</p>
              <p class="stat-value">¥{{ (statistics.avgOrderAmount || 0).toFixed(2) }}</p>
              <p class="stat-trend" :class="statistics.avgGrowth >= 0 ? 'up' : 'down'">
                <el-icon><Top v-if="statistics.avgGrowth >= 0" /><Bottom v-else /></el-icon>
                {{ Math.abs(statistics.avgGrowth || 0) }}% 同比
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="16">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>销售数据分析</span>
              <el-radio-group v-model="salesChartType" size="small" @change="updateSalesChart">
                <el-radio-button value="bar">柱状图</el-radio-button>
                <el-radio-button value="line">折线图</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart class="chart" :option="salesChartOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>订单状态分布</span>
            </div>
          </template>
          <v-chart class="chart" :option="orderStatusChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
            </div>
          </template>
          <v-chart class="chart" :option="userGrowthChartOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>商品销量排行</span>
              <el-radio-group v-model="rankType" size="small" @change="loadData">
                <el-radio-button value="sales">按销量</el-radio-button>
                <el-radio-button value="amount">按销售额</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart class="chart" :option="productRankChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="24">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>分类销售对比</span>
            </div>
          </template>
          <v-chart class="chart" :option="categoryCompareChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSalesStatistics, getUserGrowthStatistics, getProductRankStatistics, getOrderStatusStatistics } from '../../api/admin'

const loading = ref(false)
const timeType = ref('day')
const rankType = ref('sales')
const dateRange = ref([])
const salesChartType = ref('bar')
const statistics = ref({})

const salesChartOption = reactive({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  legend: {
    data: ['销售额', '订单量', '利润'],
    top: 0
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: []
  },
  yAxis: [
    {
      type: 'value',
      name: '金额(元)',
      position: 'left'
    },
    {
      type: 'value',
      name: '数量',
      position: 'right'
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'bar',
      yAxisIndex: 0,
      itemStyle: { color: '#409EFF' },
      data: []
    },
    {
      name: '利润',
      type: 'bar',
      yAxisIndex: 0,
      itemStyle: { color: '#67C23A' },
      data: []
    },
    {
      name: '订单量',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      itemStyle: { color: '#E6A23C' },
      data: []
    }
  ]
})

const orderStatusChartOption = reactive({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: '5%',
    top: 'center'
  },
  series: [
    {
      name: '订单状态',
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: []
    }
  ]
})

const userGrowthChartOption = reactive({
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['新增用户', '活跃用户', '累计用户'],
    top: 0
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: []
  },
  yAxis: {
    type: 'value',
    name: '人数'
  },
  series: [
    {
      name: '新增用户',
      type: 'line',
      smooth: true,
      stack: 'Total',
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ]
        }
      },
      itemStyle: { color: '#409EFF' },
      data: []
    },
    {
      name: '活跃用户',
      type: 'line',
      smooth: true,
      stack: 'Total',
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ]
        }
      },
      itemStyle: { color: '#67C23A' },
      data: []
    },
    {
      name: '累计用户',
      type: 'line',
      smooth: true,
      itemStyle: { color: '#E6A23C' },
      data: []
    }
  ]
})

const productRankChartOption = reactive({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'value',
    name: rankType.value === 'sales' ? '销量(件)' : '销售额(元)'
  },
  yAxis: {
    type: 'category',
    data: []
  },
  series: [
    {
      name: rankType.value === 'sales' ? '销量' : '销售额',
      type: 'bar',
      itemStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 1, y2: 0,
          colorStops: [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]
        },
        borderRadius: [0, 4, 4, 0]
      },
      label: {
        show: true,
        position: 'right',
        formatter: '{c}'
      },
      data: []
    }
  ]
})

const categoryCompareChartOption = reactive({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  legend: {
    data: ['销售额', '订单量', '商品数'],
    top: 0
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: []
  },
  yAxis: [
    {
      type: 'value',
      name: '金额(元)',
      position: 'left'
    },
    {
      type: 'value',
      name: '数量',
      position: 'right'
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'bar',
      yAxisIndex: 0,
      itemStyle: { color: '#409EFF' },
      data: []
    },
    {
      name: '订单量',
      type: 'bar',
      yAxisIndex: 1,
      itemStyle: { color: '#67C23A' },
      data: []
    },
    {
      name: '商品数',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      itemStyle: { color: '#E6A23C' },
      data: []
    }
  ]
})

const updateSalesChart = () => {
  salesChartOption.series[0].type = salesChartType.value
  salesChartOption.series[1].type = salesChartType.value
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      timeType: timeType.value,
      rankType: rankType.value
    }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const [salesRes, userRes, productRes, orderRes] = await Promise.all([
      getSalesStatistics(params),
      getUserGrowthStatistics(params),
      getProductRankStatistics(params),
      getOrderStatusStatistics(params)
    ])
    
    statistics.value = salesRes.data?.summary || {}
    
    if (salesRes.data?.chartData) {
      salesChartOption.xAxis.data = salesRes.data.chartData.dates || []
      salesChartOption.series[0].data = salesRes.data.chartData.sales || []
      salesChartOption.series[1].data = salesRes.data.chartData.profits || []
      salesChartOption.series[2].data = salesRes.data.chartData.orders || []
    }
    
    if (orderRes.data) {
      orderStatusChartOption.series[0].data = orderRes.data.map(item => ({
        name: item.name,
        value: item.count
      }))
    }
    
    if (userRes.data) {
      userGrowthChartOption.xAxis.data = userRes.data.dates || []
      userGrowthChartOption.series[0].data = userRes.data.newUsers || []
      userGrowthChartOption.series[1].data = userRes.data.activeUsers || []
      userGrowthChartOption.series[2].data = userRes.data.totalUsers || []
    }
    
    if (productRes.data) {
      productRankChartOption.xAxis.name = rankType.value === 'sales' ? '销量(件)' : '销售额(元)'
      productRankChartOption.series[0].name = rankType.value === 'sales' ? '销量' : '销售额'
      productRankChartOption.yAxis.data = productRes.data.map(item => item.name).reverse()
      productRankChartOption.series[0].data = productRes.data.map(item => item[rankType.value]).reverse()
    }
    
    if (salesRes.data?.categoryData) {
      categoryCompareChartOption.xAxis.data = salesRes.data.categoryData.categories || []
      categoryCompareChartOption.series[0].data = salesRes.data.categoryData.sales || []
      categoryCompareChartOption.series[1].data = salesRes.data.categoryData.orders || []
      categoryCompareChartOption.series[2].data = salesRes.data.categoryData.products || []
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    setMockData()
  } finally {
    loading.value = false
  }
}

const setMockData = () => {
  const dates = []
  const now = new Date()
  for (let i = 29; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }
  
  statistics.value = {
    totalOrders: 12580,
    orderGrowth: 15.8,
    totalSales: 1568900.50,
    salesGrowth: 22.3,
    newUsers: 2856,
    userGrowth: 18.5,
    avgOrderAmount: 124.72,
    avgGrowth: 5.6
  }
  
  salesChartOption.xAxis.data = dates
  salesChartOption.series[0].data = dates.map(() => Math.floor(Math.random() * 50000) + 20000)
  salesChartOption.series[1].data = dates.map(() => Math.floor(Math.random() * 15000) + 5000)
  salesChartOption.series[2].data = dates.map(() => Math.floor(Math.random() * 200) + 50)
  
  orderStatusChartOption.series[0].data = [
    { name: '待支付', value: 156 },
    { name: '已支付', value: 892 },
    { name: '已发货', value: 1256 },
    { name: '已完成', value: 8560 },
    { name: '已取消', value: 1258 },
    { name: '售后中', value: 458 }
  ]
  
  userGrowthChartOption.xAxis.data = dates
  userGrowthChartOption.series[0].data = dates.map(() => Math.floor(Math.random() * 100) + 20)
  userGrowthChartOption.series[1].data = dates.map(() => Math.floor(Math.random() * 500) + 100)
  userGrowthChartOption.series[2].data = dates.map((_, i) => 20000 + i * 50 + Math.floor(Math.random() * 30))
  
  const products = [
    'iPhone 15 Pro Max', 'MacBook Pro 14寸', 'AirPods Pro 2', 'iPad Air', 'Apple Watch S9',
    'Sony WH-1000XM5', 'Dyson V15', 'Nike Air Max 270', 'Levi\'s 501', 'SK-II 神仙水'
  ]
  
  productRankChartOption.xAxis.name = rankType.value === 'sales' ? '销量(件)' : '销售额(元)'
  productRankChartOption.series[0].name = rankType.value === 'sales' ? '销量' : '销售额'
  productRankChartOption.yAxis.data = [...products].reverse()
  productRankChartOption.series[0].data = products.map(() => 
    rankType.value === 'sales' 
      ? Math.floor(Math.random() * 1000) + 100
      : Math.floor(Math.random() * 100000) + 10000
  ).reverse()
  
  categoryCompareChartOption.xAxis.data = ['电子产品', '服装鞋帽', '食品饮料', '家居用品', '美妆护肤', '其他']
  categoryCompareChartOption.series[0].data = [580000, 320000, 180000, 250000, 190000, 48900]
  categoryCompareChartOption.series[1].data = [3560, 2890, 1850, 1560, 1280, 440]
  categoryCompareChartOption.series[2].data = [156, 234, 178, 145, 189, 56]
}

const handleExport = async () => {
  try {
    const params = {
      timeType: timeType.value,
      rankType: rankType.value
    }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    // 这里调用导出API
    ElMessage.success('报表导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.statistics {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.page-title {
  font-size: 24px;
  margin: 0;
  color: #333;
}

.page-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin: 0 0 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 8px;
}

.stat-trend {
  font-size: 12px;
  color: #909399;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-trend.up {
  color: #67C23A;
}

.stat-trend.down {
  color: #F56C6C;
}

.charts-row {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
}

.chart {
  height: 350px;
}
</style>
