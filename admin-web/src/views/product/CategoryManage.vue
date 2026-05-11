<template>
  <div class="page-container">
    <div class="page-header">
      <h3>分类管理</h3>
      <el-button type="primary" @click="openAdd(null)">+ 新增顶级分类</el-button>
    </div>
    <el-card>
      <el-table :data="list" row-key="id" stripe>
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="openAdd(row.id)">添加子分类</el-button>
            <el-button size="small" @click="editRow(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="400px">
      <el-form :model="dialog.form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="dialog.form.name" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dialog.form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api/product'
import { ElMessage } from 'element-plus'

const list = ref([])
const dialog = reactive({
  visible: false, title: '', isEdit: false, editId: null,
  form: { name: '', sort: 0, parentId: 0 }
})

async function fetchData() {
  list.value = await getCategories()
}

function openAdd(parentId) {
  dialog.isEdit = false; dialog.editId = null
  dialog.title = parentId ? '添加子分类' : '新增分类'
  dialog.form = { name: '', sort: 0, parentId: parentId || 0 }
  dialog.visible = true
}

function editRow(row) {
  dialog.isEdit = true; dialog.editId = row.id
  dialog.title = '编辑分类'
  dialog.form = { name: row.name, sort: row.sort, parentId: row.parentId }
  dialog.visible = true
}

async function handleSave() {
  if (!dialog.form.name) { ElMessage.warning('请输入名称'); return }
  if (dialog.isEdit) {
    await updateCategory(dialog.editId, dialog.form)
  } else {
    await createCategory(dialog.form)
  }
  dialog.visible = false
  ElMessage.success(dialog.isEdit ? '更新成功' : '创建成功')
  fetchData()
}

async function handleDelete(id) {
  await deleteCategory(id)
  ElMessage.success('已删除')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 18px; }
</style>
