<template>
  <div class="dashboard">
    <!-- 第一行：今日销售额、今日订单、订单渠道分布 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card" style="min-height: 300px">
          <div class="stat-label">今日销售额</div>
          <div class="stat-value money">¥{{ todayStats.totalAmount?.toLocaleString() || '0' }}</div>
          <div class="stat-trend" :class="todayStats.amountGrowth >= 0 ? 'up' : 'down'">
            {{ todayStats.amountGrowth >= 0 ? '↑' : '↓' }}{{ Math.abs(todayStats.amountGrowth || 0) }}%
          </div>
          <div class="top-products-list">
            <div class="top-product-item" v-for="(product, index) in todayTopRevenueProducts" :key="index">
              <span class="rank-num">{{ index + 1 }}</span>{{ product.name }}: ¥{{ product.revenue?.toFixed(2) }}
            </div>
            <div v-if="!todayTopRevenueProducts || todayTopRevenueProducts.length === 0" class="no-data">
              暂无数据
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card" style="min-height: 300px">
          <div class="stat-label">今日订单</div>
          <div class="stat-value">{{ todayStats.orderCount || 0 }}</div>
          <div class="stat-trend" :class="todayStats.orderGrowth >= 0 ? 'up' : 'down'">
            {{ todayStats.orderGrowth >= 0 ? '↑' : '↓' }}{{ Math.abs(todayStats.orderGrowth || 0) }}%
          </div>
          <div class="top-products-list">
            <div class="top-product-item" v-for="(product, index) in todayTopOrderProducts" :key="index">
              <span class="rank-num">{{ index + 1 }}</span>{{ product.name }}: {{ product.salesCount }}份
            </div>
            <div v-if="!todayTopOrderProducts || todayTopOrderProducts.length === 0" class="no-data">
              暂无数据
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" style="min-height: 280px">
          <template #header><span>订单渠道分布</span></template>
          <div ref="channelChart" style="height:200px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：近7日销售趋势、近7日商品销量TOP5 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header><span>近7日销售趋势</span></template>
          <div ref="trendChart" style="height:320px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>近7日商品销量TOP5</span></template>
          <div ref="topChart" style="height:320px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const todayStats = ref({})
const topProducts = ref([])
const dailyTrend = ref([])
const channelStats = ref([])
const trendChart = ref(null)
const topChart = ref(null)
const channelChart = ref(null)
const todayTopRevenueProducts = ref([])
const todayTopOrderProducts = ref([])

const channelNameMap = { WECHAT: '微信', DOUYIN: '抖音', XIAOHONGSHU: '小红书', DIRECT: '直接访问', WEIBO: '微博' }

onMounted(async () => {
  try {
    const res = await request.get('/analytics/dashboard')
    todayStats.value = res.data.todayStats || {}
    topProducts.value = res.data.topProducts || []
    dailyTrend.value = res.data.dailyTrend || []
    channelStats.value = res.data.channelStats || []
    todayTopRevenueProducts.value = res.data.todayTopRevenueProducts || []
    todayTopOrderProducts.value = res.data.todayTopOrderProducts || []
    await nextTick()
    renderTrendChart()
    renderTopChart()
    renderChannelChart()
  } catch (e) { console.error(e) }
})

function renderTrendChart() {
  const chart = echarts.init(trendChart.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dailyTrend.value.map(d => d.date?.substring(5)) },
    yAxis: { type: 'value' },
    series: [{
      name: '销售额', type: 'line', smooth: false,
      data: dailyTrend.value.map(d => d.totalAmount),
      itemStyle: { color: '#409EFF' }
    }],
    grid: { left: 60, right: 20, top: 20, bottom: 30 }
  })
}

function renderTopChart() {
  const chart = echarts.init(topChart.value)
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: function(params) {
        const productIndex = params[0].dataIndex;
        const originalProduct = topProducts.value[topProducts.value.length - 1 - productIndex];
        return `${originalProduct.name}<br/>销量: ${params[0].value}`;
      }
    },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: topProducts.value.map(p => p.name).reverse(),
      axisLabel: {
        overflow: 'truncate',
        width: 100,
        margin: 10,
        align: 'right',
        formatter: function(value) {
          return value.length > 6 ? value.substring(0, 6) + '...' : value;
        }
      }
    },
    series: [{
      type: 'bar',
      data: topProducts.value.map(p => p.salesCount).reverse(),
      itemStyle: { color: '#67C23A' },
      label: {
        show: true,
        position: 'right',
        fontSize: 12
      }
    }],
    grid: { left: 100, right: 40, top: 10, bottom: 20 }
  })
}

function renderChannelChart() {
  const chart = echarts.init(channelChart.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      data: channelStats.value.map(c => ({
        name: channelNameMap[c.channel] || c.channel, value: c.count
      })),
      label: { formatter: '{b}: {c}单' }
    }]
  })
}
</script>

<style scoped>
.stat-card { text-align: left; }
.stat-label { color: #909399; font-size: 14px; }
.stat-value { font-size: 28px; font-weight: bold; margin: 8px 0 4px; }
.stat-value.money { color: #409EFF; }
.stat-trend.up { color: #67C23A; font-size: 13px; }
.stat-trend.down { color: #f56c6c; font-size: 13px; }
.top-products-list {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}
.top-product-item {
  padding: 4px 0;
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
}
.rank-num {
  display: inline-block;
  width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  background-color: #409eff;
  color: white;
  border-radius: 50%;
  font-size: 12px;
  margin-right: 8px;
  flex-shrink: 0;
}
.no-data {
  font-size: 13px;
  color: #909399;
  padding: 4px 0;
}
</style>