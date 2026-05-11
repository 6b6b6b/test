<template>
  <div class="page-container">
    <div class="page-header">
      <h3>套餐管理</h3>
      <el-button type="primary" @click="$router.push('/packages/create')">+ 新增套餐</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="套餐名称" min-width="180" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'COMBO' ? 'primary' : 'success'">{{ row.type === 'COMBO' ? '组合' : '阶梯' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="套餐内容" min-width="280">
          <template #default="{ row }">
            <span v-if="row.type === 'COMBO'" style="font-size: 13px;">{{ formatCombo(row) }}</span>
            <span v-else style="font-size: 13px;">{{ formatTier(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="套餐价" width="120">
          <template #default="{ row }">
            <span v-if="row.type === 'COMBO'" style="color: #f5222d; font-weight: 600;">¥{{ row.comboPrice }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 'ACTIVE'" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/packages/${row.id}/edit`)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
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
import { getPackages, deletePackage, updatePackage } from '@/api/package'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)

async function fetchData() {
  loading.value = true
  try {
    const { records, total: t } = await getPackages({ page: page.value, pageSize: pageSize.value })
    tableData.value = records
    total.value = t
  } finally { loading.value = false }
}

function formatCombo(row) {
  if (!row.comboConfig) return ''
  try {
    const items = typeof row.comboConfig === 'string' ? JSON.parse(row.comboConfig) : row.comboConfig
    return items.map(i => `${i.productName || '商品#' + i.productId} x${i.qty}`).join(' + ') + ` = ¥${row.comboPrice}`
  } catch { return '' }
}

function formatTier(row) {
  if (!row.tierConfig) return ''
  try {
    const rules = typeof row.tierConfig === 'string' ? JSON.parse(row.tierConfig) : row.tierConfig
    return rules.map(r => `${r.minQty}件${r.discount}折`).join(' / ')
  } catch { return '' }
}

async function toggleStatus(row) {
  const newStatus = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  await updatePackage(row.id, { ...row, status: newStatus })
  ElMessage.success('状态已更新')
  fetchData()
}

async function handleDelete(id) {
  await deletePackage(id)
  ElMessage.success('已删除')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
