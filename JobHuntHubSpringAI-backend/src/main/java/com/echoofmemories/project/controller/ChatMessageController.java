package com.echoofmemories.project.controller;

import com.echoofmemories.project.entity.ChatMessage;
import com.echoofmemories.project.service.ChatMessageService;
import com.echoofmemories.project.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天消息控制器
 * 提供REST API用于聊天消息的发送和接收
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
@RestController
@RequestMapping("/chat")
public class ChatMessageController {
    
    @Autowired
    private ChatMessageService chatMessageService;
    
    /**
     * 发送消息
     * 
     * @param chatMessage 聊天消息
     * @return 操作结果
     */
    @PostMapping("/send")
    public Result<ChatMessage> sendMessage(@RequestBody ChatMessage chatMessage) {
        // 设置消息创建时间和未读状态
        chatMessage.setCreateTime(LocalDateTime.now());
        chatMessage.setIsRead(0);
        chatMessage.setDeleted(0);
        
        // 保存消息
        boolean success = chatMessageService.save(chatMessage);
        
        if (success) {
            return Result.ok(chatMessage);
        } else {
            return Result.fail("发送消息失败");
        }
    }
    
    /**
     * 获取面试的聊天记录
     * 
     * @param interviewId 面试ID
     * @return 聊天消息列表
     */
    @GetMapping("/history/{interviewId}")
    public Result<List<ChatMessage>> getHistory(@PathVariable Long interviewId) {
        List<ChatMessage> messages = chatMessageService.getMessagesByInterviewId(interviewId);
        return Result.ok(messages);
    }

    /**
     * 获取面试的聊天记录 (旧接口兼容)
     * 
     * @param interviewId 面试ID
     * @return 聊天消息列表
     */
    @GetMapping("/messages/{interviewId}")
    public Result<List<ChatMessage>> getMessages(@PathVariable Long interviewId) {
        return getHistory(interviewId);
    }
    
    /**
     * 标记消息为已读
     * 
     * @param interviewId 面试ID
     * @return 操作结果
     */
    @PutMapping("/read/{interviewId}")
    public Result<Integer> markAsRead(@PathVariable Long interviewId) {
        // 简化逻辑：标记该面试所有消息为已读（实际项目中应根据当前用户判断，这里为了方便测试放开）
        int count = chatMessageService.markMessagesAsRead(interviewId, null);
        return Result.ok(count);
    }

    /**
     * 标记消息为已读 (兼容旧接口)
     * 
     * @param interviewId 面试ID
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/read/{interviewId}/{userId}")
    public Result<Integer> markAsReadLegacy(@PathVariable Long interviewId, @PathVariable Long userId) {
        int count = chatMessageService.markMessagesAsRead(interviewId, userId);
        return Result.ok(count);
    }
    
    /**
     * 获取当前用户未读消息总数
     * 
     * @return 未读消息数量
     */
    @GetMapping("/unread")
    public Result<Long> getTotalUnreadCount() {
        // 这里简化实现，实际应从SecurityContext获取用户ID
        return Result.ok(0L);
    }

    /**
     * 获取用户未读消息数量
     * 
     * @param interviewId 面试ID
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @GetMapping("/unread/{interviewId}/{userId}")
    public Result<Long> getUnreadCount(@PathVariable Long interviewId, @PathVariable Long userId) {
        long count = chatMessageService.getUnreadMessageCount(interviewId, userId);
        return Result.ok(count);
    }
}
