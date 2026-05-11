<template>
  <div class="page-container">
    <div class="page-header">
      <h3>{{ isEdit ? '编辑商品' : '新增商品' }}</h3>
    </div>

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px;">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" clearable style="width: 240px;">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.coverImage" placeholder="图片URL" />
        </el-form-item>
        <el-row>
          <el-col :span="8">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="售价" prop="sellingPrice">
              <el-input-number v-model="form.sellingPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本价">
              <el-input-number v-model="form.costPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="件" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="商品描述" />
        </el-form-item>

        <el-divider>商品规格 (SKU)</el-divider>
        <div v-for="(sku, index) in form.skus" :key="index" style="display: flex; gap: 12px; align-items: center; margin-bottom: 12px;">
          <el-input v-model="sku.specName" placeholder="规格名(如颜色)" style="width: 140px;" />
          <el-input v-model="sku.specValue" placeholder="规格值(如红色)" style="width: 140px;" />
          <el-input-number v-model="sku.price" :min="0" :precision="2" placeholder="价格" style="width: 140px;" />
          <el-input-number v-model="sku.stock" :min="0" placeholder="库存" style="width: 120px;" />
          <el-button type="danger" :icon="Delete" circle size="small" @click="form.skus.splice(index, 1)" />
        </div>
        <el-button @click="form.skus.push({ specName: '', specValue: '', price: null, stock: null })">+ 添加规格</el-button>

        <el-divider />
        <el-form-item>
          <el-button @click="$router.push('/products/list')">取消</el-button>
          <el-button type="primary" :loading="loading" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProduct, createProduct, updateProduct, getCategories } from '@/api/product'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const formRef = ref(null)
const categories = ref([])

const form = reactive({
  name: '', categoryId: null, coverImage: '',
  originalPrice: 0, sellingPrice: 0, costPrice: 0,
  stock: 0, unit: '件', sort: 0, description: '',
  skus: []
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  sellingPrice: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

onMounted(async () => {
  categories.value = await getCategories()
  if (isEdit.value) {
    const p = await getProduct(route.params.id)
    Object.assign(form, {
      name: p.name, categoryId: p.categoryId, coverImage: p.coverImage || '',
      originalPrice: p.originalPrice, sellingPrice: p.sellingPrice, costPrice: p.costPrice,
      stock: p.stock, unit: p.unit || '件', sort: p.sort || 0, description: p.description || '',
      skus: (p.skus || []).map(s => ({ ...s }))
    })
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  loading.value = true
  try {
    const data = {
      ...form,
      originalPrice: form.originalPrice || 0,
      costPrice: form.costPrice || 0,
      skus: form.skus.filter(s => s.specName)
    }
    if (isEdit.value) {
      await updateProduct(route.params.id, data)
    } else {
      await createProduct(data)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    router.push('/products/list')
  } catch { } finally { loading.value = false }
}
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
