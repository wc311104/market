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
    4: '已取消',
    5: '售后中'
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
