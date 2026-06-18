<template>
  <div class="auth-page">
    <section class="auth-card glass-panel">
      <div class="brand">
        <div class="brand-mark"><el-icon><Shop /></el-icon></div>
        <div>
          <h1>商家工作台</h1>
          <p>经营、发货、售后、客服一站处理</p>
        </div>
      </div>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="商家账号">
          <el-input v-model="form.username" size="large" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="登录密码">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">登录</el-button>
      </el-form>
      <div class="switch-line">
        还没有商家账号？
        <router-link to="/register">申请入驻</router-link>
      </div>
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
const form = reactive({ username: '', password: '' })

const submit = async () => {
  loading.value = true
  try {
    const res = await merchantApi.login(form)
    localStorage.setItem('merchant_token', res.token)
    localStorage.setItem('merchant_info', JSON.stringify(res))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
}
.auth-card {
  width: min(440px, 100%);
  padding: 32px;
}
.brand {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 28px;
}
.brand-mark {
  width: 54px;
  height: 54px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  color: white;
  font-size: 28px;
  background: linear-gradient(135deg, var(--ios-blue), var(--ios-purple));
}
h1 { margin: 0; font-size: 28px; }
p { margin: 4px 0 0; color: var(--ios-muted); }
.submit { width: 100%; margin-top: 4px; }
.switch-line {
  margin-top: 18px;
  color: var(--ios-muted);
  text-align: center;
}
.switch-line a { color: var(--ios-blue); font-weight: 600; }
</style>
