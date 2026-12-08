package com.echoofmemories.project.websocket;

import com.echoofmemories.project.entity.ChatMessage;
import com.echoofmemories.project.service.ChatMessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket聊天处理器
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);
    
    // 用户ID -> WebSocket会话
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    // WebSocket会话ID -> 用户ID
    private final Map<String, Long> sessionUsers = new ConcurrentHashMap<>();
    
    @Autowired
    private ChatMessageService chatMessageService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接已建立: {}", session.getId());
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到消息: {}", payload);
        
        try {
            // 解析消息
            Map<String, Object> msgData = objectMapper.readValue(payload, Map.class);
            String type = (String) msgData.get("type");
            
            // 处理不同类型的消息
            switch (type) {
                case "init" -> handleInit(session, msgData);
                case "chat" -> handleChat(session, msgData);
                case "ping" -> sendToSession(session, Map.of("type", "pong"));
                default -> log.warn("未知消息类型: {}", type);
            }
        } catch (Exception e) {
            log.error("处理消息时出错", e);
            sendToSession(session, Map.of(
                "type", "error",
                "message", "消息处理失败"
            ));
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        Long userId = sessionUsers.get(sessionId);
        
        if (userId != null) {
            userSessions.remove(userId);
            sessionUsers.remove(sessionId);
            log.info("用户 {} 已断开连接", userId);
        }
        
        log.info("WebSocket连接已关闭: {}, 状态: {}", sessionId, status);
    }
    
    /**
     * 处理初始化消息，绑定用户ID和会话
     */
    private void handleInit(WebSocketSession session, Map<String, Object> msgData) {
        Long userId = Long.valueOf(msgData.get("userId").toString());
        String sessionId = session.getId();
        
        // 移除旧会话（如果存在）
        WebSocketSession oldSession = userSessions.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            try {
                oldSession.close();
            } catch (IOException e) {
                log.error("关闭旧会话时出错", e);
            }
        }
        
        // 绑定新会话
        userSessions.put(userId, session);
        sessionUsers.put(sessionId, userId);
        
        log.info("用户 {} 已初始化WebSocket连接", userId);
        
        // 发送确认消息
        sendToSession(session, Map.of(
            "type", "init_ack",
            "userId", userId,
            "message", "连接已建立"
        ));
    }
    
    /**
     * 处理聊天消息
     */
    private void handleChat(WebSocketSession session, Map<String, Object> msgData) {
        Long senderId = Long.valueOf(msgData.get("senderId").toString());
        Long receiverId = Long.valueOf(msgData.get("receiverId").toString());
        String content = (String) msgData.get("content");
        Integer interviewId = Integer.valueOf(msgData.get("interviewId").toString());
        
        // 创建消息实体
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContent(content);
        chatMessage.setInterviewId(interviewId.longValue());
        chatMessage.setCreateTime(LocalDateTime.now());
        chatMessage.setIsRead(0); // 未读
        chatMessage.setType(0); // 文本消息
        chatMessage.setDeleted(0); // 未删除
        
        // 保存消息到数据库
        chatMessageService.save(chatMessage);
        
        // 构建响应消息
        Map<String, Object> responseMsg = Map.of(
            "type", "chat",
            "id", chatMessage.getId(),
            "senderId", senderId,
            "receiverId", receiverId,
            "content", content,
            "interviewId", interviewId,
            "createTime", chatMessage.getCreateTime().toString(),
            "isRead", 0
        );
        
        // 发送给发送者（确认消息已发送）
        sendToSession(session, responseMsg);
        
        // 发送给接收者（如果在线）
        WebSocketSession receiverSession = userSessions.get(receiverId);
        if (receiverSession != null && receiverSession.isOpen()) {
            sendToSession(receiverSession, responseMsg);
        }
    }
    
    /**
     * 向WebSocket会话发送消息
     */
    private void sendToSession(WebSocketSession session, Map<String, Object> message) {
        if (session == null || !session.isOpen()) {
            return;
        }
        
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }
}
