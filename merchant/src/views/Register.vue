<template>
  <div class="auth-page">
    <section class="auth-card glass-panel">
      <div class="brand">
        <div class="brand-mark"><el-icon><Store /></el-icon></div>
        <div>
          <h1>商家入驻</h1>
          <p>提交资料后等待平台审核</p>
        </div>
      </div>
      <el-form :model="form" label-position="top">
        <el-form-item label="登录账号"><el-input v-model="form.username" size="large" /></el-form-item>
        <el-form-item label="登录密码"><el-input v-model="form.password" size="large" type="password" show-password /></el-form-item>
        <el-form-item label="店铺名称"><el-input v-model="form.storeName" size="large" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" size="large" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" size="large" /></el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">提交入驻申请</el-button>
      </el-form>
      <div class="switch-line"><router-link to="/login">返回登录</router-link></div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { merchantApi } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', storeName: '', phone: '', email: '' })

const submit = async () => {
  loading.value = true
  try {
    await merchantApi.register(form)
    ElMessage.success('申请已提交，请等待管理员审核')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: grid; place-items: center; padding: 24px; }
.auth-card { width: min(520px, 100%); padding: 32px; }
.brand { display: flex; gap: 14px; align-items: center; margin-bottom: 24px; }
.brand-mark { width: 54px; height: 54px; border-radius: 16px; display: grid; place-items: center; color: white; font-size: 28px; background: linear-gradient(135deg, var(--ios-green), var(--ios-blue)); }
h1 { margin: 0; font-size: 28px; }
p { margin: 4px 0 0; color: var(--ios-muted); }
.submit { width: 100%; }
.switch-line { margin-top: 18px; text-align: center; color: var(--ios-blue); font-weight: 600; }
</style>
