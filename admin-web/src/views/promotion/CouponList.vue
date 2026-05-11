<template>
  <div class="page-container">
    <div class="page-header">
      <h3>优惠券管理</h3>
      <el-button type="primary" @click="$router.push('/coupons/create')">+ 新增优惠券</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="券名称" min-width="160" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 'REDUCTION' ? 'danger' : 'warning'">{{ row.type === 'REDUCTION' ? '满减' : '折扣' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="规则" width="160">
          <template #default="{ row }">
            <span v-if="row.ruleConfig" style="font-size: 12px;">
              {{ parseRule(row.ruleConfig) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="发行/已领/已用" width="160">
          <template #default="{ row }">{{ row.totalCount }} / {{ row.receivedCount }} / {{ row.usedCount }}</template>
        </el-table-column>
        <el-table-column label="有效期" min-width="200">
          <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/coupons/${row.id}/edit`)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :total="total" layout="total, prev, pager, next" style="margin-top: 16px; justify-content: flex-end;" @change="fetchData" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCoupons, deleteCoupon } from '@/api/promotion'
import { ElMessage } from 'element-plus'

const loading = ref(false); const tableData = ref([]); const total = ref(0)
const page = ref(1); const pageSize = ref(20)

async function fetchData() {
  loading.value = true
  try {
    const { records, total: t } = await getCoupons({ page: page.value, pageSize: pageSize.value })
    tableData.value = records; total.value = t
  } finally { loading.value = false }
}

function parseRule(cfg) {
  try {
    const o = JSON.parse(cfg)
    return o.discount ? `${(o.discount * 100).toFixed(0)}折` : `满${o.threshold}减${o.value}`
  } catch { return '' }
}

async function handleDelete(id) { await deleteCoupon(id); ElMessage.success('已删除'); fetchData() }

onMounted(fetchData)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
