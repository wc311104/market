<template>
  <section>
    <h1 class="page-title">在线客服</h1>
    <div class="chat glass-panel">
      <aside class="sessions">
        <button v-for="item in conversations" :key="item.id" :class="{ active: current?.id === item.id }" @click="select(item)">
          <strong>{{ item.userName || '用户' }}</strong>
          <span>{{ item.lastMessage || '暂无消息' }}</span>
        </button>
      </aside>
      <main class="messages">
        <div v-if="!current" class="empty">选择一个会话开始处理</div>
        <template v-else>
          <div class="message-list">
            <div v-for="msg in messages" :key="msg.id" :class="['msg', { self: msg.senderRole === 'MERCHANT' }]">
              <span>{{ msg.senderName || msg.senderRole }}</span>
              <p>{{ msg.content }}</p>
            </div>
          </div>
          <div class="composer">
            <el-input v-model="content" placeholder="输入回复内容" @keyup.enter="send" />
            <el-button type="primary" @click="send">发送</el-button>
          </div>
        </template>
      </main>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { merchantApi } from '../api'

const conversations = ref([])
const messages = ref([])
const current = ref(null)
const content = ref('')
const load = async () => { conversations.value = await merchantApi.conversations() }
const select = async item => {
  current.value = item
  messages.value = await merchantApi.messages(item.id)
}
const send = async () => {
  if (!content.value.trim() || !current.value) return
  await merchantApi.sendMessage({ conversationId: current.value.id, content: content.value })
  content.value = ''
  await select(current.value)
  await load()
}
onMounted(load)
</script>

<style scoped>
.chat { display: grid; grid-template-columns: 280px 1fr; min-height: 620px; overflow: hidden; }
.sessions { border-right: 1px solid var(--ios-border); padding: 12px; display: grid; align-content: start; gap: 8px; }
.sessions button { text-align: left; border: 0; padding: 12px; border-radius: 14px; background: transparent; cursor: pointer; }
.sessions button.active { background: rgba(10,132,255,.12); color: var(--ios-blue); }
.sessions strong, .sessions span { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.sessions span { color: var(--ios-muted); font-size: 12px; margin-top: 4px; }
.messages { padding: 16px; display: grid; grid-template-rows: 1fr auto; min-width: 0; }
.empty { display: grid; place-items: center; color: var(--ios-muted); }
.message-list { overflow: auto; display: flex; flex-direction: column; gap: 12px; padding-right: 6px; }
.msg { max-width: 70%; align-self: flex-start; }
.msg.self { align-self: flex-end; text-align: right; }
.msg span { color: var(--ios-muted); font-size: 12px; }
.msg p { margin: 4px 0 0; padding: 10px 12px; border-radius: 14px; background: #fff; }
.msg.self p { background: var(--ios-blue); color: white; }
.composer { display: flex; gap: 10px; margin-top: 12px; }
@media (max-width: 900px) { .chat { grid-template-columns: 1fr; } .sessions { border-right: 0; border-bottom: 1px solid var(--ios-border); } }
</style>
