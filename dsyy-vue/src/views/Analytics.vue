<template>
  <div>
    <el-card shadow="never" style="margin-bottom:16px">
      <el-row :gutter="16" align="middle">
        <el-col :span="8">
          <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期"
            format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width:100%" />
        </el-col>
        <el-col :span="3">
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 汇总卡片 -->
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="6" v-for="card in summaryCards" :key="card.label">
        <el-card shadow="hover">
          <div style="color:#909399;font-size:13px">{{ card.label }}</div>
          <div style="font-size:24px;font-weight:bold;margin:6px 0" :style="{color: card.color}">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header><span>销售额 & 利润趋势</span></template>
          <div ref="profitChart" style="height:350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span>渠道订单分布</span></template>
          <div ref="channelPie" style="height:350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" style="margin-top:20px">
      <template #header><span>每日销售明细</span></template>
      <el-table :data="reportData" stripe border>
        <el-table-column prop="reportDate" label="日期" width="120" />
        <el-table-column prop="totalOrders" label="订单数" width="80" />
        <el-table-column label="销售额" width="120"><template #default="{row}">¥{{ row.totalAmount }}</template></el-table-column>
        <el-table-column label="成本" width="120"><template #default="{row}">¥{{ row.totalCost }}</template></el-table-column>
        <el-table-column label="利润" width="120"><template #default="{row}">¥{{ row.totalProfit }}</template></el-table-column>
        <el-table-column label="客单价" width="100"><template #default="{row}">¥{{ row.avgOrderValue }}</template></el-table-column>
        <el-table-column prop="newCustomers" label="新客" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import request from '@/utils/request'

const dateRange = ref([dayjs().subtract(6, 'day').format('YYYY-MM-DD'), dayjs().format('YYYY-MM-DD')])
const reportData = ref([])
const channelStats = ref([])
const profitChart = ref(null)
const channelPie = ref(null)
const channelNameMap = { WECHAT: '微信', DOUYIN: '抖音', XIAOHONGSHU: '小红书', DIRECT: '直接访问' }

const summaryCards = computed(() => {
  const d = reportData.value
  const totalSales = d.reduce((s, r) => s + (r.totalAmount || 0), 0)
  const totalProfit = d.reduce((s, r) => s + (r.totalProfit || 0), 0)
  const totalOrders = d.reduce((s, r) => s + (r.totalOrders || 0), 0)
  const avgOrder = totalOrders > 0 ? (totalSales / totalOrders).toFixed(2) : 0
  return [
    { label: '总销售额', value: `¥${totalSales.toLocaleString()}`, color: '#409EFF' },
    { label: '总利润', value: `¥${totalProfit.toLocaleString()}`, color: '#67C23A' },
    { label: '总订单数', value: totalOrders, color: '#E6A23C' },
    { label: '平均客单价', value: `¥${avgOrder}`, color: '#909399' },
  ]
})

onMounted(() => loadData())

async function loadData() {
  try {
    const [start, end] = dateRange.value
    const res = await request.get('/analytics/sales-report', { params: { startDate: start, endDate: end } })
    reportData.value = res.data || []

    const chRes = await request.get('/orders/channel-stats', { params: { startDate: start } })
    channelStats.value = chRes.data || []

    await nextTick()
    renderProfitChart()
    renderChannelPie()
  } catch (e) { console.error(e) }
}

function renderProfitChart() {
  const chart = echarts.init(profitChart.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['销售额', '利润'] },
    xAxis: { type: 'category', data: reportData.value.map(r => r.reportDate) },
    yAxis: { type: 'value' },
    series: [
      { name: '销售额', type: 'bar', data: reportData.value.map(r => r.totalAmount), itemStyle: { color: '#409EFF' } },
      { name: '利润', type: 'line', data: reportData.value.map(r => r.totalProfit), itemStyle: { color: '#67C23A' }, smooth: true },
    ],
    grid: { left: 60, right: 20, top: 40, bottom: 30 }
  })
}

function renderChannelPie() {
  const chart = echarts.init(channelPie.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      data: channelStats.value.map(c => ({ name: channelNameMap[c.channel] || c.channel, value: c.amount })),
      label: { formatter: '{b}\n¥{c}' }
    }]
  })
}
</script>