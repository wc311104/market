<template>
  <section>
    <div class="toolbar">
      <h1 class="page-title">商品管理</h1>
      <el-button type="primary" :icon="Plus" @click="openEdit()">发布商品</el-button>
    </div>
    <div class="glass-panel table-panel">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="name" label="商品" min-width="220" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column label="审核" width="110">
          <template #default="{ row }"><el-tag :type="reviewType(row.reviewStatus)">{{ reviewText(row.reviewStatus) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><span class="status-pill">{{ row.status === 1 ? '上架' : '下架' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" :disabled="row.reviewStatus !== 1" @click="changeStatus(row, 1)">上架</el-button>
            <el-button link type="warning" @click="changeStatus(row, 0)">下架</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑商品' : '发布商品'" width="680px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
        <el-form-item label="分类ID"><el-input-number v-model="form.categoryId" :min="1" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="原价"><el-input-number v-model="form.originalPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="主图"><el-input v-model="form.image" placeholder="/upload/xxx.jpg" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存并提交审核</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { merchantApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({})

const load = async () => {
  loading.value = true
  try {
    const res = await merchantApi.products({ pageSize: 100 })
    rows.value = res.records || []
  } finally {
    loading.value = false
  }
}
const openEdit = (row = {}) => {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, { categoryId: 1, price: 0, originalPrice: 0, stock: 0, ...row })
  visible.value = true
}
const save = async () => {
  saving.value = true
  try {
    if (form.id) await merchantApi.updateProduct(form.id, form)
    else await merchantApi.addProduct(form)
    ElMessage.success('已提交审核')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
const changeStatus = async (row, status) => {
  await merchantApi.updateProductStatus(row.id, status)
  ElMessage.success('状态已更新')
  load()
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除商品“${row.name}”？`, '提示', { type: 'warning' })
  await merchantApi.deleteProduct(row.id)
  ElMessage.success('已删除')
  load()
}
const reviewText = s => s === 1 ? '已通过' : s === 2 ? '已拒绝' : '待审核'
const reviewType = s => s === 1 ? 'success' : s === 2 ? 'danger' : 'warning'
onMounted(load)
</script>

<style scoped>
.table-panel { padding: 12px; overflow: hidden; }
</style>
