<template>
  <div class="page-container">
    <div class="page-header"><h3>{{ isEdit ? '编辑活动' : '新增活动' }}</h3></div>
    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px;">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width: 200px;" @change="onTypeChange">
            <el-option label="满减" value="FULL_REDUCTION" />
            <el-option label="满折" value="FULL_DISCOUNT" />
            <el-option label="秒杀" value="FLASH_SALE" />
            <el-option label="赠品" value="GIFT" />
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="优先级">
          <el-input-number v-model="form.priority" :min="0" />
        </el-form-item>

        <el-divider>规则配置</el-divider>

        <!-- FULL_REDUCTION / FULL_DISCOUNT -->
        <template v-if="form.type === 'FULL_REDUCTION' || form.type === 'FULL_DISCOUNT'">
          <div v-for="(rule, i) in rulesList" :key="i" style="display: flex; gap: 12px; align-items: center; margin-bottom: 12px; background: #fafafa; padding: 12px; border-radius: 8px;">
            <span style="font-size: 12px; white-space: nowrap;">规则 {{ i + 1 }}</span>
            <span>满</span>
            <el-input-number v-model="rule.threshold" :min="0" placeholder="金额" style="width: 140px;" />
            <span v-if="form.type === 'FULL_REDUCTION'">元 减</span>
            <span v-else>元 打</span>
            <el-input-number v-if="form.type === 'FULL_REDUCTION'" v-model="rule.reduce" :min="0" placeholder="减多少" style="width: 140px;" />
            <el-input-number v-else v-model="rule.discount" :min="0" :max="1" :precision="2" :step="0.05" placeholder="折扣" style="width: 140px;" />
            <span v-if="form.type === 'FULL_DISCOUNT'">折</span>
            <el-button type="danger" :icon="Delete" circle size="small" @click="rulesList.splice(i, 1)" />
          </div>
          <el-button @click="rulesList.push({ threshold: 0, reduce: 0, discount: 1 })">+ 添加规则</el-button>
        </template>

        <!-- FLASH_SALE -->
        <template v-if="form.type === 'FLASH_SALE'">
          <el-form-item label="秒杀价">
            <el-input-number v-model="flashSale.price" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item label="限量">
            <el-input-number v-model="flashSale.limitQty" :min="0" />
          </el-form-item>
          <el-form-item label="每人限购">
            <el-input-number v-model="flashSale.limitPerUser" :min="0" />
          </el-form-item>
        </template>

        <!-- GIFT -->
        <template v-if="form.type === 'GIFT'">
          <el-form-item label="赠品商品ID">
            <el-input-number v-model="giftProductId" :min="0" placeholder="输入赠品商品ID" />
          </el-form-item>
        </template>

        <el-divider>适用商品</el-divider>
        <el-radio-group v-model="scopeType">
          <el-radio value="all">全场通用</el-radio>
          <el-radio value="some">指定商品</el-radio>
        </el-radio-group>
        <div v-if="scopeType === 'some'" style="margin-top: 12px;">
          <el-select v-model="productIds" multiple placeholder="选择商品" style="width: 400px;">
            <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </div>

        <el-divider />
        <el-form-item>
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" :loading="loading" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPromotion, createPromotion, updatePromotion } from '@/api/promotion'
import { getProducts } from '@/api/product'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const route = useRoute(); const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const loading = ref(false); const formRef = ref(null)
const products = ref([])
const rulesList = reactive([{ threshold: 200, reduce: 30, discount: 0.85 }])
const flashSale = reactive({ price: 0, limitQty: 0, limitPerUser: 1 })
const giftProductId = ref(null)
const scopeType = ref('all')
const productIds = ref([])

const form = reactive({
  name: '', type: '', startTime: '', endTime: '', priority: 0
})

const rules = {
  name: [{ required: true, message: '请输入活动名称' }],
  type: [{ required: true, message: '请选择活动类型' }],
  startTime: [{ required: true, message: '请选择开始时间' }],
  endTime: [{ required: true, message: '请选择结束时间' }]
}

function onTypeChange() { }

onMounted(async () => {
  const { records } = await getProducts({ page: 1, pageSize: 999 })
  products.value = records
  if (isEdit.value) {
    const p = await getPromotion(route.params.id)
    Object.assign(form, { name: p.name, type: p.type, startTime: p.startTime, endTime: p.endTime, priority: p.priority })
    if (p.ruleConfig) {
      try {
        const cfg = JSON.parse(p.ruleConfig)
        if (Array.isArray(cfg)) { rulesList.splice(0, rulesList.length, ...cfg) }
        else if (cfg.price) Object.assign(flashSale, cfg)
        else if (cfg.giftProductId) giftProductId.value = cfg.giftProductId
      } catch { }
    }
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  loading.value = true
  try {
    let ruleConfig = '{}'
    if (form.type === 'FULL_REDUCTION' || form.type === 'FULL_DISCOUNT') {
      ruleConfig = JSON.stringify(rulesList)
    } else if (form.type === 'FLASH_SALE') {
      ruleConfig = JSON.stringify({ ...flashSale })
    } else if (form.type === 'GIFT') {
      ruleConfig = JSON.stringify({ giftProductId: giftProductId.value })
    }
    const data = { ...form, ruleConfig, productIds: scopeType.value === 'some' ? productIds.value : null }
    if (isEdit.value) { await updatePromotion(route.params.id, data) }
    else { await createPromotion(data) }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    router.push('/promotions/list')
  } catch { } finally { loading.value = false }
}
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
