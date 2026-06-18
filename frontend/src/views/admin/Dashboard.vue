﻿﻿<template>
  <div class="dashboard">
    <div class="page-header">
      <h2 class="page-title">仪表盘</h2>
      <div class="page-actions">
        <el-radio-group v-model="timeRange" size="small" @change="loadData">
          <el-radio-button value="7">近7天</el-radio-button>
          <el-radio-button value="30">近30天</el-radio-button>
          <el-radio-button value="90">近90天</el-radio-button>
        </el-radio-group>
        <el-button icon="Refresh" size="small" @click="loadData">刷新</el-button>
      </div>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" v-loading="loading">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="32" color="#fff"><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">今日订单数</p>
              <p class="stat-value">{{ statistics.todayOrders || 0 }}</p>
              <p class="stat-trend" :class="statistics.orderTrend >= 0 ? 'up' : 'down'">
                <el-icon><Top v-if="statistics.orderTrend >= 0" /><Bottom v-else /></el-icon>
                {{ Math.abs(statistics.orderTrend || 0) }}% 较昨日
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" v-loading="loading">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="32" color="#fff"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">今日销售额</p>
              <p class="stat-value">¥{{ (statistics.todaySales || 0).toFixed(2) }}</p>
              <p class="stat-trend" :class="statistics.salesTrend >= 0 ? 'up' : 'down'">
                <el-icon><Top v-if="statistics.salesTrend >= 0" /><Bottom v-else /></el-icon>
                {{ Math.abs(statistics.salesTrend || 0) }}% 较昨日
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" v-loading="loading">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="32" color="#fff"><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">用户总数</p>
              <p class="stat-value">{{ statistics.userCount || 0 }}</p>
              <p class="stat-trend up">
                <el-icon><Top /></el-icon>
                {{ statistics.newUsers || 0 }} 今日新增
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" v-loading="loading">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
              <el-icon :size="32" color="#fff"><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">商品总数</p>
              <p class="stat-value">{{ statistics.productCount || 0 }}</p>
              <p class="stat-trend">
                <el-icon><Warning /></el-icon>
                {{ statistics.lowStock || 0 }} 库存预警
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
              <span>销售趋势</span>
              <el-radio-group v-model="chartType" size="small" @change="updateSalesChart">
                <el-radio-button value="line">折线图</el-radio-button>
                <el-radio-button value="bar">柱状图</el-radio-button>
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
              <span>分类销量占比</span>
            </div>
          </template>
          <v-chart class="chart" :option="categoryChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>热门商品排行</span>
            </div>
          </template>
          <el-table :data="hotProducts" style="width: 100%">
            <el-table-column type="index" label="排名" width="60">
              <template #default="{ $index }">
                <span :class="['rank', `rank-${$index + 1}`]">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="商品">
              <template #default="{ row }">
                <div class="product-info">
                  <el-image :src="row.image" :preview-src-list="[row.image]" fit="cover" class="product-img" />
                  <span class="product-name">{{ row.name }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="sales" label="销量" width="100" sortable />
            <el-table-column label="销售额" width="120" sortable>
              <template #default="{ row }">
                ¥{{ row.salesAmount?.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button type="primary" link @click="$router.push('/admin/orders')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单号" width="140" />
            <el-table-column label="用户" width="120">
              <template #default="{ row }">
                <div class="user-cell">
                  <el-avatar :size="24" :src="row.userAvatar">
                    {{ row.username?.charAt(0)?.toUpperCase() }}
                  </el-avatar>
                  <span class="username">{{ row.username }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="金额" width="100">
              <template #default="{ row }">
                ¥{{ row.amount?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="150">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSalesStatistics, getUserStatistics, getProductStatistics, getSalesChart, getCategoryChart } from '../../api/admin'
import { formatDate } from '../../utils'

const loading = ref(false)
const timeRange = ref('7')
const chartType = ref('line')
const statistics = ref({})
const hotProducts = ref([])
const recentOrders = ref([])

const salesChartOption = reactive({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'cross'
    }
  },
  legend: {
    data: ['销售额', '订单量'],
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
  yAxis: [
    {
      type: 'value',
      name: '销售额(元)',
      position: 'left',
      axisLabel: {
        formatter: '{value}'
      }
    },
    {
      type: 'value',
      name: '订单量',
      position: 'right',
      axisLabel: {
        formatter: '{value}'
      }
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'line',
      smooth: true,
      yAxisIndex: 0,
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ]
        }
      },
      lineStyle: {
        color: '#409EFF',
        width: 2
      },
      itemStyle: {
        color: '#409EFF'
      },
      data: []
    },
    {
      name: '订单量',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      lineStyle: {
        color: '#67C23A',
        width: 2
      },
      itemStyle: {
        color: '#67C23A'
      },
      data: []
    }
  ]
})

const categoryChartOption = reactive({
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
      name: '分类销量',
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

const getChartTypeKey = () => {
  const days = parseInt(timeRange.value)
  if (days <= 7) return 'week'
  if (days <= 30) return 'month'
  return 'year'
}

const updateSalesChart = () => {
  salesChartOption.series[0].type = chartType.value
  salesChartOption.series[1].type = chartType.value
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '待支付',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消'
  }
  return texts[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const [salesStats, userStats, productStats, chartData, categoryData] = await Promise.all([
      getSalesStatistics(),
      getUserStatistics(),
      getProductStatistics(),
      getSalesChart(getChartTypeKey()),
      getCategoryChart()
    ])

    statistics.value = {
      todayOrders: salesStats?.todayOrders || 0,
      orderTrend: 0,
      todaySales: salesStats?.todaySales || 0,
      salesTrend: 0,
      userCount: userStats?.totalUsers || 0,
      newUsers: userStats?.todayNewUsers || 0,
      productCount: productStats?.totalProducts || 0,
      lowStock: productStats?.stockWarning || 0
    }

    if (chartData) {
      salesChartOption.xAxis.data = chartData.xAxis || []
      if (chartData.series && chartData.series.length >= 2) {
        salesChartOption.series[0].data = chartData.series[0].data || []
        salesChartOption.series[1].data = chartData.series[1].data || []
      }
    }

    if (categoryData && categoryData.series && categoryData.series.length > 0) {
      categoryChartOption.series[0].data = categoryData.series[0].data || []
      if (categoryData.legend) {
        categoryChartOption.legend.data = categoryData.legend
      }
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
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

.rank {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 4px;
  font-weight: bold;
  color: #fff;
  background: #909399;
}

.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFA500);
}

.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #A8A8A8);
}

.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #B87333);
}

.product-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-img {
  width: 40px;
  height: 40px;
  border-radius: 4px;
}

.product-name {
  font-size: 14px;
  color: #303133;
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
</style>


