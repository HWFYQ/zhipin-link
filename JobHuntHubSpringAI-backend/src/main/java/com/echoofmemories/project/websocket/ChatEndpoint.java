package com.echoofmemories.project.websocket;

import com.echoofmemories.project.entity.ChatMessage;
import com.echoofmemories.project.service.ChatMessageService;
import com.echoofmemories.project.utils.JsonUtils;
import com.echoofmemories.project.websocket.dto.ChatMessageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天消息处理器
 * 用于处理面试过程中的实时通信
 */
@Component
public class ChatEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(ChatEndpoint.class);

    // 静态变量用于记录当前连接数量
    private static int onlineCount = 0;
    // concurrent包的线程安全Map，用来存放每个客户端对应的会话信息
    private static Map<String, String> sessionMap = new ConcurrentHashMap<>();

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 处理新消息
     * 
     * @param interviewId 面试ID
     * @param userId 用户ID
     * @param message 消息内容
     * @return 处理结果
     */
    public boolean handleMessage(String interviewId, String userId, String message) {
        logger.info("收到来自面试 {} 用户 {} 的消息: {}", interviewId, userId, message);
        
        try {
            // 解析消息
            ChatMessageDTO messageDTO = JsonUtils.parseObject(message, ChatMessageDTO.class);
            if (messageDTO == null) {
                logger.error("消息解析失败");
                return false;
            }
            
            // 保存消息到数据库
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setInterviewId(Long.valueOf(interviewId));
            chatMessage.setSenderId(Long.valueOf(userId));
            chatMessage.setReceiverId(messageDTO.getReceiverId());
            chatMessage.setContent(messageDTO.getContent());
            chatMessage.setType(messageDTO.getType());
            chatMessage.setIsRead(0); // 初始状态为未读
            chatMessage.setCreateTime(LocalDateTime.now());
            chatMessage.setDeleted(0); // 未删除
            
            boolean saved = chatMessageService.save(chatMessage);
            if (!saved) {
                logger.error("消息保存失败");
                return false;
            }
            
            // 记录用户会话
            String sessionKey = getSessionKey(interviewId, userId);
            sessionMap.put(sessionKey, userId);
            
            return true;
        } catch (Exception e) {
            logger.error("处理消息异常", e);
            return false;
        }
    }

    /**
     * 注册新的连接
     * 
     * @param interviewId 面试ID
     * @param userId 用户ID
     */
    public void registerConnection(String interviewId, String userId) {
        logger.info("WebSocket连接建立 - 面试ID: {}, 用户ID: {}", interviewId, userId);
        
        // 将新的连接添加到会话映射中
        String sessionKey = getSessionKey(interviewId, userId);
        sessionMap.put(sessionKey, userId);
        
        // 在线数加一
        addOnlineCount();
        logger.info("有新连接加入！当前在线人数为: {}", getOnlineCount());
    }

    /**
     * 关闭连接
     * 
     * @param interviewId 面试ID
     * @param userId 用户ID
     */
    public void closeConnection(String interviewId, String userId) {
        logger.info("WebSocket连接关闭 - 面试ID: {}, 用户ID: {}", interviewId, userId);
        
        // 从映射中移除该连接
        String sessionKey = getSessionKey(interviewId, userId);
        sessionMap.remove(sessionKey);
        
        // 在线数减一
        subOnlineCount();
        logger.info("有一连接关闭！当前在线人数为: {}", getOnlineCount());
    }
    
    /**
     * 获取会话键
     */
    private static String getSessionKey(String interviewId, String userId) {
        return interviewId + "_" + userId;
    }
    
    /**
     * 获取当前在线数量
     */
    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    /**
     * 在线数加一
     */
    public static synchronized void addOnlineCount() {
        ChatEndpoint.onlineCount++;
    }
    
    /**
     * 在线数减一
     */
    public static synchronized void subOnlineCount() {
        ChatEndpoint.onlineCount--;
    }
}
