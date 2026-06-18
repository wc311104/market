import request from '../utils/request'

export const getCsConversations = () => {
  return request({
    url: '/cs/conversations',
    method: 'get'
  })
}

export const getCsMessages = (conversationId) => {
  return request({
    url: `/cs/messages/${conversationId}`,
    method: 'get'
  })
}

export const sendCsMessage = (data) => {
  return request({
    url: '/cs/send',
    method: 'post',
    data
  })
}
