<template>
  <div class="ai-assistant">
    <div class="container">
      <div class="ai-container">
        <div class="sidebar">
          <div class="sidebar-header">
            <el-button 
              type="primary" 
              class="new-chat-btn"
              @click="createNewSession"
            >
              <el-icon><Plus /></el-icon>
              新建对话
            </el-button>
          </div>
          <div class="model-select">
            <span class="model-label">选择模型：</span>
            <el-select v-model="selectedModel" size="small" style="width: 100%;">
              <el-option 
                v-for="model in modelList" 
                :key="model.value" 
                :label="model.label" 
                :value="model.value"
              />
            </el-select>
          </div>
          <div class="session-list" v-loading="sessionLoading">
            <div 
              v-for="session in sessions" 
              :key="session.id" 
              class="session-item"
              :class="{ active: currentSessionId === session.id }"
              @click="selectSession(session.id)"
            >
              <el-icon class="session-icon"><ChatDotRound /></el-icon>
              <span class="session-title">{{ session.title || '新对话' }}</span>
              <el-dropdown class="session-menu" @click.stop>
                <el-icon><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click.stop="renameSession(session)">
                      <el-icon><Edit /></el-icon>
                      重命名
                    </el-dropdown-item>
                    <el-dropdown-item @click.stop="deleteSession(session.id)" divided>
                      <el-icon><Delete /></el-icon>
                      删除对话
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <el-empty v-if="sessions.length === 0" description="暂无对话记录" :image-size="60" />
          </div>
        </div>

        <div class="main-content">
          <div class="chat-header">
            <div class="chat-title">
              <el-icon :size="28" color="#409EFF"><ChatDotRound /></el-icon>
              <div>
                <h3>{{ currentSession?.title || 'AI智能助手' }}</h3>
                <p>您的专属购物顾问，随时为您服务</p>
              </div>
            </div>
            <div class="chat-actions">
              <el-tooltip content="清空对话">
                <el-button circle @click="clearMessages">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </div>

          <div class="chat-messages" ref="messagesContainer" v-loading="messagesLoading">
            <div v-if="messages.length === 0" class="welcome-section">
              <div class="welcome-content">
                <el-icon :size="64" color="#409EFF"><ChatDotRound /></el-icon>
                <h2>欢迎使用 AI 智能助手</h2>
                <p>我可以帮您推荐商品、解答购物疑问、处理售后问题</p>
                <div class="suggestions">
                  <div class="suggestion-item" @click="sendSuggestion('推荐几款热门商品')">
                    <el-icon><TrendCharts /></el-icon>
                    <span>推荐几款热门商品</span>
                  </div>
                  <div class="suggestion-item" @click="sendSuggestion('今年流行什么款式')">
                    <el-icon><Present /></el-icon>
                    <span>今年流行什么款式</span>
                  </div>
                  <div class="suggestion-item" @click="sendSuggestion('如何申请退换货')">
                    <el-icon><Service /></el-icon>
                    <span>如何申请退换货</span>
                  </div>
                  <div class="suggestion-item" @click="sendSuggestion('有什么优惠活动')">
                    <el-icon><Discount /></el-icon>
                    <span>有什么优惠活动</span>
                  </div>
                </div>
              </div>
            </div>

            <div v-else class="messages-list">
              <div 
                v-for="(message, index) in messages" 
                :key="index" 
                class="message-item"
                :class="{ user: message.role === 'user', assistant: message.role === 'assistant' }"
              >
                <el-avatar 
                  :size="40" 
                  :src="message.role === 'user' ? userStore.userInfo?.avatar : ''"
                  :class="message.role === 'user' ? 'user-avatar' : 'ai-avatar'"
                >
                  {{ message.role === 'user' 
                    ? userStore.userInfo?.username?.charAt(0)?.toUpperCase() 
                    : 'AI' 
                  }}
                </el-avatar>
                <div class="message-content">
                  <div class="message-bubble">
                    <template v-if="message.role === 'user'">
                      {{ message.content }}
                    </template>
                    <template v-else>
                      <template v-if="message.isStreaming">
                        {{ message.displayContent }}
                        <span class="typing-cursor">|</span>
                      </template>
                      <template v-else>
                        <!-- 解析AI回复中的商品列表 -->
                        <div class="ai-response">
                          <template v-if="message._parsed">
                            <div
                              v-for="(part, pIndex) in message._parsedText.split('\n')"
                              :key="'t-' + pIndex"
                              class="ai-text-line"
                            >{{ part }}</div>

                            <!-- 商品卡片列表 -->
                            <div
                              v-if="message._parsedProducts.length > 0"
                              class="product-cards-grid"
                            >
                              <div
                                v-for="product in message._parsedProducts"
                                :key="product.id"
                                class="ai-product-card"
                                @click="goToProduct(product.id)"
                              >
                                <div class="ai-product-img">
                                  <img :src="getProductImageUrl(product)" :alt="product.name" @error="e => e.target.src = defaultProductImage" />
                                </div>
                                <div class="ai-product-info">
                                  <h4 class="ai-product-name">{{ product.name }}</h4>
                                  <p class="ai-product-subtitle">{{ product.subtitle || '精选好物' }}</p>
                                  <div class="ai-product-price-row">
                                    <span class="ai-product-price">¥{{ product.price }}</span>
                                    <span
                                      v-if="product.originalPrice && product.originalPrice > product.price"
                                      class="ai-product-original-price"
                                    >¥{{ product.originalPrice }}</span>
                                  </div>
                                  <div class="ai-product-footer">
                                    <span class="ai-product-sales">已售{{ product.sales || 0 }}件</span>
                                    <span class="ai-product-link">查看详情 →</span>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </template>
                          <template v-else>
                            {{ message.content }}
                          </template>
                        </div>
                      </template>
                    </template>
                  </div>
                  <div class="message-time">
                    {{ formatTime(message.createTime) }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="chat-input-area">
            <div class="input-wrapper">
              <el-input
                v-model="inputMessage"
                type="textarea"
                :rows="1"
                placeholder="输入消息，Enter 发送，Shift+Enter 换行"
                :disabled="isSending"
                autosize
                resize="none"
                @keydown.enter.exact="handleSend"
                @keydown.enter.shift.exact.prevent
                class="message-input"
              />
              <el-button 
                type="primary" 
                :disabled="!inputMessage.trim() || isSending"
                :loading="isSending"
                @click="handleSend"
                class="send-btn"
              >
                <el-icon><Promotion /></el-icon>
              </el-button>
            </div>
            <div class="input-tips">
              <span>当前模型：{{ getModelLabel(selectedModel) }}</span>
              <span>按 Enter 发送，Shift+Enter 换行</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showRenameDialog" title="重命名对话" width="400px">
      <el-form :model="renameForm" ref="renameFormRef" label-width="0">
        <el-form-item prop="title">
          <el-input v-model="renameForm.title" placeholder="请输入对话标题" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRenameDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmRename">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/modules/user'
import {
  getChatSessions,
  createChatSession,
  deleteChatSession,
  updateChatSession,
  getChatMessages,
  streamChatMessage
} from '../../api/ai'
import { getProductList } from '../../api/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, ChatDotRound, MoreFilled, Edit, Delete,
  TrendCharts, Present, Service, Discount, Promotion
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()

// 默认商品图片
const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20shopping%20ecommerce%20default%20image&image_size=square'

// 商品图片缓存 (id -> mainImage)
const productImageMap = ref({})

// 加载商品图片映射
async function loadProductImageMap() {
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 100 })
    const map = {}
    ;(res.list || []).forEach(p => {
      if (p.id && p.mainImage) {
        map[p.id] = p.mainImage
      }
    })
    productImageMap.value = map
  } catch (e) {
    console.error('加载商品图片映射失败:', e)
  }
}

// 获取商品图片（优先用解析数据，fallback到缓存）
function getProductImageUrl(product) {
  if (product && product.mainImage && product.mainImage.startsWith('/upload/')) {
    return product.mainImage
  }
  if (product && product.id && productImageMap.value[product.id]) {
    return productImageMap.value[product.id]
  }
  return defaultProductImage
}

/**
 * 解析AI回复中的商品列表
 * 返回 { text: string, products: Array }
 */
function parseAiResponse(content) {
  if (!content) return { text: '', products: [] }

  const startTag = '[PRODUCT_LIST_START]'
  const endTag = '[PRODUCT_LIST_END]'

  const startIndex = content.indexOf(startTag)
  const endIndex = content.indexOf(endTag)

  if (startIndex === -1 || endIndex === -1) {
    return { text: content, products: [] }
  }

  const beforeText = content.substring(0, startIndex).trim()
  const afterText = content.substring(endIndex + endTag.length).trim()
  const jsonStr = content.substring(startIndex + startTag.length, endIndex).trim()

  let products = []
  try {
    // 匹配每行中的JSON对象（以{开头，以}结尾）
    const jsonLines = jsonStr.match(/\{[^{}]+\}/g) || []
    products = jsonLines.map(line => {
      try {
        return JSON.parse(line)
      } catch (e) {
        return null
      }
    }).filter(p => p && p.id)
  } catch (e) {
    console.error('解析商品列表失败:', e)
  }

  return { text: (beforeText + '\n' + afterText).trim(), products }
}

/**
 * 为消息对象附加解析后的商品数据（缓存）
 */
function enrichMessageWithProducts(message) {
  if (!message || !message.content) return
  if (message._parsed) return // 已解析过
  const parsed = parseAiResponse(message.content)
  message._parsedText = parsed.text
  message._parsedProducts = parsed.products
  message._parsed = true
}

/**
 * 跳转到商品详情页
 */
function goToProduct(productId) {
  router.push({ path: '/product/' + productId })
}

const sessionLoading = ref(false)
const messagesLoading = ref(false)
const isSending = ref(false)
const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const inputMessage = ref('')
const selectedModel = ref('gpt-3.5')
const messagesContainer = ref(null)

const showRenameDialog = ref(false)
const renameFormRef = ref(null)
const renameForm = reactive({
  id: null,
  title: ''
})

const modelList = [
  { value: 'gpt-3.5', label: 'GPT-3.5（推荐）' },
  { value: 'gpt-4', label: 'GPT-4（更智能）' },
  { value: 'qwen-turbo', label: '通义千问' }
]

const currentSession = ref(null)
let streamAbortController = null

const getModelLabel = (value) => {
  const model = modelList.find(m => m.value === value)
  return model ? model.label : value
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      const container = messagesContainer.value.querySelector('.messages-list') || messagesContainer.value
      container.scrollTop = container.scrollHeight
    }
  })
}

const loadSessions = async () => {
  sessionLoading.value = true
  try {
    const res = await getChatSessions()
    sessions.value = res || []
  } catch (error) {
    console.error('加载会话列表失败:', error)
  } finally {
    sessionLoading.value = false
  }
}

const createNewSession = async () => {
  try {
    const res = await createChatSession({ 
      title: '新对话',
      model: selectedModel.value
    })
    sessions.value.unshift(res)
    selectSession(res.id)
  } catch (error) {
    ElMessage.error('创建对话失败')
  }
}

const selectSession = async (id) => {
  currentSessionId.value = id
  currentSession.value = sessions.value.find(s => s.id === id)
  messagesLoading.value = true
  
  try {
    const res = await getChatMessages(id)
    messages.value = (res || []).map(msg => ({
      ...msg,
      displayContent: msg.content,
      isStreaming: false
    }))
    // 解析历史消息中的商品数据
    messages.value.forEach(enrichMessageWithProducts)
  } catch (error) {
    console.error('加载消息失败:', error)
  } finally {
    messagesLoading.value = false
  }
  
  scrollToBottom()
}

const renameSession = (session) => {
  renameForm.id = session.id
  renameForm.title = session.title
  showRenameDialog.value = true
}

const confirmRename = async () => {
  try {
    await updateChatSession(renameForm.id, { title: renameForm.title })
    const session = sessions.value.find(s => s.id === renameForm.id)
    if (session) {
      session.title = renameForm.title
    }
    if (currentSessionId.value === renameForm.id && currentSession.value) {
      currentSession.value.title = renameForm.title
    }
    ElMessage.success('重命名成功')
    showRenameDialog.value = false
  } catch (error) {
    ElMessage.error('重命名失败')
  }
}

const deleteSession = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该对话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteChatSession(id)
    sessions.value = sessions.value.filter(s => s.id !== id)
    if (currentSessionId.value === id) {
      currentSessionId.value = null
      currentSession.value = null
      messages.value = []
    }
    ElMessage.success('删除成功')
  } catch {}
}

const clearMessages = async () => {
  try {
    await ElMessageBox.confirm('确定要清空当前对话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    messages.value = []
    ElMessage.success('已清空')
  } catch {}
}

const sendSuggestion = (content) => {
  inputMessage.value = content
  handleSend()
}

const handleSend = async () => {
  const content = inputMessage.value.trim()
  if (!content || isSending.value) return
  
  if (!currentSessionId.value) {
    await createNewSession()
    if (!currentSessionId.value) return
  }
  
  const userMessage = {
    role: 'user',
    content: content,
    createTime: new Date().toISOString()
  }
  messages.value.push(userMessage)
  
  const assistantMessage = {
    role: 'assistant',
    content: '',
    displayContent: '',
    isStreaming: true,
    createTime: new Date().toISOString()
  }
  messages.value.push(assistantMessage)
  
  inputMessage.value = ''
  isSending.value = true
  scrollToBottom()
  
  try {
    if (streamAbortController) {
      streamAbortController.abort()
    }
    streamAbortController = new AbortController()
    
    await streamChatMessage(
      {
        conversationId: currentSessionId.value,
        message: content,
        model: selectedModel.value
      },
      (chunk) => {
        if (assistantMessage.displayContent === '' && chunk) {
          assistantMessage.displayContent = ''
        }
        assistantMessage.displayContent += chunk || ''
        scrollToBottom()
      },
      streamAbortController.signal
    )
    
    assistantMessage.content = assistantMessage.displayContent
    assistantMessage.isStreaming = false
    enrichMessageWithProducts(assistantMessage)
    
  } catch (error) {
    console.error('发送消息失败:', error)
    if (assistantMessage.displayContent === '') {
      assistantMessage.displayContent = '抱歉，我暂时无法回答您的问题，请稍后再试。'
    }
    assistantMessage.isStreaming = false
  } finally {
    isSending.value = false
    streamAbortController = null
    scrollToBottom()
  }
}

watch(currentSessionId, () => {
  currentSession.value = sessions.value.find(s => s.id === currentSessionId.value)
})

onMounted(async () => {
  await loadSessions()
  await loadProductImageMap()
  if (sessions.value.length > 0) {
    selectSession(sessions.value[0].id)
  }
})
</script>

<style scoped>
.ai-assistant {
  padding: 20px 0 40px;
  min-height: calc(100vh - 300px);
}

.ai-container {
  display: flex;
  height: calc(100vh - 200px);
  min-height: 600px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.sidebar {
  width: 280px;
  background: #f5f7fa;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
}

.new-chat-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
}

.model-select {
  padding: 0 20px 20px;
  border-bottom: 1px solid #ebeef5;
}

.model-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.session-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 5px;
}

.session-item:hover {
  background: #ebeef5;
}

.session-item.active {
  background: #ecf5ff;
  color: #409EFF;
}

.session-icon {
  flex-shrink: 0;
}

.session-title {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-menu {
  opacity: 0;
  transition: opacity 0.2s;
}

.session-item:hover .session-menu {
  opacity: 1;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 15px;
}

.chat-title h3 {
  font-size: 18px;
  color: #333;
  margin: 0 0 4px;
}

.chat-title p {
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafafa;
}

.welcome-section {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.welcome-content {
  text-align: center;
  max-width: 600px;
}

.welcome-content h2 {
  font-size: 28px;
  color: #333;
  margin: 20px 0 10px;
}

.welcome-content > p {
  font-size: 15px;
  color: #666;
  margin: 0 0 30px;
}

.suggestions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: left;
}

.suggestion-item:hover {
  border-color: #409EFF;
  background: #ecf5ff;
  transform: translateY(-2px);
}

.suggestion-item .el-icon {
  font-size: 24px;
  color: #409EFF;
  flex-shrink: 0;
}

.suggestion-item span {
  font-size: 14px;
  color: #333;
}

.messages-list {
  max-width: 800px;
  margin: 0 auto;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-item.assistant {
  flex-direction: row;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.ai-avatar {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
}

.message-item.user .message-content {
  align-items: flex-end;
}

.message-item.assistant .message-content {
  align-items: flex-start;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  font-size: 15px;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message-item.user .message-bubble {
  background: #409EFF;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-item.assistant .message-bubble {
  background: #fff;
  border: 1px solid #ebeef5;
  color: #333;
  border-bottom-left-radius: 4px;
}

.typing-cursor {
  animation: blink 1s infinite;
  color: #409EFF;
  font-weight: bold;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
  padding: 0 8px;
}

.chat-input-area {
  padding: 20px;
  border-top: 1px solid #ebeef5;
  background: #fff;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.message-input {
  flex: 1;
}

.message-input :deep(.el-textarea__inner) {
  border-radius: 20px;
  padding: 12px 20px;
  font-size: 15px;
  line-height: 1.5;
  max-height: 150px;
}

.send-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.input-tips {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  padding: 0 8px;
}

.input-tips span {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .ai-container {
    flex-direction: column;
    height: auto;
  }
  
  .sidebar {
    width: 100%;
    height: auto;
    border-right: none;
    border-bottom: 1px solid #ebeef5;
  }
  
  .main-content {
    min-height: 500px;
  }
  
  .suggestions {
    grid-template-columns: 1fr;
  }
  
  .message-content {
    max-width: 85%;
  }
  
  .input-tips {
    flex-direction: column;
    gap: 5px;
  }
}

/* AI回复中的商品卡片 */
.ai-response {
  width: 100%;
}

.ai-text-line {
  line-height: 1.6;
}

.product-cards-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-top: 14px;
}

.ai-product-card {
  display: flex;
  gap: 10px;
  padding: 10px;
  background: #f8f9fc;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid transparent;
}

.ai-product-card:hover {
  background: #fff;
  border-color: #409EFF;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.15);
  transform: translateY(-2px);
}

.ai-product-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  background: #eee;
}

.ai-product-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ai-product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.ai-product-name {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ai-product-subtitle {
  font-size: 11px;
  color: #909399;
  margin: 0 0 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ai-product-price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.ai-product-price {
  font-size: 15px;
  font-weight: bold;
  color: #F56C6C;
}

.ai-product-original-price {
  font-size: 11px;
  color: #c0c4cc;
  text-decoration: line-through;
}

.ai-product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
}

.ai-product-sales {
  font-size: 11px;
  color: #b0b4bc;
}

.ai-product-link {
  font-size: 11px;
  color: #409EFF;
  font-weight: 500;
}

@media (max-width: 768px) {
  .product-cards-grid {
    grid-template-columns: 1fr;
  }
}
</style>
