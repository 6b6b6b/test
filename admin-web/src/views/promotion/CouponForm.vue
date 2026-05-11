<template>
  <div class="page-container">
    <div class="page-header"><h3>{{ isEdit ? '编辑优惠券' : '新增优惠券' }}</h3></div>
    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px;">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="form.name" placeholder="如：满200减30" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="REDUCTION">满减券</el-radio>
            <el-radio value="DISCOUNT">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.type === 'REDUCTION'">
          <el-form-item label="满">
            <el-input-number v-model="threshold" :min="0" /> 元
          </el-form-item>
          <el-form-item label="减">
            <el-input-number v-model="reduceValue" :min="0" /> 元
          </el-form-item>
        </template>
        <template v-if="form.type === 'DISCOUNT'">
          <el-form-item label="折扣">
            <el-input-number v-model="discountRate" :min="0" :max="1" :precision="2" :step="0.05" /> (0-1，如0.85=85折)
          </el-form-item>
        </template>
        <el-form-item label="发行总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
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
import { getCoupon, createCoupon, updateCoupon } from '@/api/promotion'
import { ElMessage } from 'element-plus'

const route = useRoute(); const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const loading = ref(false); const formRef = ref(null)
const threshold = ref(0); const reduceValue = ref(0); const discountRate = ref(0.85)

const form = reactive({
  name: '', type: 'REDUCTION', totalCount: 100, startTime: '', endTime: ''
})

const rules = {
  name: [{ required: true, message: '请输入券名称' }],
  type: [{ required: true }],
  totalCount: [{ required: true }],
  startTime: [{ required: true }],
  endTime: [{ required: true }]
}

onMounted(async () => {
  if (isEdit.value) {
    const c = await getCoupon(route.params.id)
    Object.assign(form, { name: c.name, type: c.type, totalCount: c.totalCount, startTime: c.startTime, endTime: c.endTime })
    if (c.ruleConfig) {
      try {
        const o = JSON.parse(c.ruleConfig)
        if (o.threshold) { threshold.value = o.threshold; reduceValue.value = o.value || o.reduce }
        if (o.discount) discountRate.value = o.discount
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
    if (form.type === 'REDUCTION') ruleConfig = JSON.stringify({ threshold: threshold.value, value: reduceValue.value })
    else ruleConfig = JSON.stringify({ discount: discountRate.value })
    const data = { ...form, ruleConfig }
    if (isEdit.value) { await updateCoupon(route.params.id, data) }
    else { await createCoupon(data) }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    router.push('/coupons')
  } catch { } finally { loading.value = false }
}
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
