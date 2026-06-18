<template>
  <section>
    <h1 class="page-title">店铺信息</h1>
    <div class="glass-panel form-panel">
      <el-form :model="form" label-width="90px">
        <el-form-item label="店铺名称"><el-input v-model="form.storeName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="Logo"><el-input v-model="form.logo" /></el-form-item>
        <el-form-item label="店铺介绍"><el-input v-model="form.description" type="textarea" :rows="5" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { merchantApi } from '../api'
import { ElMessage } from 'element-plus'

const form = reactive({})
const saving = ref(false)
const load = async () => Object.assign(form, await merchantApi.info())
const save = async () => {
  saving.value = true
  try {
    Object.assign(form, await merchantApi.updateInfo(form))
    ElMessage.success('店铺信息已保存')
  } finally {
    saving.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.form-panel { max-width: 760px; padding: 24px; }
</style>
