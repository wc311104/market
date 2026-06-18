import request from '../utils/request'
import { useUserStore } from '../store/modules/user'

export const searchProducts = (params) => {
  return request({
    url: '/ai/search',
    method: 'get',
    params
  })
}

export const recommendProducts = (params) => {
  return request({
    url: '/ai/recommend',
    method: 'get',
    params
  })
}

export const chatWithAI = (data) => {
  return request({
    url: '/ai/chat',
    method: 'post',
    data
  })
}

export const getChatSessions = () => {
  return request({
    url: '/ai/conversations',
    method: 'get'
  })
}

export const createChatSession = (data) => {
  return request({
    url: '/ai/conversation',
    method: 'post',
    data
  })
}

export const deleteChatSession = (id) => {
  return request({
    url: `/ai/conversation/${id}`,
    method: 'delete'
  })
}

export const updateChatSession = (id, data) => {
  return request({
    url: `/ai/conversation/${id}`,
    method: 'put',
    data
  })
}

export const getChatMessages = (sessionId) => {
  return request({
    url: `/ai/conversation/${sessionId}`,
    method: 'get'
  })
}

export const streamChatMessage = (data, onChunk, signal) => {
  return new Promise((resolve, reject) => {
    // 使用 fetch 替代 EventSource，支持添加 Authorization 头部
    const userStore = useUserStore()
    const headers = {}
    if (userStore.token) {
      headers['Authorization'] = `Bearer ${userStore.token}`
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    if (data.conversationId) params.append('conversationId', data.conversationId)
    if (data.message) params.append('message', data.message)
    if (data.model) params.append('model', data.model)
    if (data.useRag !== undefined) params.append('useRag', data.useRag)
    
    const url = '/api/ai/stream?' + params.toString()
    
    fetch(url, {
      method: 'GET',
      headers: headers,
      signal: signal
    })
    .then(response => {
      if (!response.ok) {
        throw new Error('请求失败: ' + response.status)
      }
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      
      const read = () => {
        reader.read().then(({ done, value }) => {
          if (done) {
            resolve()
            return
          }
          const chunk = decoder.decode(value, { stream: true })
          buffer += chunk
          
          // 按行分割处理 SSE 数据
          const lines = buffer.split('\n')
          buffer = lines.pop() || '' // 保留不完整的一行到 buffer 中
          
          for (const line of lines) {
            const trimmedLine = line.trim()
            if (!trimmedLine) continue
            
            // 处理 event: xxx
            if (trimmedLine.startsWith('event:')) {
              continue
            }
            
            // 处理 data: xxx
            if (trimmedLine.startsWith('data:')) {
              const data = trimmedLine.slice(5).trim()
              if (data === '[DONE]') {
                resolve()
                return
              } else if (onChunk && data) {
                onChunk(data)
              }
            }
          }
          
          read()
        }).catch(reject)
      }
      read()
    })
    .catch(error => {
      if (error.name === 'AbortError') {
        resolve()
      } else {
        reject(error)
      }
    })
  })
}