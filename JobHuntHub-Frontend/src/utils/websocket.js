/**
 * WebSocket连接管理工具
 * 实现单例模式，确保整个应用只有一个WebSocket连接
 */

import { ElMessage } from 'element-plus'

class WebSocketManager {
  constructor() {
    this.ws = null
    this.wsConnected = false
    this.reconnectAttempts = 0
    this.MAX_RECONNECT_ATTEMPTS = 5
    this.heartbeatTimer = null
    this.messageHandlers = new Map()
    this.userId = null
    this.pendingMessages = []
  }

  /**
   * 初始化WebSocket连接
   * @param {number} userId - 当前用户ID
   * @returns {WebSocket} - WebSocket实例
   */
  init(userId) {
    if (!userId) {
      console.error('初始化WebSocket失败: 用户ID不能为空')
      return null
    }

    this.userId = userId

    // 如果已经有连接且连接正常，直接返回
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      return this.ws
    }

    // 关闭之前的连接
    this.close()

    // 创建新连接
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    const wsUrl = apiBaseUrl.replace('http', 'ws') + '/ws/chat'
    
    this.ws = new WebSocket(wsUrl)
    
    this.ws.onopen = () => {
      console.log('WebSocket连接已建立')
      this.wsConnected = true
      this.reconnectAttempts = 0
      
      // 发送初始化消息，绑定当前用户ID
      this.send({
        type: 'init',
        userId: this.userId
      })
      
      // 开始发送心跳包
      this.startHeartbeat()

      // 发送之前积累的消息
      if (this.pendingMessages.length > 0) {
        this.pendingMessages.forEach(msg => {
          this.send(msg)
        })
        this.pendingMessages = []
      }
    }
    
    this.ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        
        // 处理不同类型的消息
        switch (data.type) {
          case 'chat':
            this.notifyHandlers('chat', data)
            break
          case 'init_ack':
            console.log('WebSocket初始化确认:', data)
            this.notifyHandlers('init_ack', data)
            break
          case 'pong':
            // 心跳响应，不需要处理
            break
          default:
            console.log('收到未知类型的消息:', data)
            this.notifyHandlers('unknown', data)
        }
      } catch (error) {
        console.error('处理消息时出错:', error)
      }
    }
    
    this.ws.onclose = () => {
      console.log('WebSocket连接已关闭')
      this.wsConnected = false
      
      // 清除心跳定时器
      if (this.heartbeatTimer) {
        clearInterval(this.heartbeatTimer)
        this.heartbeatTimer = null
      }
      
      // 尝试重新连接
      if (this.reconnectAttempts < this.MAX_RECONNECT_ATTEMPTS) {
        this.reconnectAttempts++
        setTimeout(() => {
          console.log(`尝试重新连接 (${this.reconnectAttempts}/${this.MAX_RECONNECT_ATTEMPTS})...`)
          this.init(this.userId)
        }, 3000) // 3秒后重试
      } else {
        ElMessage.error('WebSocket连接失败，请刷新页面重试')
      }
    }
    
    this.ws.onerror = (error) => {
      console.error('WebSocket错误:', error)
      this.wsConnected = false
    }

    return this.ws
  }

  /**
   * 发送消息
   * @param {object} data - 要发送的消息对象
   */
  send(data) {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) {
      // 如果连接未建立，将消息加入待发送队列
      this.pendingMessages.push(data)
      return
    }
    
    try {
      this.ws.send(JSON.stringify(data))
    } catch (error) {
      console.error('发送消息失败:', error)
    }
  }

  /**
   * 注册消息处理器
   * @param {string} type - 消息类型
   * @param {function} handler - 处理函数
   * @param {string} componentId - 组件ID，用于区分不同组件的处理器
   */
  registerHandler(type, handler, componentId) {
    if (!this.messageHandlers.has(type)) {
      this.messageHandlers.set(type, new Map())
    }
    
    this.messageHandlers.get(type).set(componentId, handler)
  }

  /**
   * 移除消息处理器
   * @param {string} componentId - 组件ID
   */
  removeHandlers(componentId) {
    for (const [type, handlers] of this.messageHandlers.entries()) {
      if (handlers.has(componentId)) {
        handlers.delete(componentId)
      }
    }
  }

  /**
   * 通知所有注册的处理器
   * @param {string} type - 消息类型
   * @param {object} data - 消息数据
   */
  notifyHandlers(type, data) {
    const handlers = this.messageHandlers.get(type)
    if (handlers) {
      for (const handler of handlers.values()) {
        handler(data)
      }
    }
  }

  /**
   * 开始发送心跳包
   */
  startHeartbeat() {
    // 清除之前的心跳定时器
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
    }
    
    this.heartbeatTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.send({ type: 'ping' })
      }
    }, 30000) // 每30秒发送一次心跳
  }

  /**
   * 关闭WebSocket连接
   */
  close() {
    if (this.ws) {
      // 清除心跳定时器
      if (this.heartbeatTimer) {
        clearInterval(this.heartbeatTimer)
        this.heartbeatTimer = null
      }
      
      // 关闭连接
      if (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING) {
        this.ws.close()
      }
      
      this.ws = null
      this.wsConnected = false
    }
  }
}

// 创建单例
const webSocketManager = new WebSocketManager()

export default webSocketManager
