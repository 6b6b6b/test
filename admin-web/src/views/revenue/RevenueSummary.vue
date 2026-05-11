<template>
  <div class="page-container">
    <div class="page-header">
      <h3>每日汇总</h3>
    </div>
    <el-card>
      <div style="display: flex; gap: 12px; margin-bottom: 16px;">
        <el-date-picker v-model="startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" style="width: 160px;" />
        <span style="line-height: 32px; color: #999;">—</span>
        <el-date-picker v-model="endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 160px;" />
        <el-button type="primary" @click="fetchData">查询</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="recordDate" label="日期" width="140" />
        <el-table-column label="总收入" width="130">
          <template #default="{ row }">¥{{ Number(row.totalAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="总成本" width="130">
          <template #default="{ row }">¥{{ Number(row.totalCost || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="总利润" width="130">
          <template #default="{ row }">
            <span :style="{ color: (row.totalProfit || 0) >= 0 ? '#52c41a' : '#ff4d4f' }">¥{{ Number(row.totalProfit || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单数" width="100">
          <template #default="{ row }">{{ row.orderCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="利润率" min-width="120">
          <template #default="{ row }">
            <span>{{ profitMargin(row) }}%</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDailySummary } from '@/api/revenue'

const loading = ref(false)
const tableData = ref([])
const startDate = ref('')
const endDate = ref('')

function profitMargin(row) {
  const amount = Number(row.totalAmount || 0)
  const profit = Number(row.totalProfit || 0)
  if (amount === 0) return '0.00'
  return ((profit / amount) * 100).toFixed(2)
}

async function fetchData() {
  loading.value = true
  try {
    const params = {}
    if (startDate.value) params.startDate = startDate.value
    if (endDate.value) params.endDate = endDate.value
    const { records } = await getDailySummary(params)
    tableData.value = records || []
  } finally { loading.value = false }
}

onMounted(() => {
  const today = new Date()
  const weekAgo = new Date(today.getTime() - 6 * 864e5)
  startDate.value = weekAgo.toISOString().slice(0, 10)
  endDate.value = today.toISOString().slice(0, 10)
  fetchData()
})
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
