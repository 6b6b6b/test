<template>
  <div class="page-container">
    <div class="page-header">
      <h3>收入明细</h3>
      <el-button type="primary" @click="dialogVisible = true">+ 手动录入</el-button>
    </div>
    <el-card>
      <div style="display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;">
        <el-input v-model="query.keyword" placeholder="搜索订单号/商品名" clearable style="width: 200px;" @clear="search" />
        <el-date-picker v-model="query.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" style="width: 150px;" />
        <el-date-picker v-model="query.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 150px;" />
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="单价" width="100">
          <template #default="{ row }">¥{{ row.unitPrice }}</template>
        </el-table-column>
        <el-table-column label="总金额" width="110">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column label="成本" width="100">
          <template #default="{ row }">¥{{ row.cost || 0 }}</template>
        </el-table-column>
        <el-table-column label="利润" width="100">
          <template #default="{ row }">
            <span :style="{ color: (row.profit || 0) >= 0 ? '#52c41a' : '#ff4d4f' }">¥{{ row.profit || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.source === 'MANUAL' ? 'warning' : row.source === 'SYNC' ? 'primary' : 'info'">{{ sourceLabel(row.source) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="记录时间" width="170">
          <template #default="{ row }">{{ row.recordTime }}</template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" style="margin-top: 16px; justify-content: flex-end;" @change="fetchData" />
    </el-card>

    <el-dialog v-model="dialogVisible" title="手动录入收入" width="560px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="订单号" prop="orderNo">
          <el-input v-model="dialogForm.orderNo" placeholder="如 ORD-20260509-001" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="dialogForm.productName" placeholder="如 农夫山泉矿泉水" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="dialogForm.quantity" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input-number v-model="dialogForm.unitPrice" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="总金额" prop="totalAmount">
          <el-input-number v-model="dialogForm.totalAmount" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="成本" prop="cost">
          <el-input-number v-model="dialogForm.cost" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker v-model="dialogForm.recordTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecord" :loading="submitting">确认录入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRevenueRecords, createRevenueRecord } from '@/api/revenue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const submitting = ref(false)

const query = reactive({ page: 1, pageSize: 20, startDate: '', endDate: '', keyword: '' })

const dialogForm = ref({
  orderNo: '', productName: '', quantity: 1, unitPrice: 0,
  totalAmount: 0, cost: 0, recordTime: ''
})

const dialogRules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  totalAmount: [{ required: true, message: '请输入总金额', trigger: 'blur' }],
  recordTime: [{ required: true, message: '请选择时间', trigger: 'change' }]
}

function sourceLabel(s) { return { MANUAL: '手动', SYNC: '同步', SYSTEM: '系统' }[s] || s }

async function fetchData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.startDate) delete params.startDate
    if (!params.endDate) delete params.endDate
    if (!params.keyword) delete params.keyword
    const { records, total: t } = await getRevenueRecords(params)
    tableData.value = records; total.value = t
  } finally { loading.value = false }
}

function search() {
  query.page = 1
  fetchData()
}

function reset() {
  query.keyword = ''
  query.startDate = ''
  query.endDate = ''
  query.page = 1
  fetchData()
}

async function submitRecord() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createRevenueRecord(dialogForm.value)
    ElMessage.success('录入成功')
    dialogVisible.value = false
    fetchData()
  } catch { } finally { submitting.value = false }
}

onMounted(fetchData)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
