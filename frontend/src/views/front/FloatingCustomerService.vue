<template>
  <div class="floating-cs">
    <button class="cs-fab" type="button" @click="togglePanel" aria-label="在线客服">
      <el-icon><ChatDotRound /></el-icon>
      <span v-if="unread" class="cs-dot">{{ unread }}</span>
    </button>

    <transition name="cs-panel">
      <section v-if="visible" class="cs-panel glass-panel">
        <header class="cs-header">
          <div>
            <strong>在线客服</strong>
            <p>AI 先响应，必要时转人工</p>
          </div>
          <el-button :icon="Close" circle text @click="visible = false" />
        </header>

        <template v-if="userStore.token">
          <div class="cs-messages" v-loading="loading">
            <div v-if="!messages.length" class="cs-empty">您好，请描述商品、订单或售后问题。</div>
            <div
              v-for="message in messages"
              :key="message.id"
              class="cs-message"
              :class="{ mine: message.senderRole === 'USER' }"
            >
              <span class="sender">{{ message.senderName || roleText(message.senderRole) }}</span>
              <p>{{ message.content }}</p>
            </div>
          </div>
          <div class="cs-input">
            <el-input
              v-model="content"
              placeholder="输入问题，按 Enter 发送"
              @keyup.enter="send"
            />
            <el-button type="primary" :icon="Promotion" :loading="sending" @click="send" />
          </div>
        </template>

        <div v-else class="cs-login">
          <p>登录后即可咨询商品、订单、退款和优惠券问题。</p>
          <el-button type="primary" @click="$router.push('/login')">去登录</el-button>
        </div>
      </section>
    </transition>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ChatDotRound, Close, Promotion } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store/modules/user'
import { getCsMessages, sendCsMessage } from '../../api/customerService'

const userStore = useUserStore()
const visible = ref(false)
const loading = ref(false)
const sending = ref(false)
const content = ref('')
const messages = ref([])
const conversationId = ref(null)
const unread = ref(0)

const roleText = (role) => {
  const roleMap = { USER: '我', MERCHANT: '商家客服', ADMIN: '平台客服' }
  return roleMap[role] || '客服'
}

const togglePanel = async () => {
  visible.value = !visible.value
  unread.value = 0
  if (visible.value && conversationId.value) {
    await loadMessages()
  }
}

const loadMessages = async () => {
  if (!conversationId.value) return
  loading.value = true
  try {
    messages.value = await getCsMessages(conversationId.value)
  } finally {
    loading.value = false
  }
}

const send = async () => {
  const text = content.value.trim()
  if (!text) return
  sending.value = true
  try {
    const conversation = await sendCsMessage({
      conversationId: conversationId.value,
      content: text,
      messageType: 'text'
    })
    conversationId.value = conversation.id
    content.value = ''
    await loadMessages()
  } catch (error) {
    ElMessage.error('消息发送失败，请稍后再试')
  } finally {
    sending.value = false
  }
}
</script>

<style scoped>
.floating-cs {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 1200;
}

.cs-fab {
  position: relative;
  width: 58px;
  height: 58px;
  border: 0;
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  background: var(--gradient-primary);
  box-shadow: 0 18px 38px rgba(64, 112, 244, 0.32);
  display: grid;
  place-items: center;
  font-size: 24px;
}

.cs-dot {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 999px;
  background: #ff4d4f;
  font-size: 11px;
  line-height: 18px;
}

.cs-panel {
  position: absolute;
  right: 0;
  bottom: 76px;
  width: min(360px, calc(100vw - 32px));
  overflow: hidden;
}

.cs-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 16px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.cs-header strong {
  color: var(--text-primary);
}

.cs-header p,
.cs-login p {
  margin: 4px 0 0;
  color: var(--text-tertiary);
  font-size: 12px;
}

.cs-messages {
  height: 300px;
  padding: 14px;
  overflow-y: auto;
  background: rgba(248, 250, 252, 0.56);
}

.cs-empty {
  color: var(--text-tertiary);
  text-align: center;
  padding-top: 90px;
}

.cs-message {
  margin-bottom: 12px;
}

.cs-message .sender {
  display: block;
  margin-bottom: 4px;
  color: var(--text-tertiary);
  font-size: 12px;
}

.cs-message p {
  display: inline-block;
  max-width: 82%;
  margin: 0;
  padding: 10px 12px;
  border-radius: 8px;
  color: var(--text-primary);
  background: #fff;
  box-shadow: var(--shadow-soft);
  line-height: 1.55;
}

.cs-message.mine {
  text-align: right;
}

.cs-message.mine p {
  color: #fff;
  background: var(--primary-color);
}

.cs-input {
  display: flex;
  gap: 8px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.86);
}

.cs-login {
  padding: 24px;
  text-align: center;
}

.cs-panel-enter-active,
.cs-panel-leave-active {
  transition: all 0.2s ease;
}

.cs-panel-enter-from,
.cs-panel-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

@media (max-width: 768px) {
  .floating-cs {
    right: 18px;
    bottom: 18px;
  }
}
</style>
