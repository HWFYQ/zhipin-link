import request from './request'

/**
 * 获取面试聊天记录
 * @param {number} interviewId 面试ID
 */
export const getChatHistoryApi = (interviewId) => {
  return request({
    url: `/chat/history/${interviewId}`,
    method: 'GET'
  })
}

/**
 * 发送聊天消息
 * @param {object} data 消息数据
 */
export const sendMessageApi = (data) => {
  return request({
    url: '/chat/send',
    method: 'POST',
    data
  })
}

/**
 * 标记消息为已读
 * @param {number} interviewId 面试ID
 */
export const markMessagesAsReadApi = (interviewId) => {
  return request({
    url: `/chat/read/${interviewId}`,
    method: 'PUT'
  })
}

/**
 * 获取未读消息数量
 */
export const getUnreadCountApi = () => {
  return request({
    url: '/chat/unread',
    method: 'GET'
  })
}
