<template>
  <div class="page-container">
    <div class="page-header">
      <h3>{{ isEdit ? '编辑套餐' : '创建套餐' }}</h3>
    </div>
    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 720px;">
        <el-form-item label="套餐名称" prop="name">
          <el-input v-model="form.name" placeholder="如：家庭装超值组合" />
        </el-form-item>
        <el-form-item label="套餐类型" prop="type">
          <el-radio-group v-model="form.type" @change="onTypeChange">
            <el-radio value="COMBO">组合套餐</el-radio>
            <el-radio value="TIER">阶梯套餐</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- COMBO mode -->
        <template v-if="form.type === 'COMBO'">
          <el-divider content-position="left">捆绑商品</el-divider>
          <div v-for="(item, idx) in form.comboItems" :key="idx" style="display: flex; gap: 12px; align-items: flex-end; margin-bottom: 12px; background: #fafafa; padding: 12px; border-radius: 8px;">
            <el-form-item label="商品" style="flex: 2; margin-bottom: 0;">
              <el-select v-model="item.productId" placeholder="选择商品" filterable clearable style="width: 100%;">
                <el-option v-for="p in productList" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="数量" style="flex: 1; margin-bottom: 0;">
              <el-input-number v-model="item.qty" :min="1" style="width: 100%;" />
            </el-form-item>
            <span style="color: #999; font-size: 13px; white-space: nowrap;">原价 ¥{{ getProductPrice(item.productId) * item.qty }}</span>
            <el-button type="danger" :icon="Delete" circle size="small" @click="removeComboItem(idx)" />
          </div>
          <el-button type="primary" link @click="addComboItem">+ 添加商品</el-button>
          <div style="background: #fffbe6; border: 1px solid #ffe58f; padding: 12px 16px; border-radius: 8px; margin-top: 16px; display: flex; align-items: center; gap: 12px;">
            <span>原价合计：<b>¥{{ totalOriginalPrice }}</b></span>
            <span style="color: #999;">→</span>
            <span>套餐价：</span>
            <el-input-number v-model="form.comboPrice" :min="0" :precision="2" style="width: 140px;" />
          </div>
        </template>

        <!-- TIER mode -->
        <template v-if="form.type === 'TIER'">
          <el-divider content-position="left">阶梯规则</el-divider>
          <div v-for="(rule, idx) in form.tierRules" :key="idx" style="display: flex; gap: 12px; align-items: flex-end; margin-bottom: 12px; background: #fafafa; padding: 12px; border-radius: 8px;">
            <span style="font-size: 13px; color: #666;">规则 {{ idx + 1 }}</span>
            <el-form-item label="最低件数" style="flex: 1; margin-bottom: 0;">
              <el-input-number v-model="rule.minQty" :min="1" style="width: 100%;" />
            </el-form-item>
            <el-form-item label="折扣" style="flex: 1; margin-bottom: 0;">
              <el-input v-model="rule.discount" placeholder="如 0.8" style="width: 100%;">
                <template #append>折</template>
              </el-input>
            </el-form-item>
            <el-button type="danger" :icon="Delete" circle size="small" @click="removeTierRule(idx)" />
          </div>
          <el-button type="primary" link @click="addTierRule">+ 添加规则</el-button>
        </template>

        <el-divider />
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" @click="submit" :loading="submitting">保存套餐</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createPackage, updatePackage, getPackage } from '@/api/package'
import { getProducts } from '@/api/product'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)

const formRef = ref(null)
const submitting = ref(false)
const productList = ref([])

const form = ref({
  name: '',
  type: 'COMBO',
  comboItems: [{ productId: null, qty: 1 }],
  tierRules: [{ minQty: 2, discount: '' }],
  comboPrice: null
})

const rules = {
  name: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择套餐类型', trigger: 'change' }]
}

const totalOriginalPrice = computed(() => {
  return form.value.comboItems.reduce((sum, item) => {
    return sum + getProductPrice(item.productId) * item.qty
  }, 0)
})

function getProductPrice(id) {
  const p = productList.value.find(p => p.id === id)
  return p ? Number(p.sellingPrice || 0) : 0
}

function addComboItem() {
  form.value.comboItems.push({ productId: null, qty: 1 })
}

function removeComboItem(idx) {
  form.value.comboItems.splice(idx, 1)
}

function addTierRule() {
  form.value.tierRules.push({ minQty: form.value.tierRules.length + 2, discount: '' })
}

function removeTierRule(idx) {
  form.value.tierRules.splice(idx, 1)
}

function onTypeChange() {
  form.value.comboItems = [{ productId: null, qty: 1 }]
  form.value.tierRules = [{ minQty: 2, discount: '' }]
  form.value.comboPrice = null
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      name: form.value.name,
      type: form.value.type
    }
    if (form.value.type === 'COMBO') {
      payload.comboItems = form.value.comboItems
      payload.comboPrice = form.value.comboPrice
    } else {
      payload.tierRules = form.value.tierRules.map(r => ({ minQty: r.minQty, discount: parseFloat(r.discount) }))
    }
    if (isEdit.value) {
      await updatePackage(route.params.id, payload)
      ElMessage.success('套餐已更新')
    } else {
      await createPackage(payload)
      ElMessage.success('套餐已创建')
    }
    router.push('/packages/list')
  } catch { } finally { submitting.value = false }
}

onMounted(async () => {
  const { records } = await getProducts({ page: 1, pageSize: 999 })
  productList.value = records || []
  if (isEdit.value) {
    const data = await getPackage(route.params.id)
    form.value.name = data.name
    form.value.type = data.type
    if (data.type === 'COMBO') {
      const items = typeof data.comboConfig === 'string' ? JSON.parse(data.comboConfig) : (data.comboConfig || [])
      form.value.comboItems = items.length ? items : [{ productId: null, qty: 1 }]
      form.value.comboPrice = data.comboPrice
    } else {
      const rules = typeof data.tierConfig === 'string' ? JSON.parse(data.tierConfig) : (data.tierConfig || [])
      form.value.tierRules = rules.length ? rules : [{ minQty: 2, discount: '' }]
    }
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
