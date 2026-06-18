<template>
  <div class="customer-service">
    <div class="page-header">
      <h2 class="page-title">在线客服</h2>
    </div>

    <el-card class="cs-card">
      <div class="cs-container">
        <div class="user-sidebar">
          <div class="sidebar-header">
            <span class="sidebar-title">在线用户</span>
            <el-badge :value="onlineUsers.length" class="item" />
          </div>
          <div class="user-search">
            <el-input v-model="userSearch" placeholder="搜索用户" clearable>
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div class="user-list" v-loading="loading">
            <div
              v-for="user in filteredUsers"
              :key="user.id"
              class="user-item"
              :class="{ active: currentUser?.id === user.id }"
              @click="selectUser(user)"
            >
              <div class="user-avatar">
                <el-avatar :size="40" :src="user.avatar">
                  {{ user.nickname?.charAt(0) || user.username?.charAt(0) }}
                </el-avatar>
                <span class="online-status" :class="{ online: user.online, offline: !user.online }"></span>
              </div>
              <div class="user-info">
                <div class="user-name">
                  {{ user.nickname || user.username }}
                  <el-tag v-if="user.vip" type="danger" size="small" effect="light">VIP</el-tag>
                </div>
                <div class="last-message">
                  {{ user.lastMessage || '暂无消息' }}
                </div>
              </div>
              <div class="user-meta">
                <span class="message-time">{{ user.lastTime || '' }}</span>
                <el-badge v-if="user.unread > 0" :value="user.unread" class="unread-badge" />
              </div>
            </div>
            <el-empty v-if="filteredUsers.length === 0" description="暂无用户" />
          </div>
        </div>

        <div class="chat-main">
          <div v-if="currentUser" class="chat-container">
            <div class="chat-header">
              <div class="chat-user-info">
                <el-avatar :size="36" :src="currentUser.avatar">
                  {{ currentUser.nickname?.charAt(0) || currentUser.username?.charAt(0) }}
                </el-avatar>
                <div class="user-detail">
                  <span class="chat-username">
                    {{ currentUser.nickname || currentUser.username }}
                    <el-tag v-if="currentUser.online" type="success" size="small" effect="dark">在线</el-tag>
                    <el-tag v-else type="info" size="small" effect="dark">离线</el-tag>
                  </span>
                  <span class="user-id">ID: {{ currentUser.id }}</span>
                </div>
              </div>
              <div class="chat-actions">
                <el-button type="primary" size="small" @click="loadHistory">
                  <el-icon><Clock /></el-icon>
                  历史消息
                </el-button>
                <el-button size="small" @click="closeChat">
                  <el-icon><Close /></el-icon>
                  关闭
                </el-button>
              </div>
            </div>

            <div class="message-list" ref="messageListRef" @scroll="handleScroll">
              <div v-if="loadingHistory" class="loading-more">
                <el-icon class="is-loading"><Loading /></el-icon>
                加载更多...
              </div>
              <div
                v-for="message in messages"
                :key="message.id"
                class="message-item"
                :class="{ 'is-self': message.isSelf, 'is-system': message.type === 'system' }"
              >
                <template v-if="message.type === 'system'">
                  <div class="system-message">
                    <el-tag type="info" size="small">{{ message.content }}</el-tag>
                  </div>
                </template>
                <template v-else>
                  <div class="message-avatar">
                    <el-avatar :size="36" :src="message.avatar">
                      {{ message.username?.charAt(0) }}
                    </el-avatar>
                  </div>
                  <div class="message-content">
                    <div class="message-info">
                      <span class="message-sender">{{ message.username }}</span>
                      <span class="message-time">{{ message.time }}</span>
                    </div>
                    <div class="message-bubble" :class="{ 'self-bubble': message.isSelf }">
                      <template v-if="message.type === 'image'">
                        <el-image :src="message.content" :preview-src-list="[message.content]" fit="cover" style="max-width: 200px; max-height: 200px;" />
                      </template>
                      <template v-else>
                        {{ message.content }}
                      </template>
                    </div>
                  </div>
                </template>
              </div>
              <div v-if="messages.length === 0" class="no-messages">
                <el-empty description="暂无消息记录" />
              </div>
            </div>

            <div class="input-area">
              <div class="toolbar">
                <el-upload
                  :show-file-list="false"
                  :before-upload="handleImageUpload"
                  accept="image/*"
                >
                  <el-button text size="small">
                    <el-icon><Picture /></el-icon>
                    图片
                  </el-button>
                </el-upload>
                <el-button text size="small" @click="showQuickReply = !showQuickReply">
                  <el-icon><ChatDotRound /></el-icon>
                  快捷回复
                </el-button>
              </div>
              <div v-if="showQuickReply" class="quick-replies">
                <el-tag
                  v-for="(reply, index) in quickReplies"
                  :key="index"
                  class="quick-reply-tag"
                  @click="insertQuickReply(reply)"
                >
                  {{ reply }}
                </el-tag>
              </div>
              <el-input
                v-model="messageInput"
                type="textarea"
                :rows="3"
                placeholder="请输入消息..."
                resize="none"
                @keydown.enter.ctrl="sendMessage"
              />
              <div class="input-actions">
                <span class="tip">按 Ctrl+Enter 发送</span>
                <el-button type="primary" :loading="sending" @click="sendMessage">
                  <el-icon><Promotion /></el-icon>
                  发送
                </el-button>
              </div>
            </div>
          </div>

          <div v-else class="no-user-selected">
            <el-empty description="请选择左侧用户开始对话" />
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const sending = ref(false)
const loadingHistory = ref(false)
const userSearch = ref('')
const messageInput = ref('')
const showQuickReply = ref(false)
const onlineUsers = ref([])
const currentUser = ref(null)
const messages = ref([])
const messageListRef = ref(null)
let ws = null

const quickReplies = [
  '您好，请问有什么可以帮您？',
  '请稍等，我正在查询您的问题。',
  '非常抱歉给您带来了不便。',
  '感谢您的咨询，祝您生活愉快！',
  '请提供一下您的订单号，我帮您查询。',
  '您的问题我已经记录，会尽快处理。',
  '请问还有其他问题吗？',
  '好的，我已经帮您处理完成。'
]

const filteredUsers = computed(() => {
  if (!userSearch.value) return onlineUsers.value
  const keyword = userSearch.value.toLowerCase()
  return onlineUsers.value.filter(user =>
    user.username?.toLowerCase().includes(keyword) ||
    user.nickname?.toLowerCase().includes(keyword)
  )
})

const selectUser = async (user) => {
  currentUser.value = user
  user.unread = 0
  messages.value = []
  
  await loadMessages(user.id)
  scrollToBottom()
}

const loadMessages = async (userId) => {
  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockMessages = [
      { id: 1, userId, username: '系统', type: 'system', content: '对话开始', time: '10:00:00' },
      { id: 2, userId, username: userData[userId]?.nickname || '用户', avatar: userData[userId]?.avatar, content: '您好，我想咨询一下订单问题', isSelf: false, type: 'text', time: '10:00:15' },
      { id: 3, userId, username: '客服', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', content: '您好，请问有什么可以帮您？', isSelf: true, type: 'text', time: '10:00:20' },
      { id: 4, userId, username: userData[userId]?.nickname || '用户', avatar: userData[userId]?.avatar, content: '我的订单什么时候发货？', isSelf: false, type: 'text', time: '10:00:30' },
      { id: 5, userId, username: '客服', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', content: '请稍等，我帮您查询一下订单状态。', isSelf: true, type: 'text', time: '10:00:35' },
      { id: 6, userId, username: '客服', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', content: '查询到您的订单预计今天下午发货，物流信息会在发货后更新。', isSelf: true, type: 'text', time: '10:00:45' },
      { id: 7, userId, username: userData[userId]?.nickname || '用户', avatar: userData[userId]?.avatar, content: '好的，谢谢！', isSelf: false, type: 'text', time: '10:01:00' },
      { id: 8, userId, username: userData[userId]?.nickname || '用户', avatar: userData[userId]?.avatar, content: 'https://img14.360buyimg.com/n1/jfs/t1/196780/36/25363/302991/648d1359F8b7c3f90/9d8b0b8c3f6f0f16.jpg', isSelf: false, type: 'image', time: '10:01:30' },
      { id: 9, userId, username: userData[userId]?.nickname || '用户', avatar: userData[userId]?.avatar, content: '这是我收到的商品，有点问题', isSelf: false, type: 'text', time: '10:01:45' },
    ]
    
    messages.value = mockMessages
  } catch (error) {
    console.error('加载消息失败:', error)
    ElMessage.error('加载消息失败')
  } finally {
    loading.value = false
  }
}

const loadHistory = async () => {
  if (loadingHistory.value) return
  
  loadingHistory.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    const historyMessages = [
      { id: -3, userId: currentUser.value.id, username: '系统', type: 'system', content: '以下是历史消息', time: '昨天 15:30:00' },
      { id: -2, userId: currentUser.value.id, username: currentUser.value.nickname, avatar: currentUser.value.avatar, content: '您好，在吗？', isSelf: false, type: 'text', time: '昨天 15:30:05' },
      { id: -1, userId: currentUser.value.id, username: '客服', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', content: '您好，有什么可以帮您的？', isSelf: true, type: 'text', time: '昨天 15:30:10' },
    ]
    
    messages.value = [...historyMessages, ...messages.value]
    ElMessage.success('历史消息加载完成')
  } catch (error) {
    console.error('加载历史消息失败:', error)
    ElMessage.error('加载历史消息失败')
  } finally {
    loadingHistory.value = false
  }
}

const sendMessage = async () => {
  if (!messageInput.value.trim() || !currentUser.value) return
  
  sending.value = true
  const content = messageInput.value.trim()
  messageInput.value = ''
  
  const newMessage = {
    id: Date.now(),
    userId: currentUser.value.id,
    username: '客服',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
    content,
    isSelf: true,
    type: 'text',
    time: formatTime(new Date())
  }
  
  messages.value.push(newMessage)
  
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    const replyContent = getAutoReply(content)
    const replyMessage = {
      id: Date.now() + 1,
      userId: currentUser.value.id,
      username: currentUser.value.nickname || currentUser.value.username,
      avatar: currentUser.value.avatar,
      content: replyContent,
      isSelf: false,
      type: 'text',
      time: formatTime(new Date())
    }
    
    messages.value.push(replyMessage)
    currentUser.value.lastMessage = replyContent
    currentUser.value.lastTime = replyMessage.time
    
    scrollToBottom()
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

const getAutoReply = (content) => {
  if (content.includes('发货')) return '好的，我帮您催一下仓库尽快发货。'
  if (content.includes('退款')) return '请您在订单详情页申请退款，我们会尽快处理。'
  if (content.includes('物流')) return '我帮您查询一下物流信息，请稍等。'
  if (content.includes('质量')) return '非常抱歉给您带来不好的体验，我们可以为您退换货。'
  if (content.includes('谢谢') || content.includes('感谢')) return '不客气，很高兴能帮到您！'
  return '好的，我已经收到您的消息，会尽快为您处理。'
}

const handleImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  
  const reader = new FileReader()
  reader.onload = (e) => {
    const imageMessage = {
      id: Date.now(),
      userId: currentUser.value.id,
      username: '客服',
      avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
      content: e.target.result,
      isSelf: true,
      type: 'image',
      time: formatTime(new Date())
    }
    messages.value.push(imageMessage)
    scrollToBottom()
  }
  reader.readAsDataURL(file)
  
  return false
}

const insertQuickReply = (reply) => {
  messageInput.value = reply
  showQuickReply.value = false
}

const closeChat = () => {
  currentUser.value = null
  messages.value = []
}

const handleScroll = (e) => {
  if (e.target.scrollTop === 0 && messages.value.length > 0) {
    loadHistory()
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const formatTime = (date) => {
  const pad = (n) => n.toString().padStart(2, '0')
  return `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const userData = {
  1: { nickname: '张三', avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png' },
  2: { nickname: '李四', avatar: 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png' },
  3: { nickname: '王五', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
  4: { nickname: '赵六', avatar: '' },
  5: { nickname: 'VIP用户', avatar: '' },
}

const loadUsers = () => {
  loading.value = true
  try {
    const mockUsers = [
      { id: 1, username: 'zhangsan', nickname: '张三', avatar: userData[1].avatar, online: true, unread: 3, lastMessage: '这是我收到的商品，有点问题', lastTime: '10:01', vip: false },
      { id: 2, username: 'lisi', nickname: '李四', avatar: userData[2].avatar, online: true, unread: 0, lastMessage: '好的，谢谢！', lastTime: '09:45', vip: false },
      { id: 3, username: 'wangwu', nickname: '王五', avatar: userData[3].avatar, online: false, unread: 1, lastMessage: '请问退款什么时候到账？', lastTime: '昨天', vip: false },
      { id: 4, username: 'zhaoliu', nickname: '赵六', avatar: '', online: true, unread: 0, lastMessage: '物流信息怎么不更新？', lastTime: '昨天', vip: false },
      { id: 5, username: 'vipuser', nickname: 'VIP用户', avatar: '', online: true, unread: 5, lastMessage: '我要投诉！', lastTime: '08:30', vip: true },
      { id: 6, username: 'user001', nickname: '用户001', avatar: '', online: false, unread: 0, lastMessage: '好的，没问题', lastTime: '前天', vip: false },
    ]
    onlineUsers.value = mockUsers
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const initWebSocket = () => {
  try {
    console.log('WebSocket 初始化（模拟）')
    setInterval(() => {
      if (onlineUsers.value.length > 0 && Math.random() > 0.7) {
        const randomUser = onlineUsers.value[Math.floor(Math.random() * onlineUsers.value.length)]
        if (randomUser && !randomUser.unread) {
          randomUser.unread = Math.floor(Math.random() * 3) + 1
        }
      }
    }, 10000)
  } catch (error) {
    console.error('WebSocket 连接失败:', error)
  }
}

onMounted(() => {
  loadUsers()
  initWebSocket()
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped>
.customer-service {
  padding: 0;
  height: calc(100vh - 140px);
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  margin: 0;
  color: #333;
}

.cs-card {
  height: 100%;
}

.cs-container {
  display: flex;
  height: calc(100vh - 200px);
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}

.user-sidebar {
  width: 320px;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  background: #fafafa;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.user-search {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
}

.user-list {
  flex: 1;
  overflow-y: auto;
}

.user-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
  background: #fff;
}

.user-item:hover {
  background: #f5f7fa;
}

.user-item.active {
  background: #ecf5ff;
}

.user-avatar {
  position: relative;
  margin-right: 12px;
}

.online-status {
  position: absolute;
  right: -2px;
  bottom: -2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid #fff;
}

.online-status.online {
  background: #67c23a;
}

.online-status.offline {
  background: #c0c4cc;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.last-message {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  margin-left: 8px;
}

.message-time {
  font-size: 12px;
  color: #c0c4cc;
  margin-bottom: 4px;
}

.unread-badge {
  margin-top: 4px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.no-user-selected {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
}

.chat-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.chat-username {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-id {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.chat-actions {
  display: flex;
  gap: 8px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

.loading-more {
  text-align: center;
  padding: 12px;
  color: #909399;
  font-size: 12px;
}

.no-messages {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
}

.message-item.is-self {
  flex-direction: row-reverse;
}

.message-item.is-system {
  justify-content: center;
}

.system-message {
  text-align: center;
}

.message-avatar {
  flex-shrink: 0;
}

.message-item.is-self .message-avatar {
  margin-left: 12px;
}

.message-item:not(.is-self) .message-avatar {
  margin-right: 12px;
}

.message-content {
  max-width: 60%;
}

.message-item.is-self .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-info {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.message-item.is-self .message-info {
  text-align: right;
}

.message-sender {
  margin-right: 8px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 8px;
  background: #fff;
  word-break: break-word;
  line-height: 1.6;
  font-size: 14px;
  color: #303133;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-bubble.self-bubble {
  background: #409eff;
  color: #fff;
}

.input-area {
  border-top: 1px solid #e4e7ed;
  padding: 12px 20px;
  background: #fff;
}

.toolbar {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.quick-replies {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 4px;
}

.quick-reply-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.quick-reply-tag:hover {
  transform: scale(1.05);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.tip {
  font-size: 12px;
  color: #909399;
}
</style>
