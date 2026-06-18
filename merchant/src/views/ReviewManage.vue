<template>
  <section>
    <h1 class="page-title">评价管理</h1>
    <div class="glass-panel table-panel">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="productId" label="商品ID" width="90" />
        <el-table-column prop="nickname" label="用户" width="120" />
        <el-table-column prop="rating" label="评分" width="90" />
        <el-table-column prop="content" label="评价内容" min-width="240" />
        <el-table-column prop="reply" label="商家回复" min-width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }"><el-button link type="primary" @click="openReply(row)">回复</el-button></template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="visible" title="回复评价" width="460px">
      <el-input v-model="reply" type="textarea" :rows="4" />
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存回复</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { merchantApi } from '../api'
import { ElMessage } from 'element-plus'

const rows = ref([])
const loading = ref(false)
const visible = ref(false)
const current = ref(null)
const reply = ref('')
const load = async () => {
  loading.value = true
  try { rows.value = await merchantApi.reviews() } finally { loading.value = false }
}
const openReply = row => {
  current.value = row
  reply.value = row.reply || ''
  visible.value = true
}
const submit = async () => {
  await merchantApi.replyReview(current.value.id, reply.value)
  ElMessage.success('已回复')
  visible.value = false
  load()
}
onMounted(load)
</script>

<style scoped>.table-panel { padding: 12px; overflow: hidden; }</style>
