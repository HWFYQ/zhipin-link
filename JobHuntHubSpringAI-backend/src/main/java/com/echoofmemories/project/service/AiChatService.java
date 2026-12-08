package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.AiChatMessage;
import com.echoofmemories.project.entity.AiChatSession;

import java.util.List;

public interface AiChatService extends IService<AiChatSession> {
    
    AiChatSession createSession(Long userId, String sessionId, String model);
    
    List<AiChatSession> getUserSessions(Long userId);
    
    boolean updateSessionTitle(String sessionId, String title);
    
    boolean deleteSession(String sessionId);
    
    boolean saveMessage(String sessionId, String role, String content);
    
    List<AiChatMessage> getSessionMessages(String sessionId);
}

