package com.echoofmemories.project.service.impl;

import jakarta.annotation.PostConstruct;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.ChatMessage;
import com.echoofmemories.project.mapper.ChatMessageMapper;
import com.echoofmemories.project.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天消息服务实现类
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @PostConstruct
    public void init() {
        try {
            baseMapper.createTable();
        } catch (Exception e) {
            // 表已存在或其他错误，静默处理
        }
    }

    @Override
    public List<ChatMessage> getMessagesByInterviewId(Long interviewId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getInterviewId, interviewId)
                .eq(ChatMessage::getDeleted, 0)
                .orderByAsc(ChatMessage::getCreateTime);
        return list(queryWrapper);
    }

    @Override
    public boolean markAsRead(Long messageId, Long userId) {
        LambdaUpdateWrapper<ChatMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ChatMessage::getId, messageId)
                .eq(ChatMessage::getReceiverId, userId)
                .set(ChatMessage::getIsRead, 1);
        return update(updateWrapper);
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .eq(ChatMessage::getDeleted, 0);
        return Math.toIntExact(count(queryWrapper));
    }
    
    @Override
    public int markMessagesAsRead(Long interviewId, Long userId) {
        // 先查询符合条件的未读消息数量
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getInterviewId, interviewId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .eq(ChatMessage::getDeleted, 0);
        int count = Math.toIntExact(count(queryWrapper)); // 获取未读消息数量并安全转为int
        
        if (count > 0) {
            // 如果有未读消息，则标记为已读
            LambdaUpdateWrapper<ChatMessage> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ChatMessage::getInterviewId, interviewId)
                    .eq(ChatMessage::getReceiverId, userId)
                    .eq(ChatMessage::getIsRead, 0)
                    .eq(ChatMessage::getDeleted, 0)
                    .set(ChatMessage::getIsRead, 1);
            update(updateWrapper);
        }
        
        return count; // 返回标记为已读的消息数量
    }
    
    @Override
    public long getUnreadMessageCount(Long interviewId, Long userId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getInterviewId, interviewId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .eq(ChatMessage::getDeleted, 0);
        return count(queryWrapper);
    }
}
