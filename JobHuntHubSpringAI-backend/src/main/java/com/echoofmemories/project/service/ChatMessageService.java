package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.ChatMessage;

import java.util.List;

/**
 * 聊天消息服务接口
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
public interface ChatMessageService extends IService<ChatMessage> {
    
    /**
     * 获取面试的聊天记录
     *
     * @param interviewId 面试ID
     * @return 聊天消息列表
     */
    List<ChatMessage> getMessagesByInterviewId(Long interviewId);
    
    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAsRead(Long messageId, Long userId);
    
    /**
     * 获取用户的未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    int getUnreadCount(Long userId);
    
    /**
     * 标记面试相关的所有消息为已读
     *
     * @param interviewId 面试ID
     * @param userId 用户ID
     * @return 标记为已读的消息数量
     */
    int markMessagesAsRead(Long interviewId, Long userId);
    
    /**
     * 获取面试中用户的未读消息数量
     *
     * @param interviewId 面试ID
     * @param userId 用户ID
     * @return 未读消息数量
     */
    long getUnreadMessageCount(Long interviewId, Long userId);
}
