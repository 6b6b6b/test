<template>
  <div class="dashboard">
    <div class="page-header">
      <h3>收入看板</h3>
      <div style="display: flex; gap: 8px;">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 260px;" />
        <el-button @click="fetchData">查询</el-button>
        <el-button @click="exportCSV">导出报表</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-blue">
        <div class="stat-label">今日收入</div>
        <div class="stat-value">¥{{ formatNum(stats.todayAmount) }}</div>
        <div class="stat-diff" :class="stats.todayTrend >= 0 ? 'up' : 'down'">{{ stats.todayTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(stats.todayTrend || 0) }}% vs 昨日</div>
      </div>
      <div class="stat-card stat-green">
        <div class="stat-label">今日订单</div>
        <div class="stat-value">{{ stats.todayOrders || 0 }}</div>
        <div class="stat-diff">订单数</div>
      </div>
      <div class="stat-card stat-orange">
        <div class="stat-label">本周收入</div>
        <div class="stat-value">¥{{ formatNum(stats.weekAmount) }}</div>
        <div class="stat-diff" :class="stats.weekTrend >= 0 ? 'up' : 'down'">{{ stats.weekTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(stats.weekTrend || 0) }}% vs 上周</div>
      </div>
      <div class="stat-card stat-purple">
        <div class="stat-label">本月利润</div>
        <div class="stat-value">¥{{ formatNum(stats.monthProfit) }}</div>
        <div class="stat-diff" :class="stats.monthTrend >= 0 ? 'up' : 'down'">{{ stats.monthTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(stats.monthTrend || 0) }}% vs 上月</div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 16px;">
      <el-card>
        <template #header><span style="font-weight: 600;">近7天收入趋势</span></template>
        <div ref="chartRef" style="height: 280px;"></div>
      </el-card>
      <el-card>
        <template #header><span style="font-weight: 600;">商品销售排行 Top 5</span></template>
        <div v-if="topProducts.length" class="ranking-list">
          <div v-for="(item, idx) in topProducts" :key="idx" class="ranking-item">
            <span class="rank-badge" :style="{ background: idx < 3 ? ['#f5222d', '#fa8c16', '#faad14'][idx] : '#bbb' }">{{ idx + 1 }}</span>
            <span class="rank-name">{{ item.productName }}</span>
            <span class="rank-amount">¥{{ formatNum(item.totalAmount) }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无数据" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getRevenueStats, getDailySummary } from '@/api/revenue'

const stats = ref({})
const topProducts = ref([])
const chartRef = ref(null)
const dateRange = ref([])
let chartInstance = null

function formatNum(val) {
  if (val == null) return '0'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function fetchData() {
  try {
    const res = await getRevenueStats()
    stats.value = res || {}
  } catch { }

  try {
    const end = dateRange.value?.[1] || new Date().toISOString().slice(0, 10)
    const start = dateRange.value?.[0] || new Date(Date.now() - 6 * 864e5).toISOString().slice(0, 10)
    const summary = await getDailySummary({ startDate: start, endDate: end })
    const records = summary?.records || []

    const dates = records.map(r => r.recordDate)
    const amounts = records.map(r => Number(r.totalAmount || 0))

    if (chartInstance) {
      chartInstance.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates.length ? dates : ['暂无数据'] },
        yAxis: { type: 'value' },
        series: [{
          data: amounts.length ? amounts : [0],
          type: 'bar',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#1890ff' },
              { offset: 1, color: '#69c0ff' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }]
      })
    }

    const productMap = {}
    records.forEach(r => {
      if (r.productName) {
        productMap[r.productName] = (productMap[r.productName] || 0) + Number(r.totalAmount || 0)
      }
    })
    topProducts.value = Object.entries(productMap)
      .map(([productName, totalAmount]) => ({ productName, totalAmount }))
      .sort((a, b) => b.totalAmount - a.totalAmount)
      .slice(0, 5)
  } catch { }
}

function exportCSV() {
  const headers = ['排名', '商品名称', '销售额']
  const rows = topProducts.value.map((p, i) => [i + 1, p.productName, p.totalAmount])
  const csv = [headers, ...rows].map(r => r.join(',')).join('\n')
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `销售排行_${new Date().toISOString().slice(0, 10)}.csv`
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  await fetchData()
  await nextTick()
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
    chartInstance.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value' },
      series: [{ data: [], type: 'bar' }]
    })
    fetchData()
  }
})
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { margin: 0; font-size: 18px; }
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { border-radius: 8px; padding: 18px; }
.stat-card.stat-blue { background: #f0f9ff; border: 1px solid #bae7ff; }
.stat-card.stat-green { background: #f6ffed; border: 1px solid #b7eb8f; }
.stat-card.stat-orange { background: #fff7e6; border: 1px solid #ffd591; }
.stat-card.stat-purple { background: #f9f0ff; border: 1px solid #d3adf7; }
.stat-label { font-size: 12px; color: #666; margin-bottom: 4px; }
.stat-value { font-size: 24px; font-weight: 700; margin: 4px 0; }
.stat-card.stat-blue .stat-value { color: #1890ff; }
.stat-card.stat-green .stat-value { color: #52c41a; }
.stat-card.stat-orange .stat-value { color: #fa8c16; }
.stat-card.stat-purple .stat-value { color: #722ed1; }
.stat-diff { font-size: 11px; color: #999; }
.stat-diff.up { color: #52c41a; }
.stat-diff.down { color: #ff4d4f; }
.ranking-list { display: flex; flex-direction: column; gap: 12px; }
.ranking-item { display: flex; align-items: center; gap: 10px; }
.rank-badge { width: 22px; height: 22px; border-radius: 50%; color: #fff; font-size: 11px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.rank-name { flex: 1; font-size: 13px; }
.rank-amount { font-weight: 600; font-size: 13px; }
</style>
