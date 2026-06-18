<template>
  <div class="login">
    <div class="login-container">
      <div class="login-left">
        <div class="logo-section">
          <el-icon :size="80"><ShoppingCart /></el-icon>
          <h1>AI智能商城</h1>
          <p>智能推荐，品质保障，为您提供最好的购物体验</p>
        </div>
        <div class="features">
          <div class="feature-item">
            <el-icon :size="32"><TrendCharts /></el-icon>
            <span>智能推荐</span>
          </div>
          <div class="feature-item">
            <el-icon :size="32"><Medal /></el-icon>
            <span>品质保证</span>
          </div>
          <div class="feature-item">
            <el-icon :size="32"><Van /></el-icon>
            <span>快速配送</span>
          </div>
          <div class="feature-item">
            <el-icon :size="32"><Service /></el-icon>
            <span>贴心服务</span>
          </div>
        </div>
      </div>
      <div class="login-right">
        <el-card class="login-card">
          <el-tabs v-model="activeTab" class="login-tabs">
            <el-tab-pane label="登录" name="login" />
            <el-tab-pane label="注册" name="register" />
          </el-tabs>

          <template v-if="activeTab === 'login'">
            <el-tabs v-model="loginType" class="login-type-tabs">
              <el-tab-pane label="账号密码登录" name="password" />
              <el-tab-pane label="验证码登录" name="code" />
            </el-tabs>

            <el-form 
              v-if="loginType === 'password'"
              :model="loginForm" 
              :rules="loginRules" 
              ref="loginFormRef" 
              label-width="0"
            >
              <el-form-item prop="username">
                <el-input 
                  v-model="loginForm.username" 
                  placeholder="请输入用户名/手机号" 
                  :prefix-icon="User"
                  size="large"
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input 
                  v-model="loginForm.password" 
                  type="password" 
                  placeholder="请输入密码" 
                  :prefix-icon="Lock"
                  show-password
                  size="large"
                />
              </el-form-item>
              <div class="login-options">
                <el-checkbox v-model="rememberMe">记住我</el-checkbox>
                <el-button type="text" class="forget-password">忘记密码？</el-button>
              </div>
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="login-btn" 
                  :loading="loginLoading" 
                  size="large"
                  @click="handleLogin"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>

            <el-form 
              v-else
              :model="codeForm" 
              :rules="codeRules" 
              ref="codeFormRef" 
              label-width="0"
            >
              <el-form-item prop="phone">
                <el-input 
                  v-model="codeForm.phone" 
                  placeholder="请输入手机号" 
                  :prefix-icon="Phone"
                  size="large"
                  maxlength="11"
                />
              </el-form-item>
              <el-form-item prop="code">
                <div class="code-input-group">
                  <el-input 
                    v-model="codeForm.code" 
                    placeholder="请输入验证码" 
                    :prefix-icon="Key"
                    size="large"
                    maxlength="6"
                  />
                  <el-button 
                    type="primary" 
                    size="large"
                    :disabled="countdown > 0"
                    @click="sendCode"
                    class="send-code-btn"
                  >
                    {{ countdown > 0 ? `${countdown}s后重新发送` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="login-btn" 
                  :loading="codeLoading" 
                  size="large"
                  @click="handleCodeLogin"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
          </template>

          <template v-else>
            <el-form 
              :model="registerForm" 
              :rules="registerRules" 
              ref="registerFormRef" 
              label-width="0"
            >
              <el-form-item prop="username">
                <el-input 
                  v-model="registerForm.username" 
                  placeholder="请输入用户名" 
                  :prefix-icon="User"
                  size="large"
                />
              </el-form-item>
              <el-form-item prop="phone">
                <el-input 
                  v-model="registerForm.phone" 
                  placeholder="请输入手机号" 
                  :prefix-icon="Phone"
                  size="large"
                  maxlength="11"
                />
              </el-form-item>
              <el-form-item prop="code">
                <div class="code-input-group">
                  <el-input 
                    v-model="registerForm.code" 
                    placeholder="请输入验证码" 
                    :prefix-icon="Key"
                    size="large"
                    maxlength="6"
                  />
                  <el-button 
                    type="primary" 
                    size="large"
                    :disabled="registerCountdown > 0"
                    @click="sendRegisterCode"
                    class="send-code-btn"
                  >
                    {{ registerCountdown > 0 ? `${registerCountdown}s后重新发送` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item prop="password">
                <el-input 
                  v-model="registerForm.password" 
                  type="password" 
                  placeholder="请输入密码" 
                  :prefix-icon="Lock"
                  show-password
                  size="large"
                />
              </el-form-item>
              <el-form-item prop="confirmPassword">
                <el-input 
                  v-model="registerForm.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入密码" 
                  :prefix-icon="Lock"
                  show-password
                  size="large"
                />
              </el-form-item>
              <el-form-item>
                <el-checkbox v-model="agreeTerms">
                  我已阅读并同意
                  <el-button type="text" class="link-btn">《用户协议》</el-button>
                  和
                  <el-button type="text" class="link-btn">《隐私政策》</el-button>
                </el-checkbox>
              </el-form-item>
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="login-btn" 
                  :loading="registerLoading" 
                  size="large"
                  @click="handleRegister"
                >
                  注册
                </el-button>
              </el-form-item>
            </el-form>
          </template>

          <div class="third-party-login">
            <div class="divider">
              <span>其他登录方式</span>
            </div>
            <div class="third-party-icons">
              <el-button circle size="large" class="third-party-btn wechat">
                <el-icon :size="20"><ChatDotRound /></el-icon>
              </el-button>
              <el-button circle size="large" class="third-party-btn qq">
                <el-icon :size="20"><Cpu /></el-icon>
              </el-button>
              <el-button circle size="large" class="third-party-btn weibo">
                <el-icon :size="20"><Share /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/modules/user'
import { register, sendSmsCode, loginByCode } from '../api/user'
import { ElMessage } from 'element-plus'
import { 
  User, Lock, Phone, Key, ShoppingCart, 
  TrendCharts, Medal, Van, Service,
  ChatDotRound, Cpu, Share
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('login')
const loginType = ref('password')

const loginLoading = ref(false)
const codeLoading = ref(false)
const registerLoading = ref(false)
const rememberMe = ref(false)
const agreeTerms = ref(false)

const loginFormRef = ref(null)
const codeFormRef = ref(null)
const registerFormRef = ref(null)

const countdown = ref(0)
const registerCountdown = ref(0)
let countdownTimer = null
let registerCountdownTimer = null

const loginForm = reactive({
  username: '',
  password: ''
})

const codeForm = reactive({
  phone: '',
  code: ''
})

const registerForm = reactive({
  username: '',
  phone: '',
  code: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  const phoneReg = /^1[3-9]\d{9}$/
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!phoneReg.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const loginRules = {
  username: [{ required: true, message: '请输入用户名或手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const codeRules = {
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const startCountdown = (type) => {
  const count = type === 'login' ? 60 : 60
  const target = type === 'login' ? countdown : registerCountdown
  
  target.value = count
  
  const timer = setInterval(() => {
    target.value--
    if (target.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  
  if (type === 'login') {
    countdownTimer = timer
  } else {
    registerCountdownTimer = timer
  }
}

const sendCode = async () => {
  if (!codeForm.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(codeForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    await sendSmsCode({ phone: codeForm.phone, type: 'login' })
    ElMessage.success('验证码发送成功')
    startCountdown('login')
  } catch (error) {
    ElMessage.error('验证码发送失败')
  }
}

const sendRegisterCode = async () => {
  if (!registerForm.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    await sendSmsCode({ phone: registerForm.phone, type: 'register' })
    ElMessage.success('验证码发送成功')
    startCountdown('register')
  } catch (error) {
    ElMessage.error('验证码发送失败')
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loginLoading.value = true
    
    await userStore.loginAction({
      username: loginForm.username,
      password: loginForm.password
    })
    
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loginLoading.value = false
  }
}

const handleCodeLogin = async () => {
  if (!codeFormRef.value) return
  
  try {
    await codeFormRef.value.validate()
    codeLoading.value = true
    
    await userStore.loginByCodeAction({
      phone: codeForm.phone,
      code: codeForm.code
    })
    
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    codeLoading.value = false
  }
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  if (!agreeTerms.value) {
    ElMessage.warning('请先阅读并同意用户协议和隐私政策')
    return
  }
  
  try {
    await registerFormRef.value.validate()
    registerLoading.value = true
    
    await register({
      username: registerForm.username,
      phone: registerForm.phone,
      password: registerForm.password,
      code: registerForm.code
    })
    
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginType.value = 'password'
    loginForm.username = registerForm.phone
    registerForm.username = ''
    registerForm.phone = ''
    registerForm.code = ''
    registerForm.password = ''
    registerForm.confirmPassword = ''
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    registerLoading.value = false
  }
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  if (registerCountdownTimer) {
    clearInterval(registerCountdownTimer)
  }
})
</script>

<style scoped>
.login {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 1000px;
  display: flex;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-left {
  width: 50%;
  padding: 60px 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.logo-section {
  text-align: center;
}

.logo-section .el-icon {
  margin-bottom: 20px;
}

.logo-section h1 {
  font-size: 36px;
  margin: 0 0 15px;
  font-weight: 700;
}

.logo-section p {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.6;
  margin: 0;
}

.features {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  margin-top: 40px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  transition: all 0.3s;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-4px);
}

.feature-item span {
  font-size: 14px;
}

.login-right {
  width: 50%;
  padding: 40px;
  display: flex;
  align-items: center;
}

.login-card {
  width: 100%;
  border: none;
  box-shadow: none;
}

.login-tabs {
  margin-bottom: 20px;
}

.login-tabs :deep(.el-tabs__nav-wrap::after) {
  background-color: #ebeef5;
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 18px;
  font-weight: 500;
}

.login-type-tabs {
  margin-bottom: 20px;
}

.login-type-tabs :deep(.el-tabs__nav-wrap::after) {
  background-color: #ebeef5;
}

.code-input-group {
  display: flex;
  gap: 10px;
}

.code-input-group .el-input {
  flex: 1;
}

.send-code-btn {
  width: 140px;
  padding: 0 15px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.forget-password {
  color: #409EFF;
  padding: 0;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
}

.link-btn {
  color: #409EFF;
  padding: 0 4px;
}

.third-party-login {
  margin-top: 30px;
}

.divider {
  position: relative;
  text-align: center;
  margin-bottom: 20px;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 30%;
  height: 1px;
  background: #ebeef5;
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.divider span {
  font-size: 12px;
  color: #999;
  padding: 0 10px;
}

.third-party-icons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.third-party-btn {
  transition: all 0.3s;
}

.third-party-btn:hover {
  transform: translateY(-2px);
}

.third-party-btn.wechat {
  background: #07c160;
  color: #fff;
  border-color: #07c160;
}

.third-party-btn.wechat:hover {
  background: #06ae56;
}

.third-party-btn.qq {
  background: #12b7f5;
  color: #fff;
  border-color: #12b7f5;
}

.third-party-btn.qq:hover {
  background: #0da5de;
}

.third-party-btn.weibo {
  background: #e6162d;
  color: #fff;
  border-color: #e6162d;
}

.third-party-btn.weibo:hover {
  background: #cf1429;
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-left,
  .login-right {
    width: 100%;
  }
  
  .login-left {
    padding: 40px 30px;
  }
  
  .features {
    grid-template-columns: repeat(4, 1fr);
    gap: 15px;
  }
  
  .feature-item {
    padding: 15px 10px;
  }
  
  .feature-item span {
    font-size: 12px;
  }
  
  .login-right {
    padding: 30px 20px;
  }
}
</style>
