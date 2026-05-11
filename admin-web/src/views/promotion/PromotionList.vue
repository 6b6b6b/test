<template>
  <div class="page-container">
    <div class="page-header">
      <h3>促销活动</h3>
      <el-button type="primary" @click="$router.push('/promotions/create')">+ 新增活动</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="活动名称" min-width="160" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeColor(row.type)">{{ typeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" min-width="240">
          <template #default="{ row }">
            <span style="font-size: 12px;">{{ row.startTime }} ~ {{ row.endTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusColor(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/promotions/${row.id}/edit`)" :disabled="row.status === 'IN_PROGRESS'">编辑</el-button>
            <el-button size="small" type="warning" @click="handleEnd(row)" :disabled="row.status !== 'IN_PROGRESS'">结束</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" :disabled="row.status === 'IN_PROGRESS'">删除</el-button>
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
import { getPromotions, endPromotion, deletePromotion } from '@/api/promotion'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)

async function fetchData() {
  loading.value = true
  try {
    const { records, total: t } = await getPromotions({ page: page.value, pageSize: pageSize.value })
    tableData.value = records; total.value = t
  } finally { loading.value = false }
}

async function handleEnd(row) {
  try {
    await ElMessageBox.confirm('确定要结束该活动吗？', '提示', { type: 'warning' })
    await endPromotion(row.id)
    ElMessage.success('活动已结束')
    fetchData()
  } catch { }
}

async function handleDelete(id) {
  await deletePromotion(id)
  ElMessage.success('已删除')
  fetchData()
}

function typeLabel(t) { return { FULL_REDUCTION: '满减', FULL_DISCOUNT: '满折', GIFT: '赠品', FLASH_SALE: '秒杀' }[t] || t }
function typeColor(t) { return { FULL_REDUCTION: 'danger', FULL_DISCOUNT: 'warning', GIFT: 'success', FLASH_SALE: 'info' }[t] || '' }
function statusLabel(s) { return { NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已结束' }[s] || s }
function statusColor(s) { return { NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: '' }[s] || '' }

onMounted(fetchData)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
