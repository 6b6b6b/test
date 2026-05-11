<template>
  <div class="page-container">
    <div class="page-header">
      <h3>商品管理</h3>
      <el-button type="primary" @click="$router.push('/products/create')">+ 新增商品</el-button>
    </div>

    <el-card class="filter-bar">
      <el-row :gutter="12">
        <el-col :span="6">
          <el-input v-model="query.keyword" placeholder="搜索商品名称" clearable @clear="fetchData" @keyup.enter="fetchData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.categoryId" placeholder="分类" clearable @change="fetchData">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.status" placeholder="状态" clearable @change="fetchData">
            <el-option label="上架" value="ON_SHELF" />
            <el-option label="下架" value="OFF_SHELF" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button @click="fetchData">查询</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top: 16px;">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="商品名称" min-width="180" />
        <el-table-column label="售价" width="120">
          <template #default="{ row }">
            <span style="color: #f5222d; font-weight: 600;">¥{{ row.sellingPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="salesVolume" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 'ON_SHELF'" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/products/${row.id}/edit`)">编辑</el-button>
            <el-button size="small" @click="showPriceDialog(row)">调价</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end;"
        @change="fetchData"
      />
    </el-card>

    <el-dialog v-model="priceDialog.visible" title="调整价格" width="400px">
      <el-form :model="priceDialog" label-width="80px">
        <el-form-item label="商品">{{ priceDialog.productName }}</el-form-item>
        <el-form-item label="当前售价">¥{{ priceDialog.currentPrice }}</el-form-item>
        <el-form-item label="新售价">
          <el-input-number v-model="priceDialog.newPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdjustPrice">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProducts, toggleProductStatus, adjustProductPrice, deleteProduct, getCategories } from '@/api/product'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ page: 1, pageSize: 20, keyword: '', categoryId: null, status: '' })

const priceDialog = reactive({
  visible: false, productId: null, productName: '', currentPrice: 0, newPrice: 0
})

async function fetchData() {
  loading.value = true
  try {
    const { records, total: t } = await getProducts(query)
    tableData.value = records
    total.value = t
  } finally { loading.value = false }
}

async function toggleStatus(row) {
  await toggleProductStatus(row.id)
  fetchData()
  ElMessage.success('状态已切换')
}

function showPriceDialog(row) {
  priceDialog.productId = row.id
  priceDialog.productName = row.name
  priceDialog.currentPrice = row.sellingPrice
  priceDialog.newPrice = row.sellingPrice
  priceDialog.visible = true
}

async function confirmAdjustPrice() {
  await adjustProductPrice(priceDialog.productId, { sellingPrice: priceDialog.newPrice })
  priceDialog.visible = false
  fetchData()
  ElMessage.success('价格已调整')
}

async function handleDelete(id) {
  await deleteProduct(id)
  fetchData()
  ElMessage.success('已删除')
}

onMounted(async () => {
  categories.value = await getCategories()
  fetchData()
})
</script>

<style scoped>
.page-container { }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
.filter-bar { margin-bottom: 0; }
</style>
